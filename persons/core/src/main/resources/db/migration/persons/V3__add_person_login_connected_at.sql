-- com.cycrilabs.vuestra.persons.core.persons.entity.Person
-- Time the person was first resolved via a login; NULL for persons that never logged in, e.g.
-- employees added by email.
ALTER TABLE person
    ADD COLUMN login_connected_at TIMESTAMP(6);
