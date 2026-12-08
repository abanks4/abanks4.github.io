package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

//The in-memory version of AppointmentRepository, used by the unit tests
public class InMemoryAppointmentRepository extends InMemoryRepository<Appointment> implements AppointmentRepository{

    //Checks every appointment for the contact ID, then sorts the matches by start time
    @Override
    public List<Appointment> findByContactId(String contactId){
        List<Appointment> matches = new ArrayList<>();
        for (Appointment appointment : findAll()){
            if (contactId.equals(appointment.getContactId())){
                matches.add(appointment);
            }
        }
        matches.sort(Comparator.comparing(Appointment::getAppointmentDate));
        return matches;
    }
}

