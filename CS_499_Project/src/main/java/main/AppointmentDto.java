package main;

import java.time.LocalDateTime;

//The JSON shape of an appointment, used for creating one (POST) and in responses
//Dates are written in this format, "2026-12-01T14:30:00"
//The end time is optional when creating an appointment. Default is 30 minutes
//The contact ID is optional. It links the appointment to a contact (Enhancement Three)
public record AppointmentDto(String appointmentId, LocalDateTime appointmentDate, LocalDateTime endTime,
                             String description, String contactId) {

    //Copies an appointment into the JSON shape sent back to the client
    public static AppointmentDto from(Appointment appointment) {
        return new AppointmentDto(appointment.getId(), appointment.getAppointmentDate(),
                appointment.getEndTime(), appointment.getDescription(), appointment.getContactId());
    }
}
