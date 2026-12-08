-- Real database and a separate one that the tests will reset when they run
CREATE DATABASE IF NOT EXISTS cs499;
CREATE DATABASE IF NOT EXISTS cs499_test;

-- A user for this program.
CREATE USER IF NOT EXISTS 'cs499_app'@'localhost' IDENTIFIED BY 'ChangePassword1!';

-- The user can only work inside these two databases, and only gets
-- the permissions the program needs
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES,
      CREATE VIEW, SHOW VIEW, TRIGGER, CREATE ROUTINE, ALTER ROUTINE, EXECUTE
    ON cs499.* TO 'cs499_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER, REFERENCES,
      CREATE VIEW, SHOW VIEW, TRIGGER, CREATE ROUTINE, ALTER ROUTINE, EXECUTE
    ON cs499_test.* TO 'cs499_app'@'localhost';

-- Lets cs499_app create the audit triggers.
SET PERSIST log_bin_trust_function_creators = 1;