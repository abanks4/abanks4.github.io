package test;

import main.Appointment;
import main.AppointmentService;
import main.DuplicateIdException;
import main.NotFoundException;
import main.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// Tests adding, finding, updating, and deleting appointments.
// The scheduling features from Enhancement Two are tested in AppointmentScheduleTest.
class AppointmentServiceTest {

    // A new service is made before every test
    private AppointmentService service;

    // Whole minutes, so the dates are easy to compare
    private LocalDateTime getFutureDate(int daysFromNow) {
        return LocalDateTime.now().plusDays(daysFromNow).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    // Runs before every test, so each test starts with a new service holding one appointment
    @BeforeEach
    void setUp() {
        service = new AppointmentService();
        service.add(new Appointment("12345", getFutureDate(1), "Description"));
    }

    // ----- Add -----

    // An added appointment can be found by its ID
    @Test
    void testAddAppointment() {
        Appointment appointment = service.getById("12345");
        assertEquals(getFutureDate(1), appointment.getAppointmentDate());
        assertEquals("Description", appointment.getDescription());
    }

    // A second appointment with the same ID is rejected
    @Test
    void testAddAppointmentDuplicateId() {
        assertThrows(DuplicateIdException.class, ()->{
            service.add(new Appointment("12345", getFutureDate(5), "Other"));
        });
    }

    // A null appointment is rejected
    @Test
    void testAddAppointmentNull() {
        assertThrows(ValidationException.class, ()->{
            service.add(null);
        });
    }

    // getAll() returns every appointment
    @Test
    void testGetAll() {
        service.add(new Appointment("67890", getFutureDate(2), "Other"));
        assertEquals(2, service.getAll().size());
    }

    // ----- Find and delete -----

    // Looking up a missing ID gives a clear "not found" error
    @Test
    void testGetByIdNotFound() {
        NotFoundException exception = assertThrows(NotFoundException.class, ()->{
            service.getById("98765");
        });
        assertEquals("Appointment with ID 98765 was not found.", exception.getMessage());
    }

    // A deleted appointment is removed from the service and the schedule
    @Test
    void testDeleteAppointment() {
        service.delete("12345");
        assertThrows(NotFoundException.class, ()->{
            service.getById("12345");
        });
        assertEquals(0, service.getSchedule().size());
    }

    // Deleting a missing ID gives a "not found" error
    @Test
    void testDeleteAppointmentInvalid() {
        assertThrows(NotFoundException.class, ()->{
            service.delete("98765");
        });
    }

    // Deleting a null ID is rejected
    @Test
    void testDeleteAppointmentNull() {
        assertThrows(ValidationException.class, ()->{
            service.delete(null);
        });
    }

    // ----- Update -----

    // A new description shows up in the service and in the sorted schedule
    @Test
    void testUpdateDescription() {
        service.updateDescription("12345", "New Description");
        assertEquals("New Description", service.getById("12345").getDescription());
        // The sorted schedule shows the new description too
        assertEquals("New Description", service.getSchedule().get(0).getDescription());
    }

    // A missing description is rejected and the old one is kept
    @Test
    void testUpdateDescriptionInvalid() {
        assertThrows(ValidationException.class, ()->{
            service.updateDescription("12345", null);
        });
        assertEquals("Description", service.getById("12345").getDescription());
    }

    // The appointment can be moved to a new date
    @Test
    void testUpdateDate() {
        service.updateDate("12345", getFutureDate(3));
        assertEquals(getFutureDate(3), service.getById("12345").getAppointmentDate());
    }

    // Moving to a past date is rejected and the old date is kept
    @Test
    void testUpdateDatePast() {
        assertThrows(ValidationException.class, ()->{
            service.updateDate("12345", LocalDateTime.now().minusDays(1));
        });
        assertEquals(getFutureDate(1), service.getById("12345").getAppointmentDate());
    }

    // updateAppointment() changes the date and description at once
    @Test
    void testUpdateAppointment() {
        service.updateAppointment("12345", getFutureDate(4), "Moved");
        Appointment appointment = service.getById("12345");
        assertEquals(getFutureDate(4), appointment.getAppointmentDate());
        assertEquals("Moved", appointment.getDescription());
    }

    // Updating a missing appointment gives a "not found" error
    @Test
    void testUpdateAppointmentNotFound() {
        assertThrows(NotFoundException.class, ()->{
            service.updateDescription("98765", "New Description");
        });
    }
}
