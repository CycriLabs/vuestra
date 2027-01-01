package com.cycrilabs.vuestra.persons.core.persons.boundary;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;

import com.cycrilabs.vuestra.jpa.ext.control.LikePatterns;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonsRequestDTO;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person_;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

import io.quarkus.hibernate.orm.PersistenceUnit;

@RequiredArgsConstructor
@RequestScoped
public class PersonsRepository {
    private final AuthenticatedUser authenticatedUser;
    private final RequestExecutionContext requestExecutionContext;

    @Inject
    @PersistenceUnit("persons")
    EntityManager entityManager;

    @Transactional
    public void persist(final Person entity) throws DuplicateEntityKeyException {
        entity.setCreator(authenticatedUser.getEmail());
        if (!requestExecutionContext.isValidateOnly()) {
            persistNow(entity);
        }
    }

    /**
     * Persist a person regardless of the validate only mode, e.g. a person created on login,
     * outside of any request execution.
     */
    @Transactional
    public void persistNow(final Person entity) throws DuplicateEntityKeyException {
        entityManager.persist(entity);
        flush(entity);
    }

    /**
     * Write the changes of a managed person, reporting a duplicate email.
     */
    public void update(final Person entity) throws DuplicateEntityKeyException {
        if (!requestExecutionContext.isValidateOnly()) {
            flush(entity);
        }
    }

    private void flush(final Person entity) throws DuplicateEntityKeyException {
        try {
            entityManager.flush();
        } catch (final PersistenceException e) {
            if (e instanceof ConstraintViolationException) {
                final String message =
                        MessageFormat.format("Person with email \"{0}\" already exists.",
                                entity.getEmail());
                throw new DuplicateEntityKeyException(message);
            }
            throw e;
        }
    }

    public Person readById(final UUID id) throws DataNotFoundException {
        // use find here to directly trigger SQL request instead of getReference for proxy
        // in contrast to getReference(), no EntityNotFoundException is thrown if entity is not found
        // instead, null is returned
        final Person entity = entityManager.find(Person.class, id);
        if (entity == null) {
            final String message =
                    MessageFormat.format("No person with given ID \"{0}\" found", id);
            throw new DataNotFoundException(message);
        }
        return entity;
    }

    /**
     * The natural person with the given email, ignoring case. Organizations are not found.
     */
    public Person readByEmail(final String email) throws DataNotFoundException {
        try {
            return entityManager.createNamedQuery(Person.FIND_BY_EMAIL, Person.class)
                    .setParameter(Person.COLUMN_EMAIL, email)
                    .getSingleResult();
        } catch (final NoResultException e) {
            final String message =
                    MessageFormat.format("No person with given email \"{0}\" found", email);
            throw new DataNotFoundException(message);
        }
    }

    public Collection<Person> findByFilter(final PersonsRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        final CriteriaQuery<Person> cq = cb.createQuery(Person.class);
        final Root<Person> root = cq.from(Person.class);

        final Set<Predicate> predicates = createPredicates(cb, root, requestParams);

        cq.select(root).where(predicates.toArray(Predicate[]::new))
                .orderBy(createOrderByClauses(cb, root, requestParams));

        final TypedQuery<Person> query = entityManager.createQuery(cq);
        query.setFirstResult(requestParams.getSkip().intValue());
        if (requestParams.getTop().intValue() > 0) {
            query.setMaxResults(requestParams.getTop().intValue());
        }
        return query.getResultList();
    }

    public Long countByFilter(final PersonsRequestDTO requestParams) {
        final CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        final CriteriaQuery<Long> query = cb.createQuery(Long.class);
        final Root<Person> root = query.from(Person.class);

        final Set<Predicate> predicates = createPredicates(cb, root, requestParams);

        query.select(cb.count(root)).where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Set<Predicate> createPredicates(final CriteriaBuilder cb, final Root<Person> root,
            final PersonsRequestDTO requestParams) {
        final Set<Predicate> predicates = new HashSet<>();
        if (Objects.nonNull(requestParams.getPersonsIds()) && !requestParams.getPersonsIds()
                .isEmpty()) {
            predicates.add(root.get(Person_.ID).in(requestParams.getPersonsIds()));
        }
        if (requestParams.getPersonType() != null) {
            predicates.add(cb.equal(root.get(Person_.personType), requestParams.getPersonType()));
        }
        if (requestParams.getSearch() != null && !requestParams.getSearch().isBlank()) {
            final String pattern = LikePatterns.contains(
                    requestParams.getSearch().strip().toLowerCase(Locale.ROOT));
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get(Person_.firstName)), pattern, LikePatterns.ESCAPE),
                    cb.like(cb.lower(root.get(Person_.lastName)), pattern, LikePatterns.ESCAPE),
                    cb.like(cb.lower(cb.concat(cb.concat(root.get(Person_.firstName), " "),
                            root.get(Person_.lastName))), pattern, LikePatterns.ESCAPE)));
        }
        return predicates;
    }

    /**
     * Orders by the requested fields, or by last and first name. Names are compared ignoring
     * case; the ID keeps the order of equal persons stable across pages.
     */
    private List<Order> createOrderByClauses(final CriteriaBuilder cb, final Root<Person> root,
            final PageRequestDTO filterParams) {
        final List<Order> orders = new ArrayList<>();
        if (Objects.isNull(filterParams.getSort()) || filterParams.getSort().isEmpty()) {
            orders.add(cb.asc(cb.lower(root.get(Person_.lastName))));
            orders.add(cb.asc(cb.lower(root.get(Person_.firstName))));
        } else {
            filterParams.getSort().forEach(sort -> {
                final Expression<?> field = sortExpression(cb, root, sort.getField());
                orders.add(sort.getOrder() == SortOrder.DESC ? cb.desc(field) : cb.asc(field));
            });
        }
        orders.add(cb.asc(root.get(Person_.id)));
        return orders;
    }

    private static Expression<?> sortExpression(final CriteriaBuilder cb,
            final Root<Person> root, final String field) {
        final Path<?> path = root.get(field);
        return path.getJavaType() == String.class ? cb.lower(path.as(String.class)) : path;
    }
}
