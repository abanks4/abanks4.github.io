package main;

import java.util.List;

//Appointments need one search the other records don't: finding every appointment for one contact.
//In MySQL this calls the get_contact_appointments stored procedure
public interface AppointmentRepository extends RecordRepository<Appointment> {

    //Returns the contact's appointments in order by start time
    List<Appointment> findByContactId(String contactId);
}
