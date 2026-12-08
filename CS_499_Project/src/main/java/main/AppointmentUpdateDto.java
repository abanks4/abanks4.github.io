package main;

import java.time.LocalDateTime;

//The JSON body for updating an appointment (PUT)
//The end time is optional. If it is left out, the appointment
//keeps the same length and moves to the new start time
public record AppointmentUpdateDto(LocalDateTime appointmentDate, LocalDateTime endTime, String description) {
}
