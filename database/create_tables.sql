-- =============================================================================
-- create_tables.sql
-- Creates all tables with columns and PRIMARY KEY only.
-- Constraints (FK, UNIQUE, CHECK) are added separately in alter_tables.sql so
-- the two concerns are easy to explain and modify independently.
-- Engine: InnoDB (supports FK constraints and transactions).
-- Charset: utf8mb4 / utf8mb4_unicode_ci inherited from the database.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- students
-- One row per registered student.  roll_number is the institute identifier.
-- -----------------------------------------------------------------------------
CREATE TABLE students (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    roll_number     VARCHAR(20)     NOT NULL,
    first_name      VARCHAR(50)     NOT NULL,
    last_name       VARCHAR(50),
    email           VARCHAR(100)    NOT NULL,   -- institute e-mail
    graduation_year INT             NOT NULL,   -- INT not YEAR so Hibernate maps it to Integer
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- alumni
-- One row per student who has completed the portal registration.
-- email here is the Google login e-mail (may differ from the institute e-mail).
-- -----------------------------------------------------------------------------
CREATE TABLE alumni (
    id                       BIGINT      NOT NULL AUTO_INCREMENT,
    student_id               BIGINT      NOT NULL,
    email                    VARCHAR(100) NOT NULL,  -- Google login / primary e-mail
    contact_number           VARCHAR(15),
    secondary_email          VARCHAR(100),
    secondary_contact_number VARCHAR(15),
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- alumni_education
-- Stores every degree an alumnus has earned (undergraduate, postgraduate, etc.).
-- One alumnus can have multiple education rows.
-- -----------------------------------------------------------------------------
CREATE TABLE alumni_education (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    alumni_id     BIGINT       NOT NULL,
    degree        VARCHAR(100) NOT NULL,
    college_name  VARCHAR(150) NOT NULL,
    address       VARCHAR(255),
    joining_year  INT          NOT NULL,
    passing_year  INT          NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- organisations
-- Master list of companies/organisations that alumni can link themselves to.
-- Managed by the ADMIN role.
-- -----------------------------------------------------------------------------
CREATE TABLE organisations (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    name    VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- alumni_organisation
-- Junction table: an alumnus can work at many organisations over time.
-- leaving_date NULL means the alumnus is currently employed there.
-- -----------------------------------------------------------------------------
CREATE TABLE alumni_organisation (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    alumni_id       BIGINT      NOT NULL,
    organisation_id BIGINT      NOT NULL,
    position        VARCHAR(100) NOT NULL,
    joining_date    DATE        NOT NULL,
    leaving_date    DATE,       -- NULL = currently working here
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- -----------------------------------------------------------------------------
-- admin_users
-- Accounts with the ADMIN role; email must match the Google login.
-- -----------------------------------------------------------------------------
CREATE TABLE admin_users (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL,
    name  VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;
