CREATE TABLE personal_card_household_availability (
    personal_card_id CHAR(36) NOT NULL,
    household_id CHAR(36) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (personal_card_id, household_id),
    CONSTRAINT fk_pc_household_avail_card FOREIGN KEY (personal_card_id) REFERENCES personal_card (id),
    CONSTRAINT fk_pc_household_avail_household FOREIGN KEY (household_id) REFERENCES household (id)
);

CREATE INDEX ix_pc_household_avail_household ON personal_card_household_availability (household_id);