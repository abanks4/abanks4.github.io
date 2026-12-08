package main;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

//An appointment for the project.
//Enhancement Two added an end time so the service can check for double-booking and find open time.
//If no end time is given, the appointment lasts 30 minutes.
//Enhancement Three added an optional contact ID, which links the appointment to a contact (patient).
//Times should be changed through AppointmentService so the sorted schedule stays up to date.
public final class Appointment implements Entity {

    //How long an appointment lasts when no end time is given
    public static final Duration DEFAULT_DURATION = Duration.ofMinutes(30);

    //The ID and clock are set once when the appointment is created and never change
    private final String appointmentId;
    private final Clock clock;
    private LocalDateTime appointmentDate;   //the start time
    //When the appointment ends
    private LocalDateTime endTime;
    //What the appointment is for
    private String description;
    private String contactId;                //null if the appointment isn't linked to a contact

    //Creates a 30 minute appointment checked against the real current time
    public Appointment(String appointmentId, LocalDateTime appointmentDate, String description){
        this(appointmentId, appointmentDate, description, Clock.systemDefaultZone());
    }

    //Creates a 30 minute appointment checked against the given clock (used in tests)
    public Appointment(String appointmentId, LocalDateTime appointmentDate, String description, Clock clock){
        this(appointmentId, appointmentDate, defaultEnd(appointmentDate), description, clock);
    }

    //Creates an appointment with an end time, checked against the real current time
    public Appointment(String appointmentId, LocalDateTime appointmentDate, LocalDateTime endTime,
                       String description){
        this(appointmentId, appointmentDate, endTime, description, Clock.systemDefaultZone());
    }

    //Creates an appointment with an end time, checked against the given clock (used in tests).
    //All the other public constructors end up here, so the checks are only written once
    public Appointment(String appointmentId, LocalDateTime appointmentDate, LocalDateTime endTime,
                       String description, Clock clock){
        this(appointmentId, clock);
        update(appointmentDate, endTime, description);
    }

    //Sets only the ID and clock. fromDatabase uses this to fill in the rest of the fields itself
    private Appointment(String appointmentId, Clock clock){
        this.clock = Objects.requireNonNull(clock, "clock");
        this.appointmentId = Validator.requireId(appointmentId, "Appointment ID");
    }

    //Rebuilds an appointment from a row in the database.
    //The constructors reject past dates, but an appointment saved last week is in the past now
    //and still needs to be loaded. These values were checked when they were first saved, and the
    //database has its own rules (NOT NULL, lengths, and end time after start time) to protect them
    static Appointment fromDatabase(String appointmentId, LocalDateTime appointmentDate,
                                    LocalDateTime endTime, String description, String contactId){
        Appointment appointment = new Appointment(appointmentId, Clock.systemDefaultZone());
        appointment.appointmentDate = appointmentDate;
        appointment.endTime = endTime;
        appointment.description = description;
        appointment.contactId = contactId;
        return appointment;
    }

    //Returns the appointment ID
    @Override
    public String getId(){
        return appointmentId;
    }

    //Returns the start time
    public LocalDateTime getAppointmentDate(){
        return appointmentDate;
    }

    //Returns the end time
    public LocalDateTime getEndTime(){
        return endTime;
    }

    //Returns how long the appointment lasts
    public Duration getDuration(){
        return Duration.between(appointmentDate, endTime);
    }

    //Returns the description
    public String getDescription(){
        return description;
    }

    //Returns the ID of the linked contact, or null if there isn't one
    public String getContactId(){
        return contactId;
    }

    //Moves the appointment to a new start time and keeps the same length
    public void setAppointmentDate(LocalDateTime appointmentDate){
        LocalDateTime checkedStart = Validator.requireFutureDate(appointmentDate, clock);
        Duration length = getDuration();

        this.appointmentDate = checkedStart;
        this.endTime = checkedStart.plus(length);
    }

    //Changes the description. It is checked first, so a bad value leaves the old one in place
    public void setDescription(String description){
        this.description = checkDescription(description);
    }

    //Links the appointment to a contact. Null means no contact.
    //A contact ID follows the same rules as every other ID
    public void setContactId(String contactId){
        if (contactId == null){
            this.contactId = null;
        } else {
            this.contactId = Validator.requireId(contactId, "Contact ID");
        }
    }

    //Changes the start time and description and keeps the same length.
    //Both are checked first, so a bad value leaves the appointment unchanged
    public void update(LocalDateTime appointmentDate, String description){
        LocalDateTime newEnd = null;
        if (appointmentDate != null){
            newEnd = appointmentDate.plus(getDuration());
        }
        update(appointmentDate, newEnd, description);
    }

    //Changes the start time, end time, and description.
    //Everything is checked first, so a bad value leaves the appointment unchanged
    public void update(LocalDateTime appointmentDate, LocalDateTime endTime, String description){
        validateUpdate(appointmentDate, endTime, description);

        this.appointmentDate = appointmentDate;
        this.endTime = endTime;
        this.description = description;
    }

    //Checks new values without changing anything.
    //AppointmentService calls this before it checks the schedule for conflicts
    public void validateUpdate(LocalDateTime appointmentDate, LocalDateTime endTime, String description){
        Validator.requireFutureDate(appointmentDate, clock);
        Validator.requireEndAfterStart(appointmentDate, endTime);
        checkDescription(description);
    }

    //Returns the end time of a 30 minute appointment that starts at the given time.
    //This is static because it is called before the object is finished being built
    private static LocalDateTime defaultEnd(LocalDateTime start){
        if (start == null){
            return null;
        }
        return start.plus(DEFAULT_DURATION);
    }

    //Description is required and cannot be longer than 50 characters
    private static String checkDescription(String value){
        return Validator.requireText(value, "Description", Validator.MAX_DESCRIPTION_LENGTH);
    }
}
