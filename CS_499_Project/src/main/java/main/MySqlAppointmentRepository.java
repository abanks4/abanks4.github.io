package main;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

//Stores appointments in the MySQL appointments table.
//Every query uses ? placeholders (prepared statements). Inserting, updating, or deleting a row
//also fires a trigger in the database that writes a row to the appointment_audit table
@Repository
public class MySqlAppointmentRepository implements AppointmentRepository {

    //Turns one row into an Appointment. fromDatabase is used instead of the constructor
    //because an appointment saved last week is in the past now, and the constructor
    //would reject a past date
    private static final RowMapper<Appointment> APPOINTMENT_MAPPER = (row, rowNumber) ->
            main.Appointment.fromDatabase(
                    row.getString("appointment_id"),
                    row.getObject("start_time", LocalDateTime.class),
                    row.getObject("end_time", LocalDateTime.class),
                    row.getString("description"),
                    row.getString("contact_id"));

    //The columns every appointment query reads, written once so every query matches
    private static final String SELECT_COLUMNS =
            "SELECT appointment_id, contact_id, start_time, end_time, description FROM appointments";

    //Runs the SQL. Spring creates it from the database settings in application.properties
    private final JdbcTemplate jdbc;

    //Spring passes in the JdbcTemplate
    public MySqlAppointmentRepository(JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }

    //Counts the rows with this ID. More than 0 means the appointment exists
    @Override
    public boolean existsById(String id){
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM appointments WHERE appointment_id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    //Returns the appointment with this ID, or null if there is no row for it
    @Override
    public Appointment findById(String id){
        List<Appointment> rows = jdbc.query(SELECT_COLUMNS + " WHERE appointment_id = ?",
                APPOINTMENT_MAPPER, id);
        if (rows.isEmpty()){
            return null;
        }
        return rows.get(0);
    }

    //ORDER BY start_time uses the index on start_time, so MySQL doesn't have to sort the rows
    @Override
    public List<Appointment> findAll(){
        return jdbc.query(SELECT_COLUMNS + " ORDER BY start_time", APPOINTMENT_MAPPER);
    }

    //contact_id can be null for an appointment that isn't linked to a contact
    @Override
    public void insert(Appointment appointment){
        jdbc.update("INSERT INTO appointments (appointment_id, contact_id, start_time, end_time, description) "
                        + "VALUES (?, ?, ?, ?, ?)",
                appointment.getId(), appointment.getContactId(), appointment.getAppointmentDate(),
                appointment.getEndTime(), appointment.getDescription());
    }

    //Saves every field of the appointment. This also fires the update trigger
    @Override
    public void update(Appointment appointment){
        jdbc.update("UPDATE appointments SET contact_id = ?, start_time = ?, end_time = ?, description = ? "
                        + "WHERE appointment_id = ?",
                appointment.getContactId(), appointment.getAppointmentDate(), appointment.getEndTime(),
                appointment.getDescription(), appointment.getId());
    }

    //Deletes the row and returns true if one was deleted. This also fires the delete trigger
    @Override
    public boolean deleteById(String id){
        return jdbc.update("DELETE FROM appointments WHERE appointment_id = ?", id) > 0;
    }

    //Calls the stored procedure. The contact ID is still passed with a ? placeholder
    @Override
    public List<Appointment> findByContactId(String contactId){
        return jdbc.query("CALL get_contact_appointments(?)", APPOINTMENT_MAPPER, contactId);
    }
}
