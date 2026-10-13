package com.cycrilabs.vuestra.notes.core.notes.boundary;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

import com.cycrilabs.vuestra.notes.api.notes.entity.NoteDTO;
import com.cycrilabs.vuestra.notes.api.notes.entity.NoteStatus;
import com.cycrilabs.vuestra.notes.core.notes.control.NoteMapperImpl;
import com.cycrilabs.vuestra.notes.core.notes.control.NotesServiceImpl;
import com.cycrilabs.vuestra.notes.core.notes.entity.Note;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVersion;
import com.cycrilabs.vuestra.notes.core.notes.entity.NoteVisit;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

/**
 * Verifies that standalone notes are private to their creator when listing notes.
 */
class NotesVisibilityTest {
    private static final String ALICE = "alice";
    private static final String BOB = "bob";

    private static PostgreSQLContainer<?> postgres;
    private static EntityManagerFactory entityManagerFactory;

    private EntityManager entityManager;

    @BeforeAll
    static void startDatabase() {
        postgres = new PostgreSQLContainer<>("postgres:17.5-alpine");
        postgres.start();
        entityManagerFactory = new Configuration()
                .addAnnotatedClass(Note.class)
                .addAnnotatedClass(NoteVersion.class)
                .addAnnotatedClass(NoteVisit.class)
                .setPhysicalNamingStrategy(new CamelCaseToUnderscoresNamingStrategy())
                .setProperty(AvailableSettings.JAKARTA_JDBC_URL, postgres.getJdbcUrl())
                .setProperty(AvailableSettings.JAKARTA_JDBC_USER, postgres.getUsername())
                .setProperty(AvailableSettings.JAKARTA_JDBC_PASSWORD, postgres.getPassword())
                .setProperty(AvailableSettings.JAKARTA_HBM2DDL_DATABASE_ACTION, "create")
                .buildSessionFactory();
    }

    @AfterAll
    static void stopDatabase() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
        if (postgres != null) {
            postgres.stop();
        }
    }

    @BeforeEach
    void openEntityManager() {
        entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
    }

    @AfterEach
    void rollback() {
        entityManager.getTransaction().rollback();
        entityManager.close();
    }

    @Test
    void readAllExcludesStandaloneNotesOfOtherUsers() {
        persist(ALICE, "alice standalone", null);
        persist(ALICE, "alice business", "projects");
        persist(BOB, "bob standalone", null);
        persist(null, "legacy standalone", null);
        persist(ALICE, "alice deleted business", "projects").setStatus(NoteStatus.DELETED);
        entityManager.flush();

        final ListDTO<NoteDTO> result = service(BOB).readAll(new PageRequestDTO());

        assertThat(result.getData()).extracting(NoteDTO::getName)
                .containsExactlyInAnyOrder("alice business", "bob standalone",
                        "legacy standalone");
        assertThat(result.getMeta().getTotalCount()).isEqualTo(3L);
    }

    @Test
    void readAllReturnsAllNotesWithoutKnownUser() {
        persist(ALICE, "alice standalone", null);
        persist(BOB, "bob standalone", null);
        entityManager.flush();

        final ListDTO<NoteDTO> result = service(null).readAll(new PageRequestDTO());

        assertThat(result.getData()).extracting(NoteDTO::getName)
                .containsExactlyInAnyOrder("alice standalone", "bob standalone");
        assertThat(result.getMeta().getTotalCount()).isEqualTo(2L);
    }

    private Note persist(final String creator, final String name, final String businessModule) {
        final Note note = new Note();
        note.setName(name);
        note.setStatus(NoteStatus.ACTIVE);
        note.setBusinessModule(businessModule);
        repository(creator).persist(note);
        return note;
    }

    private NotesServiceImpl service(final String user) {
        return new NotesServiceImpl(authenticatedUser(user), repository(user),
                new NoteMapperImpl());
    }

    private NotesRepository repository(final String user) {
        final NotesRepository repository = new NotesRepository(authenticatedUser(user));
        repository.entityManager = entityManager;
        return repository;
    }

    private static AuthenticatedUser authenticatedUser(final String user) {
        final AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setPersonId(user);
        return authenticatedUser;
    }
}
