-- Favourite colleagues of persons (com.cycrilabs.vuestra.persons.core.floorplans.entity.FavouriteColleague).
CREATE TABLE favourite_colleague
(
    -- BaseEntity
    id           UUID NOT NULL,
    creator      VARCHAR(255),
    created      TIMESTAMP(6),
    updated      TIMESTAMP(6),
    -- FavouriteColleague
    person_id    UUID NOT NULL,
    colleague_id UUID NOT NULL,

    CONSTRAINT pk_favourite_colleague PRIMARY KEY (id),
    CONSTRAINT uk_favourite_colleague UNIQUE (person_id, colleague_id),
    CONSTRAINT fk_favourite_colleague_person FOREIGN KEY (person_id)
        REFERENCES person (id) ON DELETE CASCADE,
    CONSTRAINT fk_favourite_colleague_colleague FOREIGN KEY (colleague_id)
        REFERENCES person (id) ON DELETE CASCADE
);
