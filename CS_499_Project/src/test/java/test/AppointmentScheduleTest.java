package test;

import main.Appointment;
import main.AppointmentService;
import main.ConflictException;
import main.DuplicateIdException;
import main.TimeSlot;
import main.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// Tests the scheduling features added in Enhancement Two: the double-booking check,
// rescheduling, searching by date, the next appointment, and the free-time finder.
// A fixed clock makes "now" 8:00 AM on January 1, 2030, and the tests book appointments
// on January 2, 2030, so the results are the same every time.
class AppointmentScheduleTest {

    // A clock stopped at 8:00 AM on January 1, 2030, so "now" never changes
    private final Clock clock = Clock.fixed(Instant.parse("2030-01-01T08:00:00Z"), ZoneOffset.UTC);
    // Every test books its appointments on January 2, 2030
    private static final LocalDate DAY = LocalDate.of(2030, 1, 2);
    // A new service is made before every test
    private AppointmentService service;

    // Returns a time on the test day, like at(9, 30) for 9:30 AM
    private LocalDateTime at(int hour, int minute) {
        return DAY.atTime(hour, minute);
    }

    // Books an appointment on the test day
    private void book(String id, int startHour, int startMinute, int endHour, int endMinute) {
        service.add(new Appointment(id, at(startHour, startMinute), at(endHour, endMinute), "Visit", clock));
    }

    @BeforeEach
    void setUp() {
        service = new AppointmentService(clock);
    }

    // ----- Double-booking check -----

    // A new appointment that starts during another one is rejected
    @Test
    void testOverlapStartsDuringExisting() {
        book("A1", 9, 0, 10, 0);
        assertThrows(ConflictException.class, ()->{
            book("A2", 9, 30, 10, 30);
        });
    }

    // A new appointment that ends during another one is rejected
    @Test
    void testOverlapEndsDuringExisting() {
        book("A1", 9, 0, 10, 0);
        assertThrows(ConflictException.class, ()->{
            book("A2", 8, 30, 9, 15);
        });
    }

    // A new appointment that covers another one completely is rejected
    @Test
    void testOverlapCoversExisting() {
        book("A1", 9, 0, 10, 0);
        assertThrows(ConflictException.class, ()->{
            book("A2", 8, 0, 11, 0);
        });
    }

    // A new appointment that fits inside another one is rejected
    @Test
    void testOverlapInsideExisting() {
        book("A1", 9, 0, 12, 0);
        assertThrows(ConflictException.class, ()->{
            book("A2", 10, 0, 10, 30);
        });
    }

    // Even a one-minute overlap is caught
    @Test
    void testOverlapByOneMinute() {
        // The smallest possible overlap: A2 starts one minute before A1 ends
        book("A1", 9, 0, 9, 30);
        assertThrows(ConflictException.class, ()->{
            book("A2", 9, 29, 10, 0);
        });
    }

    // Two appointments can't start at the same time
    @Test
    void testSameStartTime() {
        book("A1", 9, 0, 9, 30);
        assertThrows(ConflictException.class, ()->{
            book("A2", 9, 0, 9, 15);
        });
    }

    // An appointment can start exactly when another one ends
    @Test
    void testBackToBackAfterAllowed() {
        book("A1", 9, 0, 10, 0);
        book("A2", 10, 0, 10, 30);
        assertEquals(2, service.getSchedule().size());
    }

    // An appointment can end exactly when another one starts
    @Test
    void testBackToBackBeforeAllowed() {
        book("A1", 9, 0, 10, 0);
        book("A2", 8, 30, 9, 0);
        assertEquals(2, service.getSchedule().size());
    }

    // The conflict message says which appointment is in the way
    @Test
    void testConflictMessage() {
        book("A1", 9, 0, 10, 0);
        ConflictException exception = assertThrows(ConflictException.class, ()->{
            book("A2", 9, 30, 10, 30);
        });
        assertEquals("Appointment time overlaps an existing appointment from 2030-01-02T09:00 to 2030-01-02T10:00.",
                exception.getMessage());
    }

    // A duplicate ID is reported before a time conflict
    @Test
    void testDuplicateIdCheckedBeforeConflict() {
        // Same ID and same time: the user should hear about the duplicate ID
        book("A1", 9, 0, 10, 0);
        assertThrows(DuplicateIdException.class, ()->{
            book("A1", 9, 0, 10, 0);
        });
    }

    // A rejected appointment is not added anywhere
    @Test
    void testFailedAddChangesNothing() {
        book("A1", 9, 0, 10, 0);
        assertThrows(ConflictException.class, ()->{
            book("A2", 9, 30, 10, 30);
        });
        assertEquals(1, service.getSchedule().size());
        assertEquals(1, service.getAll().size());
    }

