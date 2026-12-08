package main;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

//REST endpoints for appointments. The controller translates between JSON and
//the service. All rules live in the model and service classes. Errors are
//turned into the right status codes by GlobalExceptionHandler
@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    //The service that stores appointments and runs the scheduler
    private final AppointmentService appointmentService;
    //Used to check that a linked contact exists
    private final ContactService contactService;

    //Spring passes in both services. ContactService is used to check that a linked contact exists
    public AppointmentController(AppointmentService appointmentService, ContactService contactService) {
        this.appointmentService = appointmentService;
        this.contactService = contactService;
    }

    //GET /appointments returns every appointment in order by start time.
    //GET /appointments?from=...&to=... returns only the appointments that start in that range.
    @GetMapping
    public List<AppointmentDto> getAll(@RequestParam(value = "from", required = false) String from,
                                       @RequestParam(value = "to", required = false) String to){
        List<Appointment> appointments;
        if (from == null && to == null) {
            appointments = appointmentService.getSchedule();
        } else {
            appointments = appointmentService.getAppointmentsBetween(
                    parseDateTime(from, "from"), parseDateTime(to, "to"));
        }
        return appointments.stream().map(AppointmentDto::from).toList();
    }

    //GET /appointments/next returns the next upcoming appointment, or 204 No Content if there is none.
    @GetMapping("/next")
    public ResponseEntity<AppointmentDto> getNext(){
        Optional<Appointment> next = appointmentService.getNextAppointment();
        if (next.isPresent()) {
            return ResponseEntity.ok(AppointmentDto.from(next.get()));
        }
        return ResponseEntity.noContent().build();
    }

    //GET /appointments/free-slots?date=2026-12-01 returns the open times that day.
    //Optional: start and end set the hours to search (default 09:00 to 17:00),
    //and minMinutes skips open times shorter than that many minutes.
    @GetMapping("/free-slots")
    public List<TimeSlot> getFreeSlots(@RequestParam("date") String date,
                                       @RequestParam(value = "start", defaultValue = "09:00") String start,
                                       @RequestParam(value = "end", defaultValue = "17:00") String end,
                                       @RequestParam(value = "minMinutes", defaultValue = "0") long minMinutes){
        return appointmentService.findFreeSlots(parseDate(date), parseTime(start, "start"),
                parseTime(end, "end"), Duration.ofMinutes(minMinutes));
    }

    //GET /appointments/{id} returns one appointment, or 404 if it does not exist
    @GetMapping("/{id}")
    public AppointmentDto getById(@PathVariable("id") String id) {
        return AppointmentDto.from(appointmentService.getById(id));
    }

    //POST /appointments creates an appointment and returns 201 Created with its location.
    //If no end time is sent, the appointment lasts 30 minutes.
    //If a contact ID is sent, the contact must exist, or the API returns 404
    @PostMapping
    public ResponseEntity<AppointmentDto> create(@RequestBody AppointmentDto request) {
        Appointment appointment;
        if (request.endTime() == null) {
            appointment = new Appointment(request.appointmentId(), wholeSeconds(request.appointmentDate()),
                    request.description());
        } else {
            appointment = new Appointment(request.appointmentId(), wholeSeconds(request.appointmentDate()),
                    wholeSeconds(request.endTime()), request.description());
        }
        if (request.contactId() != null) {
            //getById throws NotFoundException (404) if the contact doesn't exist
            contactService.getById(request.contactId());
            appointment.setContactId(request.contactId());
        }
        appointmentService.add(appointment);
        return ResponseEntity.created(locationOf(appointment.getId())).body(AppointmentDto.from(appointment));
    }

    //PUT /appointments/{id} replaces the appointment's updatable fields.
    //If no end time is sent, the appointment keeps the same length.
    @PutMapping("/{id}")
    public AppointmentDto update(@PathVariable("id") String id, @RequestBody AppointmentUpdateDto request) {
        if (request.endTime() == null) {
            appointmentService.updateAppointment(id, wholeSeconds(request.appointmentDate()),
                    request.description());
        } else {
            appointmentService.updateAppointment(id, wholeSeconds(request.appointmentDate()),
                    wholeSeconds(request.endTime()), request.description());
        }
        return AppointmentDto.from(appointmentService.getById(id));
    }

    //DELETE /appointments/{id} deletes the appointment and returns 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    //MySQL's DATETIME column stores whole seconds. Dropping any fraction of a second here
    //means the time saved in the database is exactly the same as the time in the TreeMap
    private static LocalDateTime wholeSeconds(LocalDateTime value){
        if (value == null){
            return null;
        }
        return value.truncatedTo(ChronoUnit.SECONDS);
    }

    //Builds the URL of the new record
    private static URI locationOf(String id) {
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }

    //Turns text like "2026-12-01T14:30:00" into a date and time, or returns 400 with a clear message
    private static LocalDateTime parseDateTime(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("The '" + name + "' value is required.");
        }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new ValidationException("The '" + name + "' value must look like 2026-12-01T14:30:00.");
        }
    }

    //Turns text like "2026-12-01" into a date, or returns 400 with a clear message
    private static LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new ValidationException("The 'date' value must look like 2026-12-01.");
        }
    }

    //Turns text like "09:00" into a time of day, or returns 400 with a clear message
    private static LocalTime parseTime(String value, String name) {
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new ValidationException("The '" + name + "' value must look like 09:00.");
        }
    }
}
