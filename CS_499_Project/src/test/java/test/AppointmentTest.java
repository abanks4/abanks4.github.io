package test;

import main.Appointment;
import main.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

// Tests the Appointment class.
// A fixed clock is used, so "now" is always 8:00 AM on January 1, 2030. This means the
// tests give the same result no matter what day they are run.
class AppointmentTest {

    // A clock stopped at 8:00 AM on January 1, 2030, and the "now" and "tomorrow" times built from it
    private final Clock clock = Clock.fixed(Instant.parse("2030-01-01T08:00:00Z"), ZoneOffset.UTC);
    private final LocalDateTime now = LocalDateTime.now(clock);
    private final LocalDateTime tomorrow = now.plusDays(1);

    // A valid appointment that the tests can change
    private Appointment createAppointment() {
        return new Appointment("12345", tomorrow, "Description", clock);
    }

    // A valid appointment stores every value it was given and starts with no contact
    @Test
    void testAppointmentClass() {
        Appointment appointment = createAppointment();
        assertEquals("12345", appointment.getId());
        assertEquals(tomorrow, appointment.getAppointmentDate());
        assertEquals("Description", appointment.getDescription());
        assertNull(appointment.getContactId());
    }

    // ----- Appointment ID -----

    // An ID of exactly 10 characters is allowed
    @Test
    void testAppointmentIdBoundaryValid() {
        Appointment appointment = new Appointment("1234567890", tomorrow, "Description", clock);
        assertEquals("1234567890", appointment.getId());
    }

    // An ID longer than 10 characters is rejected
    @Test
    void testAppointmentIdLong() {
        assertThrows(ValidationException.class, ()->{
            new Appointment("12345678901", tomorrow, "Description", clock);
        });
    }

    // A missing ID is rejected
    @Test
    void testAppointmentIdNull() {
        assertThrows(ValidationException.class, ()->{
            new Appointment(null, tomorrow, "Description", clock);
        });
    }

    // ----- Appointment date -----

    // An appointment can start at exactly the current time
    @Test
    void testAppointmentDateNow() {
        // Exactly "now" is not in the past, so it is allowed
        Appointment appointment = new Appointment("12345", now, "Description", clock);
        assertEquals(now, appointment.getAppointmentDate());
    }

    // A date even one minute in the past is rejected
    @Test
    void testAppointmentDatePast() {
        assertThrows(ValidationException.class, ()->{
            new Appointment("12345", now.minusMinutes(1), "Description", clock);
        });
    }

    // A missing date is rejected
    @Test
    void testAppointmentDateNull() {
        assertThrows(ValidationException.class, ()->{
            new Appointment("12345", null, "Description", clock);
        });
    }

    // A past date gives a clear error message
    @Test
    void testAppointmentDatePastErrorMessage() {
        ValidationException exception = assertThrows(ValidationException.class, ()->{
            new Appointment("12345", now.minusDays(1), "Description", clock);
        });
        assertEquals("Appointment date cannot be in the past.", exception.getMessage());
    }

    // ----- Description -----

    // A description of exactly 50 characters is allowed
    @Test
    void testDescriptionBoundaryValid() {
        String fifty = "12345678901234567890123456789012345678901234567890";
        Appointment appointment = new Appointment("12345", tomorrow, fifty, clock);
        assertEquals(fifty, appointment.getDescription());
    }

    // A description longer than 50 characters is rejected
    @Test
    void testDescriptionLong() {
        assertThrows(ValidationException.class, ()->{
            new Appointment("12345", tomorrow, "123456789012345678901234567890123456789012345678901", clock);
        });
    }

    // A missing description is rejected
    @Test
    void testDescriptionNull() {
        assertThrows(ValidationException.class, ()->{
            new Appointment("12345", tomorrow, null, clock);
        });
    }

    // ----- End time (Enhancement Two) -----

    // Without an end time, the appointment lasts 30 minutes
    @Test
    void testDefaultLengthIsThirtyMinutes() {
        Appointment appointment = createAppointment();
        assertEquals(tomorrow.plusMinutes(30), appointment.getEndTime());
        assertEquals(Duration.ofMinutes(30), appointment.getDuration());
    }

    // The end time given is used, and the length is worked out from it
    @Test
    void testEndTimeGiven() {
        Appointment appointment = new Appointment("12345", tomorrow, tomorrow.plusHours(2), "Description", clock);
        assertEquals(tomorrow.plusHours(2), appointment.getEndTime());
        assertEquals(Duration.ofHours(2), appointment.getDuration());
    }

    // An end time before the start time is rejected
    @Test
    void testEndTimeBeforeStart() {
        assertThrows(ValidationException.class, ()->{
            new Appointment("12345", tomorrow, tomorrow.minusMinutes(1), "Description", clock);
        });
    }

