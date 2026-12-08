package main;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

//Stores contacts in the MySQL contacts table.
//Every query uses ? placeholders. JdbcTemplate turns these into prepared statements, so the
//values are always sent separately from the SQL and are treated as plain data. This blocks SQL injection
@Repository
public class MySqlContactRepository implements RecordRepository<Contact> {

    //Turns one row from the contacts table into a Contact object.
    //The Contact constructor checks the values again, so bad data can't slip in from the database
    private static final RowMapper<Contact> CONTACT_MAPPER = (row, rowNumber) -> new Contact(
            row.getString("contact_id"),
            row.getString("first_name"),
            row.getString("last_name"),
            row.getString("phone"),
            row.getString("address"));

    //Runs the SQL. Spring creates it from the database settings in application.properties
    private final JdbcTemplate jdbc;

    //Spring creates the JdbcTemplate from the database settings in application.properties
    public MySqlContactRepository(JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }

    //Counts the rows with this ID. More than 0 means the contact exists
    @Override
    public boolean existsById(String id){
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM contacts WHERE contact_id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    //Returns the contact with this ID, or null if there is no row for it
    @Override
    public Contact findById(String id){
        List<Contact> rows = jdbc.query(
                "SELECT contact_id, first_name, last_name, phone, address FROM contacts WHERE contact_id = ?",
                CONTACT_MAPPER, id);
        if (rows.isEmpty()){
            return null;
        }
        return rows.get(0);
    }

    //Returns every contact, sorted by ID
    @Override
    public List<Contact> findAll(){
        return jdbc.query(
                "SELECT contact_id, first_name, last_name, phone, address FROM contacts ORDER BY contact_id",
                CONTACT_MAPPER);
    }

    //Adds a new row. The values fill in the ? placeholders in order
    @Override
    public void insert(Contact contact){
        jdbc.update(
                "INSERT INTO contacts (contact_id, first_name, last_name, phone, address) VALUES (?, ?, ?, ?, ?)",
                contact.getId(), contact.getFirstName(), contact.getLastName(),
                contact.getPhone(), contact.getAddress());
    }

    //Saves every field of the contact. The ID is used to find the right row
    @Override
    public void update(Contact contact){
        jdbc.update(
                "UPDATE contacts SET first_name = ?, last_name = ?, phone = ?, address = ? WHERE contact_id = ?",
                contact.getFirstName(), contact.getLastName(), contact.getPhone(),
                contact.getAddress(), contact.getId());
    }

    //update returns how many rows were deleted, so 0 means the contact wasn't there.
    //If the contact still has appointments, the foreign key stops the delete and MySQL throws an error
    @Override
    public boolean deleteById(String id){
        return jdbc.update("DELETE FROM contacts WHERE contact_id = ?", id) > 0;
    }
}
