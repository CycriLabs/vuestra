package com.cycrilabs.vuestra.acl.ext.control;

import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.CONTEXT;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ME;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.WITHOUT_PERSON;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaQuery;
import org.hibernate.query.sqm.tree.select.SqmSelectStatement;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;

/**
 * Renders the predicates as HQL with a session factory that never connects to a database.
 */
class AclPredicatesTest {
    private static StandardServiceRegistry registry;
    private static SessionFactory sessionFactory;

    @BeforeAll
    static void bootHibernate() {
        registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
                .applySetting("jakarta.persistence.validation.mode", "none")
                .build();
        sessionFactory = new MetadataSources(registry)
                .addAnnotatedClass(Document.class)
                .addAnnotatedClass(DocumentAcl.class)
                .addAnnotatedClass(Page.class)
                .buildMetadata()
                .buildSessionFactory();
    }

    @AfterAll
    static void closeHibernate() {
        sessionFactory.close();
        StandardServiceRegistryBuilder.destroy(registry);
    }

    private static String where(final AccessContext context, final Permission required) {
        final HibernateCriteriaBuilder cb = sessionFactory.getCriteriaBuilder();
        final JpaCriteriaQuery<Document> query = cb.createQuery(Document.class);
        final Root<Document> root = query.from(Document.class);
        query.select(root).where(AclPredicates.atLeast(cb, query, root, DocumentAcl.class,
                "document", context, required));
        final String hql = ((SqmSelectStatement<?>) query).toHqlString();
        return hql.substring(hql.indexOf(" where ") + " where ".length());
    }

    private static final String ENTITY = "com.cycrilabs.vuestra.acl.ext.entity.";
    private static final String AUTHENTICATED =
            "var_1.visibility = " + ENTITY + "Visibility.AUTHENTICATED";
    private static final String OWNED_BY_ME =
            "var_1.ownership.ownerType = " + ENTITY + "PrincipalType.PERSON"
                    + " and var_1.ownership.ownerId = '" + ME + "'";
    private static final String ENTRY_FOR_ME =
            "var_2.principalType = " + ENTITY + "PrincipalType.PERSON"
                    + " and var_2.principalId = '" + ME + "'";

    private static String ownedBy(final UUID... organizationIds) {
        return "var_1.ownership.ownerType = " + ENTITY + "PrincipalType.ORGANIZATION"
                + " and var_1.ownership.ownerId in (" + ids(organizationIds) + ")";
    }

    private static String entryFor(final UUID... organizationIds) {
        return "var_2.principalType = " + ENTITY + "PrincipalType.ORGANIZATION"
                + " and var_2.principalId in (" + ids(organizationIds) + ")";
    }

    private static String entries(final String principals, final Permission... permissions) {
        return "exists (select var_2.id from " + DocumentAcl.class.getName() + " var_2"
                + " where var_2.document = var_1 and var_2.permission in ("
                + Arrays.stream(permissions).map(p -> ENTITY + "Permission." + p)
                .collect(Collectors.joining(", "))
                + ") and (" + principals + "))";
    }

    private static String ids(final UUID... ids) {
        return Arrays.stream(ids).map(id -> "'" + id + "'").collect(Collectors.joining(", "));
    }

    @Test
    void readMatchesVisibilityOwnersAndEntriesOfAllOrganizations() {
        assertThat(where(CONTEXT, Permission.READ)).isEqualTo(String.join(" or ",
                AUTHENTICATED, OWNED_BY_ME, ownedBy(ADMIN_ORG, ARCHIVED_ADMIN_ORG),
                entries(ENTRY_FOR_ME + " or "
                                + entryFor(ADMIN_ORG, EMPLOYEE_ORG, ARCHIVED_ADMIN_ORG,
                                ARCHIVED_EMPLOYEE_ORG),
                        Permission.READ, Permission.WRITE, Permission.MANAGE)));
    }

    @Test
    void writeLeavesOutVisibilityAndArchivedOrganizations() {
        assertThat(where(CONTEXT, Permission.WRITE)).isEqualTo(String.join(" or ",
                OWNED_BY_ME, ownedBy(ADMIN_ORG),
                entries(ENTRY_FOR_ME + " or " + entryFor(ADMIN_ORG, EMPLOYEE_ORG),
                        Permission.WRITE, Permission.MANAGE)));
    }

    @Test
    void loginsWithoutPersonOnlyMatchVisibleEntities() {
        assertThat(where(WITHOUT_PERSON, Permission.READ)).isEqualTo(AUTHENTICATED);
    }

    @Test
    void nothingMatchesWithoutAnyCondition() {
        assertThat(where(WITHOUT_PERSON, Permission.WRITE)).isEqualTo("1 <> 1");
    }

    @Test
    void joinedEntitiesAreFilteredLikeRoots() {
        final HibernateCriteriaBuilder cb = sessionFactory.getCriteriaBuilder();
        final JpaCriteriaQuery<Page> query = cb.createQuery(Page.class);
        final Root<Page> root = query.from(Page.class);
        final Join<Page, Document> document = root.join("document");
        query.select(root).where(AclPredicates.atLeast(cb, query, document, DocumentAcl.class,
                "document", CONTEXT, Permission.READ));
        final String hql = ((SqmSelectStatement<?>) query).toHqlString();

        assertThat(hql).contains("join var_1.document var_1_1 where var_1_1.visibility = ")
                .contains(" or var_1_1.ownership.ownerType = ")
                .contains(".document = var_1_1 and ");
    }

    @Test
    void systemIsNotRestricted() {
        assertThat(where(AccessContext.system(), Permission.MANAGE)).isEqualTo("1 = 1");
    }
}
