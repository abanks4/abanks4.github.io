package main;

//Thrown when a new appointment would overlap with an existing appointment
//The REST API turns this into 409 Conflict
public class ConflictException extends RuntimeException {
    //Builds a message that says which appointment is in the way and when it starts and ends
    public ConflictException(Appointment existing) {
        super("Appointment time overlaps an existing appointment from "
                + existing.getAppointmentDate() + " to " + existing.getEndTime() + ".");
    }
}
