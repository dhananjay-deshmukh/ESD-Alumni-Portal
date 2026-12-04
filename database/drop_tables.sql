-- =============================================================================
-- drop_tables.sql
-- Drops tables in child-to-parent order so that foreign key constraints are
-- never violated.  IF EXISTS makes this script safe to run on a fresh database.
-- =============================================================================

-- Child tables first (they hold foreign keys pointing to parent tables)
DROP TABLE IF EXISTS alumni_organisation;
DROP TABLE IF EXISTS alumni_education;
DROP TABLE IF EXISTS alumni;

-- Parent tables (referenced by the child tables above)
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS organisations;
DROP TABLE IF EXISTS admin_users;
