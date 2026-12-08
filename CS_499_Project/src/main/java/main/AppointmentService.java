package main;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.swing.*;
import java.time.*;
import java.util.*;

//Stores appointments and works as a scheduler.
//The repository (a HashMap in the unit tests, MySQL in the API) finds an appointment by ID.
//The TreeMap here keeps appointments sorted by start time instead of checking every appointment.
//Enhancement Three: appointments are saved in MySQL, so they are still there after the server
//restarts. When the service starts, it loads every saved appointment into the TreeMap.
@Service
public class AppointmentService extends BaseService<Appointment> {

    //Every appointment sorted by start time. Appointments can't overlap,
    //so no two share a start time and the start time can be used as the key
    private final TreeMap<LocalDateTime, Appointment> byStartTime = new TreeMap<>();

    //Where appointments are saved. Kept here too so the service can save changes after rescheduling
    private final AppointmentRepository appointmentRepository;

    //Decides what "now" is when finding the next appointment
    private final Clock clock;

    //Keeps appointments in a HashMap and uses the real current time
    public AppointmentService(){
        this(new InMemoryAppointmentRepository(), Clock.systemDefaultZone());
    }

    //Keeps appointments in a HashMap and uses the given clock so tests can control what "now" is
    public AppointmentService(Clock clock){
        this(new InMemoryAppointmentRepository(), clock);
    }

    //Keeps appointments in the given repository. Spring uses this constructor and passes in
    //MySqlAppointmentRepository
    @Autowired
    public AppointmentService(AppointmentRepository appointmentRepository){
        this(appointmentRepository, Clock.systemDefaultZone());
    }

    //All the other constructors end up here
    private AppointmentService(AppointmentRepository appointmentRepository, Clock clock){
        super(appointmentRepository);
        this.appointmentRepository = appointmentRepository;
        this.clock = Objects.requireNonNull(clock, "clock");

        //Load the saved appointments into the sorted schedule
        for (Appointment appointment : appointmentRepository.findAll()){
            byStartTime.put(appointment.getAppointmentDate(), appointment);
        }
    }

    //The name used in error messages, like "Appointment with ID A1 was not found."
    @Override
    protected String recordType(){
        return "Appointment";
    }

    //Adds an appointment if the ID is unique and the time is free.
    //The appointment is saved in the repository and added to the TreeMap
    @Override
    public synchronized void add(Appointment appointment){
        if (appointment == null){
            throw new ValidationException("Appointment cannot be null.");
        }
        //Check for a duplicate ID first so the user gets the right error message
        if (containsId(appointment.getId())){
            throw new DuplicateIdException(recordType(), appointment.getId());
        }
        //Then make sure the time does not overlap another appointment
        Appointment conflict = findConflict(appointment.getAppointmentDate(), appointment.getEndTime());
        if (conflict != null){
            throw new ConflictException(conflict);
        }

        //Save first. If the database rejects it, the TreeMap is never changed
        super.add(appointment);
        byStartTime.put(appointment.getAppointmentDate(), appointment);
    }

    //Deletes an appointment from the repository and the TreeMap
    @Override
    public synchronized void delete(String appointmentId){
        Appointment appointment = getById(appointmentId);
        super.delete(appointmentId);
        byStartTime.remove(appointment.getAppointmentDate());
    }

    //Moves an appointment to a new start time and keeps the same length
    public synchronized void updateDate(String appointmentId, LocalDateTime appointmentDate){
        Appointment appointment = getById(appointmentId);
        reschedule(appointment, appointmentDate, sameLengthEnd(appointment, appointmentDate),
                appointment.getDescription());
    }

    //Changes the description. The time doesn't change, but the TreeMap is given the
    //updated appointment so the schedule shows the new description
    public synchronized void updateDescription(String appointmentId, String description){
        update(appointmentId, appointment -> appointment.setDescription(description));
        Appointment updated = getById(appointmentId);
        byStartTime.put(updated.getAppointmentDate(), updated);
    }

    //Changes the start time and description and keeps the same length
    public synchronized void updateAppointment(String appointmentId, LocalDateTime appointmentDate,
                                               String description){
        Appointment appointment = getById(appointmentId);
        reschedule(appointment, appointmentDate, sameLengthEnd(appointment, appointmentDate), description);
    }

    //Changes the start time, end time, and description
    public synchronized void updateAppointment(String appointmentId, LocalDateTime appointmentDate,
                                               LocalDateTime endTime, String description){
        Appointment appointment = getById(appointmentId);
        reschedule(appointment, appointmentDate, endTime, description);
    }

    //Moves an appointment to a new time. If anything fails, the appointment
    //and the TreeMap are left exactly the way they were
    private void reschedule(Appointment appointment, LocalDateTime start, LocalDateTime end,
                            String description){
        //Check the new values without changing anything
        appointment.validateUpdate(start, end, description);

        //Take the appointment out of the TreeMap so it can't conflict with itself
        LocalDateTime oldStart = appointment.getAppointmentDate();
        Appointment old = byStartTime.remove(oldStart);

        //If the new time is taken, put the appointment back and stop
        Appointment conflict = findConflict(start, end);
        if (conflict != null){
            byStartTime.put(oldStart, old);
            throw new ConflictException(conflict);
        }

        //Make the change, save it, and put the appointment back under its new start time
        appointment.update(start, end, description);
        appointmentRepository.update(appointment);
        byStartTime.put(start, appointment);
    }

