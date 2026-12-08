

CREATE TABLE IF NOT EXISTS contacts (
    contact_id  VARCHAR(10) NOT NULL,
    first_name  VARCHAR(10) NOT NULL,
    last_name   VARCHAR(10) NOT NULL,
    phone       CHAR(10)    NOT NULL,
    address     VARCHAR(30) NOT NULL,
    PRIMARY KEY (contact_id),
    -- Speeds up searching for contacts by last name
    INDEX idx_contacts_last_name (last_name)
);

CREATE TABLE IF NOT EXISTS tasks (
    task_id     VARCHAR(10) NOT NULL,
    name        VARCHAR(20) NOT NULL,
    description VARCHAR(50) NOT NULL,
    PRIMARY KEY (task_id)
);

CREATE TABLE IF NOT EXISTS appointments (
    appointment_id VARCHAR(10) NOT NULL,
    contact_id     VARCHAR(10) NULL,
    start_time     DATETIME    NOT NULL,
    end_time       DATETIME    NOT NULL,
    description    VARCHAR(50) NOT NULL,
    PRIMARY KEY (appointment_id),
    -- Keeps rows sorted by start time for fast ORDER BY and date searches
    -- UNIQUE also backs up the Java rule that no two appointments share a start time
    UNIQUE INDEX idx_appointments_start (start_time),
    -- Speeds up finding all of one contact's appointments
    INDEX idx_appointments_contact (contact_id),
    -- Foreign key: contact_id must match a real contact
    -- ON DELETE RESTRICT stops a contact from being deleted while it still has appointments
    CONSTRAINT fk_appointments_contact FOREIGN KEY (contact_id)
        REFERENCES contacts (contact_id) ON DELETE RESTRICT,
    -- An appointment must end after it starts (the same rule as Validator.requireEndAfterStart)
    CONSTRAINT chk_appointments_end CHECK (end_time > start_time)
);

CREATE TABLE IF NOT EXISTS appointment_audit (
    audit_id       INT         NOT NULL AUTO_INCREMENT,
    appointment_id VARCHAR(10) NOT NULL,
    action         VARCHAR(10) NOT NULL,
    old_start      DATETIME    NULL,
    new_start      DATETIME    NULL,
    changed_at     TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (audit_id),
    INDEX idx_audit_appointment (appointment_id)
);

DROP TRIGGER IF EXISTS trg_appointments_insert;
CREATE TRIGGER trg_appointments_insert AFTER INSERT ON appointments
FOR EACH ROW
    INSERT INTO appointment_audit (appointment_id, action, old_start, new_start)
    VALUES (NEW.appointment_id, 'INSERT', NULL, NEW.start_time);

DROP TRIGGER IF EXISTS trg_appointments_update;
CREATE TRIGGER trg_appointments_update AFTER UPDATE ON appointments
FOR EACH ROW
    INSERT INTO appointment_audit (appointment_id, action, old_start, new_start)
    VALUES (NEW.appointment_id, 'UPDATE', OLD.start_time, NEW.start_time);

DROP TRIGGER IF EXISTS trg_appointments_delete;
CREATE TRIGGER trg_appointments_delete AFTER DELETE ON appointments
FOR EACH ROW
    INSERT INTO appointment_audit (appointment_id, action, old_start, new_start)
    VALUES (OLD.appointment_id, 'DELETE', OLD.start_time, NULL);
    
CREATE OR REPLACE VIEW appointment_schedule AS
SELECT a.appointment_id,
       a.contact_id,
       a.start_time,
       a.end_time,
       a.description,
       c.first_name,
       c.last_name,
       c.phone
FROM appointments a
LEFT JOIN contacts c ON a.contact_id = c.contact_id;    

DROP PROCEDURE IF EXISTS get_contact_appointments;
CREATE PROCEDURE get_contact_appointments(IN p_contact_id VARCHAR(10))
    SELECT appointment_id, contact_id, start_time, end_time, description
    FROM appointment_schedule
    WHERE contact_id = p_contact_id
    ORDER BY start_time;