    // isTimeAvailable() says whether a time is free
    @Test
    void testIsTimeAvailable() {
        book("A1", 9, 0, 10, 0);
        assertFalse(service.isTimeAvailable(at(9, 30), at(10, 30)));
        assertTrue(service.isTimeAvailable(at(10, 0), at(11, 0)));
    }

    // Deleting an appointment makes its time free again
    @Test
    void testDeleteFreesTheTime() {
        book("A1", 9, 0, 10, 0);
        service.delete("A1");
        assertTrue(service.isTimeAvailable(at(9, 0), at(10, 0)));
    }

    // ----- Rescheduling -----

    // An appointment can move to a time that overlaps its own old time
    @Test
    void testRescheduleOverlappingItself() {
        // Moving 15 minutes later overlaps the old time, but it can't conflict with itself
        book("A1", 9, 0, 10, 0);
        service.updateDate("A1", at(9, 15));
        assertEquals(at(9, 15), service.getById("A1").getAppointmentDate());
        assertEquals(at(10, 15), service.getById("A1").getEndTime());
    }

    // Moving into another appointment's time is rejected and nothing changes
    @Test
    void testRescheduleIntoConflict() {
        book("A1", 9, 0, 10, 0);
        book("A2", 11, 0, 12, 0);
        assertThrows(ConflictException.class, ()->{
            service.updateDate("A1", at(11, 30));
        });
        // A1 is still at its old time, and its old time is still taken
        assertEquals(at(9, 0), service.getById("A1").getAppointmentDate());
        assertFalse(service.isTimeAvailable(at(9, 0), at(9, 30)));
    }

    // After moving, the old time is free and the new time is taken
    @Test
    void testRescheduleFreesOldTime() {
        book("A1", 9, 0, 10, 0);
        service.updateDate("A1", at(14, 0));
        assertTrue(service.isTimeAvailable(at(9, 0), at(10, 0)));
        assertFalse(service.isTimeAvailable(at(14, 0), at(15, 0)));
    }

    // Rescheduling with a new end time changes the length
    @Test
    void testRescheduleWithNewEndTime() {
        book("A1", 9, 0, 10, 0);
        service.updateAppointment("A1", at(13, 0), at(15, 0), "Longer");
        Appointment appointment = service.getById("A1");
        assertEquals(Duration.ofHours(2), appointment.getDuration());
        assertEquals("Longer", appointment.getDescription());
    }

    // A rescheduling with bad values changes nothing
    @Test
    void testRescheduleInvalidChangesNothing() {
        book("A1", 9, 0, 10, 0);
        assertThrows(ValidationException.class, ()->{
            service.updateAppointment("A1", at(13, 0), at(12, 0), "Backwards");
        });
        assertEquals(at(9, 0), service.getById("A1").getAppointmentDate());
        assertFalse(service.isTimeAvailable(at(9, 0), at(9, 30)));
    }

    // ----- Searching the schedule -----

    // getSchedule() returns appointments sorted by start time
    @Test
    void testScheduleInOrder() {
        book("A1", 14, 0, 15, 0);
        book("A2", 9, 0, 10, 0);
        book("A3", 11, 0, 12, 0);
        List<Appointment> schedule = service.getSchedule();
        assertEquals("A2", schedule.get(0).getId());
        assertEquals("A3", schedule.get(1).getId());
        assertEquals("A1", schedule.get(2).getId());
    }

    // Only appointments that start inside the range are returned
    @Test
    void testAppointmentsBetween() {
        book("A1", 9, 0, 10, 0);
        book("A2", 11, 0, 12, 0);
        book("A3", 14, 0, 15, 0);
        List<Appointment> found = service.getAppointmentsBetween(at(10, 0), at(14, 0));
        assertEquals(1, found.size());
        assertEquals("A2", found.get(0).getId());
    }

    // The start of the range is included and the end is not
    @Test
    void testAppointmentsBetweenStartIncludedEndExcluded() {
        book("A1", 9, 0, 10, 0);
        book("A2", 11, 0, 12, 0);
        List<Appointment> found = service.getAppointmentsBetween(at(9, 0), at(11, 0));
        assertEquals(1, found.size());
        assertEquals("A1", found.get(0).getId());
    }

    // An empty range returns an empty list
    @Test
    void testAppointmentsBetweenNone() {
        book("A1", 9, 0, 10, 0);
        assertTrue(service.getAppointmentsBetween(at(12, 0), at(13, 0)).isEmpty());
    }