    //Returns the end time that keeps the appointment the same length at its new start time
    private static LocalDateTime sameLengthEnd(Appointment appointment, LocalDateTime newStart){
        if (newStart == null){
            return null;
        }
        return newStart.plus(appointment.getDuration());
    }

    //Returns true if no appointment overlaps the given time
    public synchronized boolean isTimeAvailable(LocalDateTime start, LocalDateTime end){
        return findConflict(start, end) == null;
    }

    //Finds an appointment that overlaps the given time, or returns null if the time is free.
    //Back-to-back appointments (one ends exactly when the next starts) do not overlap.
    //Since the schedule never has overlapping appointments, only the two neighbors need to be
    //checked, which takes O(log n) instead of O(n) for checking every appointment
    private Appointment findConflict(LocalDateTime start, LocalDateTime end){
        //The appointment starting at or just before the new start time.
        //It overlaps if it is still going when the new one starts
        Map.Entry<LocalDateTime, Appointment> before = byStartTime.floorEntry(start);
        if (before != null && before.getValue().getEndTime().isAfter(start)){
            return before.getValue();
        }

        //The appointment starting just after the new start time.
        //It overlaps if it starts before the new one ends
        Map.Entry<LocalDateTime, Appointment> after = byStartTime.higherEntry(start);
        if (after != null && after.getKey().isBefore(end)){
            return after.getValue();
        }
        return null;
    }

    //Returns every appointment in order by start time
    public synchronized List<Appointment> getSchedule(){
        return new ArrayList<>(byStartTime.values());
    }

    //Returns the appointments that start from "from" up to, but not including, "to" in order.
    public synchronized List<Appointment> getAppointmentsBetween(LocalDateTime from, LocalDateTime to){
        if (from == null || to == null){
            throw new ValidationException("Both the start and the end of the range are required.");
        }
        if (!from.isBefore(to)){
            throw new ValidationException("The start of the range must be before the end.");
        }
        return new ArrayList<>(byStartTime.subMap(from, true, to, false).values());
    }

    //Returns every appointment for one contact in order by start time.
    public synchronized List<Appointment> getAppointmentsForContact(String contactId){
        if (contactId == null || contactId.isBlank()){
            throw new ValidationException("Contact ID is required.");
        }
        return appointmentRepository.findByContactId(contactId);
    }

    //Returns the next appointment that starts now or later, or an empty Optional if there is none.
    public synchronized Optional<Appointment> getNextAppointment(){
        Map.Entry<LocalDateTime, Appointment> next = byStartTime.ceilingEntry(LocalDateTime.now(clock));
        if (next == null){
            return Optional.empty();
        }
        return Optional.of(next.getValue());
    }

    //Finds the open blocks of time on one day that last at least minLength.
    //A "cursor" marks the earliest time known to be free. The method goes through the day's
    //appointments in order, and any gap between the cursor and the next appointment is open time.
    //The TreeMap keeps appointments sorted already, so no sorting is needed.
    public synchronized List<TimeSlot> findFreeSlots(LocalDate date, LocalTime dayStart, LocalTime dayEnd,
                                                     Duration minLength){
        if (date == null || dayStart == null || dayEnd == null || minLength == null){
            throw new ValidationException("The date, start time, end time, and minimum length are required.");
        }
        if (!dayStart.isBefore(dayEnd)){
            throw new ValidationException("The start of the day must be before the end of the day.");
        }
        if (minLength.isNegative()){
            throw new ValidationException("The minimum length cannot be negative.");
        }

        LocalDateTime windowStart = date.atTime(dayStart);
        LocalDateTime windowEnd = date.atTime(dayEnd);
        List<TimeSlot> freeSlots = new ArrayList<>();
        LocalDateTime cursor = windowStart;

        //An appointment that started before the window might still be going when it opens
        Map.Entry<LocalDateTime, Appointment> earlier = byStartTime.lowerEntry(windowStart);
        if (earlier != null && earlier.getValue().getEndTime().isAfter(cursor)){
            cursor = earlier.getValue().getEndTime();
        }

        //Go through the appointments that start during the window, already in order
        for (Appointment appointment : byStartTime.subMap(windowStart, true, windowEnd, false).values()){
            //If the appointment starts after the cursor, the time in between is open
            if (appointment.getAppointmentDate().isAfter(cursor)){
                addIfLongEnough(freeSlots, cursor, appointment.getAppointmentDate(), minLength);
            }
            //Move the cursor to the end of this appointment
            if (appointment.getEndTime().isAfter(cursor)){
                cursor = appointment.getEndTime();
            }
        }

        //Whatever time is left after the last appointment is open too
        if (cursor.isBefore(windowEnd)){
            addIfLongEnough(freeSlots, cursor, windowEnd, minLength);
        }
        return freeSlots;
    }

    //Adds the open time to the list only if it is at least the minimum length
    private static void addIfLongEnough(List<TimeSlot> slots, LocalDateTime start, LocalDateTime end,
                                        Duration minLength){
        if (Duration.between(start, end).compareTo(minLength) >= 0){
            slots.add(new TimeSlot(start, end));
        }
    }
}