package main;

import java.util.HashMap;
import java.util.Map;

public class AppointmentService {
	
	//Stores Appointment objects using ID as key
    private final Map<String, Appointment> appointments = new HashMap<>();

    //Adds a new appointment with validation
    public void addAppointment(Appointment appointment){
    if (appointment == null){

    throw new IllegalArgumentException("Invalid Appointment");
    }

    String id = appointment.getAppointmentId();

    //Prevents duplicate appointment ID
    if(appointments.containsKey(id)){
        throw new IllegalArgumentException("Appointment Id already exists");
            }
    appointments.put(id, appointment);

    }

    //Delete appointment using ID with validation
    public void deleteAppointment(String appointmentId){

        if (appointmentId == null || !appointments.containsKey(appointmentId)){
        	throw new IllegalArgumentException("Invalid Appointment");

        }

        appointments.remove(appointmentId);
    }
    
    public Appointment getAppointment(String appointmentId) {
    	if(appointmentId == null || !appointments.containsKey(appointmentId)) {
    		throw new IllegalArgumentException("Invalid Appointment");
    	}
    	return appointments.get(appointmentId);
    }

}
