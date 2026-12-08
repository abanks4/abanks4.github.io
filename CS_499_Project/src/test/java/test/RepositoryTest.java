package test;

import main.Appointment;
import main.AppointmentService;
import main.Contact;
import main.ContactService;
import main.InMemoryAppointmentRepository;
import main.InMemoryRepository;
import main.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests the Enhancement Three Java classes: the in-memory repositories and services
// that are given a repository. These tests do not use MySQL.
class RepositoryTest {

    // New, empty repositories are made before every test
    private InMemoryRepository<Contact> contactRepository;
    private InMemoryAppointmentRepository appointmentRepository;

    // A date that is always in the future, at 10:00 AM
    private LocalDateTime getFutureDate(int daysFromNow) {
        return LocalDateTime.now().plusDays(daysFromNow).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    // A valid contact with the given ID
    private Contact createContact(String id) {
        return new Contact(id, "First", "Last", "1234567891", "1234 Blue Lane");
    }

    // Runs before every test, so each test starts with empty repositories
    @BeforeEach
    void setUp() {
        contactRepository = new InMemoryRepository<>();
        appointmentRepository = new InMemoryAppointmentRepository();
    }

    // ----- InMemoryRepository -----

    // A stored record can be found by its ID
    @Test
    void testInsertAndFindById() {
        Contact contact = createContact("1");
        contactRepository.insert(contact);
        assertSame(contact, contactRepository.findById("1"));
        assertTrue(contactRepository.existsById("1"));
    }

    // A missing ID returns null instead of throwing an error
    @Test
    void testFindByIdNotFound() {
        assertNull(contactRepository.findById("missing"));
        assertFalse(contactRepository.existsById("missing"));
    }

    // findAll() returns every stored record
    @Test
    void testFindAll() {
        contactRepository.insert(createContact("1"));
        contactRepository.insert(createContact("2"));
        assertEquals(2, contactRepository.findAll().size());
    }

    // update() saves the changes made to a record
    @Test
    void testUpdate() {
        Contact contact = createContact("1");
        contactRepository.insert(contact);
        contact.setFirstName("Changed");
        contactRepository.update(contact);
        assertEquals("Changed", contactRepository.findById("1").getFirstName());
    }

    // A deleted record is no longer stored
    @Test
    void testDeleteById() {
        contactRepository.insert(createContact("1"));
        assertTrue(contactRepository.deleteById("1"));
        assertFalse(contactRepository.existsById("1"));
    }

    // Deleting a missing ID returns false
    @Test
    void testDeleteByIdNotFound() {
        assertFalse(contactRepository.deleteById("missing"));
    }

    // ----- InMemoryAppointmentRepository -----

    // Only the contact's appointments are returned, sorted by start time
    @Test
    void testFindByContactIdInOrder() {
        Appointment later = new Appointment("A1", getFutureDate(5), "Later");
        later.setContactId("C1");
        Appointment sooner = new Appointment("A2", getFutureDate(2), "Sooner");
        sooner.setContactId("C1");
        Appointment otherContact = new Appointment("A3", getFutureDate(3), "Other contact");
        otherContact.setContactId("C2");

        appointmentRepository.insert(later);
        appointmentRepository.insert(sooner);
        appointmentRepository.insert(otherContact);

        List<Appointment> found = appointmentRepository.findByContactId("C1");
        assertEquals(2, found.size());
        // Sorted by start time, even though A2 was added second
        assertEquals("A2", found.get(0).getId());
        assertEquals("A1", found.get(1).getId());
    }

    // A contact with no appointments gets an empty list
    @Test
    void testFindByContactIdNoMatches() {
        appointmentRepository.insert(new Appointment("A1", getFutureDate(1), "No contact"));
        assertTrue(appointmentRepository.findByContactId("C1").isEmpty());
    }

    // ----- Services that are given a repository -----

    // A service saves records in the repository it was given
    @Test
    void testServiceSavesToGivenRepository() {
        ContactService service = new ContactService(contactRepository);
        service.add(createContact("1"));
        // The contact went into the repository that was passed in
        assertTrue(contactRepository.existsById("1"));
    }

    // A service saves updates in its repository
    @Test
    void testServiceUpdateSavesToRepository() {
        ContactService service = new ContactService(contactRepository);
        service.add(createContact("1"));
        service.updateFirstName("1", "Changed");
        assertEquals("Changed", contactRepository.findById("1").getFirstName());
    }

    // A service deletes records from its repository
    @Test
    void testServiceDeleteRemovesFromRepository() {
        ContactService service = new ContactService(contactRepository);
        service.add(createContact("1"));
        service.delete("1");
        assertFalse(contactRepository.existsById("1"));
    }

    // A new service loads the saved appointments into its schedule
    @Test
    void testAppointmentServiceLoadsSavedAppointments() {
        // Appointments already in the repository are like appointments saved before a restart
        appointmentRepository.insert(new Appointment("A1", getFutureDate(1),
                getFutureDate(1).plusHours(1), "Saved earlier"));
        AppointmentService service = new AppointmentService(appointmentRepository);

        // The new service knows about A1, so its time is taken
        assertEquals(1, service.getSchedule().size());
        assertFalse(service.isTimeAvailable(getFutureDate(1).plusMinutes(30), getFutureDate(1).plusMinutes(90)));
    }

    // The service returns the appointments linked to a contact
    @Test
    void testGetAppointmentsForContact() {
        AppointmentService service = new AppointmentService(appointmentRepository);
        Appointment appointment = new Appointment("A1", getFutureDate(1), "Checkup");
        appointment.setContactId("C1");
        service.add(appointment);

        List<Appointment> found = service.getAppointmentsForContact("C1");
        assertEquals(1, found.size());
        assertEquals("A1", found.get(0).getId());
    }

    // A blank contact ID is rejected
    @Test
    void testGetAppointmentsForContactBlankId() {
        AppointmentService service = new AppointmentService(appointmentRepository);
        assertThrows(ValidationException.class, ()->{
            service.getAppointmentsForContact(" ");
        });
    }

    // Rescheduling saves the new time in the repository
    @Test
    void testRescheduleSavesToRepository() {
        AppointmentService service = new AppointmentService(appointmentRepository);
        service.add(new Appointment("A1", getFutureDate(1), "Checkup"));
        service.updateDate("A1", getFutureDate(2));
        assertEquals(getFutureDate(2), appointmentRepository.findById("A1").getAppointmentDate());
    }
}