    // A range that ends before it starts is rejected
    @Test
    void testAppointmentsBetweenBackwards() {
        assertThrows(ValidationException.class, ()->{
            service.getAppointmentsBetween(at(12, 0), at(9, 0));
        });
    }

    // A range with a missing date is rejected
    @Test
    void testAppointmentsBetweenNull() {
        assertThrows(ValidationException.class, ()->{
            service.getAppointmentsBetween(null, at(9, 0));
        });
    }

    // ----- Next appointment -----

    // With no appointments, there is no next appointment
    @Test
    void testNextAppointmentEmpty() {
        Optional<Appointment> next = service.getNextAppointment();
        assertFalse(next.isPresent());
    }

    // The next appointment is the soonest one, not the first one added
    @Test
    void testNextAppointment() {
        book("A1", 14, 0, 15, 0);
        book("A2", 9, 0, 10, 0);
        Optional<Appointment> next = service.getNextAppointment();
        assertTrue(next.isPresent());
        assertEquals("A2", next.get().getId());
    }

    // ----- Free-time finder -----

    // An empty day is one open slot from 9:00 to 17:00
    @Test
    void testFreeSlotsEmptyDay() {
        List<TimeSlot> slots = service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ZERO);
        assertEquals(1, slots.size());
        assertEquals(at(9, 0), slots.get(0).start());
        assertEquals(at(17, 0), slots.get(0).end());
        assertEquals(Duration.ofHours(8), slots.get(0).length());
    }

    // The open times before, between, and after appointments are found
    @Test
    void testFreeSlotsAroundAppointments() {
        book("A1", 10, 0, 11, 0);
        book("A2", 13, 0, 14, 0);
        List<TimeSlot> slots = service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ZERO);
        assertEquals(3, slots.size());
        assertEquals(new TimeSlot(at(9, 0), at(10, 0)), slots.get(0));
        assertEquals(new TimeSlot(at(11, 0), at(13, 0)), slots.get(1));
        assertEquals(new TimeSlot(at(14, 0), at(17, 0)), slots.get(2));
    }

    // Back-to-back appointments leave no gap between them
    @Test
    void testFreeSlotsBackToBackHasNoGap() {
        book("A1", 10, 0, 11, 0);
        book("A2", 11, 0, 12, 0);
        List<TimeSlot> slots = service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ZERO);
        assertEquals(2, slots.size());
        assertEquals(new TimeSlot(at(12, 0), at(17, 0)), slots.get(1));
    }

    // An appointment that started before 9:00 still blocks the time it covers
    @Test
    void testFreeSlotsAppointmentStartsBeforeWindow() {
        // 8:30 to 9:30 starts before the 9:00 window but is still going when it opens
        book("A1", 8, 30, 9, 30);
        List<TimeSlot> slots = service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ZERO);
        assertEquals(1, slots.size());
        assertEquals(at(9, 30), slots.get(0).start());
    }

    // An appointment that runs past 17:00 ends the open time at its start
    @Test
    void testFreeSlotsAppointmentRunsPastWindow() {
        book("A1", 16, 0, 18, 0);
        List<TimeSlot> slots = service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ZERO);
        assertEquals(1, slots.size());
        assertEquals(new TimeSlot(at(9, 0), at(16, 0)), slots.get(0));
    }

    // A fully booked day has no open time
    @Test
    void testFreeSlotsFullDay() {
        book("A1", 9, 0, 17, 0);
        List<TimeSlot> slots = service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ZERO);
        assertTrue(slots.isEmpty());
    }

    // Open times shorter than the minimum length are skipped
    @Test
    void testFreeSlotsMinimumLength() {
        // The 9:00 to 9:30 gap is shorter than 60 minutes, so it is skipped
        book("A1", 9, 30, 10, 0);
        List<TimeSlot> slots = service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ofMinutes(60));
        assertEquals(1, slots.size());
        assertEquals(at(10, 0), slots.get(0).start());
    }

    // A day that ends before it starts is rejected
    @Test
    void testFreeSlotsBackwardsDay() {
        assertThrows(ValidationException.class, ()->{
            service.findFreeSlots(DAY, LocalTime.of(17, 0), LocalTime.of(9, 0), Duration.ZERO);
        });
    }

    // A negative minimum length is rejected
    @Test
    void testFreeSlotsNegativeLength() {
        assertThrows(ValidationException.class, ()->{
            service.findFreeSlots(DAY, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ofMinutes(-1));
        });
    }

    // A missing date is rejected
    @Test
    void testFreeSlotsNullDate() {
        assertThrows(ValidationException.class, ()->{
            service.findFreeSlots(null, LocalTime.of(9, 0), LocalTime.of(17, 0), Duration.ZERO);
        });
    }
}
