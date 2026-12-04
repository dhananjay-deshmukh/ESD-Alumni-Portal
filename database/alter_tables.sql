-- =============================================================================
-- alter_tables.sql
-- Adds all constraints after the tables exist.
-- Keeping constraints separate from CREATE TABLE lets us drop and recreate
-- them independently without touching the table structure.
-- =============================================================================

-- ---------------------------------------------------------------------------
-- students
-- ---------------------------------------------------------------------------

-- Each student has a unique roll number assigned by the institute.
ALTER TABLE students
    ADD CONSTRAINT uk_students_roll_number UNIQUE (roll_number);

-- Each student has a unique institute e-mail address.
ALTER TABLE students
    ADD CONSTRAINT uk_students_email UNIQUE (email);

-- ---------------------------------------------------------------------------
-- alumni
-- ---------------------------------------------------------------------------

-- An alumni record must point to a real student row.
-- RESTRICT prevents deleting a student who has already registered as alumni.
ALTER TABLE alumni
    ADD CONSTRAINT fk_alumni_student
        FOREIGN KEY (student_id) REFERENCES students (id)
        ON DELETE RESTRICT;

-- One student can register as alumni only once (1-to-1 relationship).
ALTER TABLE alumni
    ADD CONSTRAINT uk_alumni_student UNIQUE (student_id);

-- The Google login e-mail must be unique across all alumni accounts.
ALTER TABLE alumni
    ADD CONSTRAINT uk_alumni_email UNIQUE (email);

-- ---------------------------------------------------------------------------
-- alumni_education
-- ---------------------------------------------------------------------------

-- Education rows belong to a specific alumnus.
-- CASCADE: deleting an alumnus also removes their education history.
ALTER TABLE alumni_education
    ADD CONSTRAINT fk_alumni_education_alumni
        FOREIGN KEY (alumni_id) REFERENCES alumni (id)
        ON DELETE CASCADE;

-- A student cannot finish before they started.
ALTER TABLE alumni_education
    ADD CONSTRAINT chk_alumni_education_years
        CHECK (passing_year >= joining_year);

-- ---------------------------------------------------------------------------
-- organisations
-- ---------------------------------------------------------------------------

-- Organisation names must be unique in the master list.
ALTER TABLE organisations
    ADD CONSTRAINT uk_organisations_name UNIQUE (name);

-- ---------------------------------------------------------------------------
-- alumni_organisation
-- ---------------------------------------------------------------------------

-- Each work-history row must reference a real alumnus.
-- CASCADE: deleting an alumnus also removes their work history.
ALTER TABLE alumni_organisation
    ADD CONSTRAINT fk_alumni_org_alumni
        FOREIGN KEY (alumni_id) REFERENCES alumni (id)
        ON DELETE CASCADE;

-- Each work-history row must reference an organisation in the master list.
-- RESTRICT: organisations with active alumni links cannot be deleted.
ALTER TABLE alumni_organisation
    ADD CONSTRAINT fk_alumni_org_organisation
        FOREIGN KEY (organisation_id) REFERENCES organisations (id)
        ON DELETE RESTRICT;

-- Prevents inserting a duplicate stint (same person, same company, same start date).
ALTER TABLE alumni_organisation
    ADD CONSTRAINT uk_alumni_org_stint
        UNIQUE (alumni_id, organisation_id, joining_date);

-- A person cannot leave before they joined.
ALTER TABLE alumni_organisation
    ADD CONSTRAINT chk_alumni_org_dates
        CHECK (leaving_date IS NULL OR leaving_date >= joining_date);

-- ---------------------------------------------------------------------------
-- admin_users
-- ---------------------------------------------------------------------------

-- Each admin account is identified by a unique Google e-mail.
ALTER TABLE admin_users
    ADD CONSTRAINT uk_admin_users_email UNIQUE (email);
