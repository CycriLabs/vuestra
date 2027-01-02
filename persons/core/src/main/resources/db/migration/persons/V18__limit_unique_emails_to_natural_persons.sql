-- com.cycrilabs.vuestra.persons.core.persons.entity.Person
-- Emails are unique among natural persons, regardless of case. The email of an organization is a
-- contact address and can be used more than once.
-- 'person_type' holds the enum position (PersonType), 0 is NATURAL.
DROP INDEX uk_person_email;
CREATE UNIQUE INDEX uk_person_email
    ON person (LOWER(email))
    WHERE email IS NOT NULL AND person_type = 0;