    // An end time equal to the start time is rejected with a clear message
    @Test
    void testEndTimeSameAsStart() {
        ValidationException exception = assertThrows(ValidationException.class, ()->{
            new Appointment("12345", tomorrow, tomorrow, "Description", clock);
        });
        assertEquals("End time must be after the start time.", exception.getMessage());
    }

    // A missing end time is rejected when the end-time constructor is used
    @Test
    void testEndTimeNull() {
        LocalDateTime noEnd = null;
        assertThrows(ValidationException.class, ()->{
            new Appointment("12345", tomorrow, noEnd, "Description", clock);
        });
    }

    // ----- Setters -----

    // Moving the start time keeps the appointment the same length
    @Test
    void testSetAppointmentDateKeepsLength() {
        Appointment appointment = new Appointment("12345", tomorrow, tomorrow.plusHours(1), "Description", clock);
        appointment.setAppointmentDate(tomorrow.plusDays(1));
        assertEquals(tomorrow.plusDays(1), appointment.getAppointmentDate());
        assertEquals(tomorrow.plusDays(1).plusHours(1), appointment.getEndTime());
    }

    // Moving to a past date is rejected and the old date is kept
    @Test
    void testSetAppointmentDatePast() {
        Appointment appointment = createAppointment();
        assertThrows(ValidationException.class, ()->{
            appointment.setAppointmentDate(now.minusDays(1));
        });
        assertEquals(tomorrow, appointment.getAppointmentDate());
    }

    // The description can be changed
    @Test
    void testSetDescription() {
        Appointment appointment = createAppointment();
        appointment.setDescription("New Description");
        assertEquals("New Description", appointment.getDescription());
    }

    // A bad description leaves the old description in place
    @Test
    void testSetDescriptionInvalidKeepsOldValue() {
        Appointment appointment = createAppointment();
        assertThrows(ValidationException.class, ()->{
            appointment.setDescription(null);
        });
        assertEquals("Description", appointment.getDescription());
    }

    // ----- Update -----

    // update() without an end time keeps the same length
    @Test
    void testUpdateKeepsLength() {
        Appointment appointment = new Appointment("12345", tomorrow, tomorrow.plusMinutes(45), "Description", clock);
        appointment.update(tomorrow.plusHours(3), "Moved");
        assertEquals(tomorrow.plusHours(3), appointment.getAppointmentDate());
        assertEquals(tomorrow.plusHours(3).plusMinutes(45), appointment.getEndTime());
        assertEquals("Moved", appointment.getDescription());
    }

    // update() with an end time changes the length
    @Test
    void testUpdateWithEndTime() {
        Appointment appointment = createAppointment();
        appointment.update(tomorrow.plusHours(1), tomorrow.plusHours(3), "Longer");
        assertEquals(Duration.ofHours(2), appointment.getDuration());
    }

    // If one value in update() is bad, nothing changes
    @Test
    void testUpdateOneBadValueChangesNothing() {
        Appointment appointment = createAppointment();
        assertThrows(ValidationException.class, ()->{
            appointment.update(tomorrow.plusDays(1), null);
        });
        assertEquals(tomorrow, appointment.getAppointmentDate());
        assertEquals("Description", appointment.getDescription());
    }

    // validateUpdate() only checks the values and never changes the appointment
    @Test
    void testValidateUpdateDoesNotChangeAnything() {
        Appointment appointment = createAppointment();
        appointment.validateUpdate(tomorrow.plusDays(2), tomorrow.plusDays(2).plusHours(1), "Other");
        assertEquals(tomorrow, appointment.getAppointmentDate());
        assertEquals("Description", appointment.getDescription());
    }

    // ----- Contact ID (Enhancement Three) -----

    // An appointment can be linked to a contact
    @Test
    void testSetContactId() {
        Appointment appointment = createAppointment();
        appointment.setContactId("C1");
        assertEquals("C1", appointment.getContactId());
    }

    // The contact link can be removed by setting it to null
    @Test
    void testSetContactIdBackToNull() {
        Appointment appointment = createAppointment();
        appointment.setContactId("C1");
        appointment.setContactId(null);
        assertNull(appointment.getContactId());
    }

    // A contact ID longer than 10 characters is rejected
    @Test
    void testSetContactIdLong() {
        Appointment appointment = createAppointment();
        assertThrows(ValidationException.class, ()->{
            appointment.setContactId("12345678901");
        });
    }

    // A contact ID of only spaces is rejected
    @Test
    void testSetContactIdBlank() {
        Appointment appointment = createAppointment();
        assertThrows(ValidationException.class, ()->{
            appointment.setContactId(" ");
        });
    }
}