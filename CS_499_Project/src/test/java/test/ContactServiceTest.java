package test;

import main.Contact;
import main.ContactService;
import main.DuplicateIdException;
import main.NotFoundException;
import main.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the ContactService class. The no-argument constructor keeps contacts in a HashMap,
// so these tests do not need MySQL.
class ContactServiceTest {

    // A new service is made before every test
    private ContactService service;

    // Runs before every test, so each test starts with a new service holding one contact
    @BeforeEach
    void setUp() {
        service = new ContactService();
        service.add(new Contact("12345", "First", "Last", "1234567891", "1234 Blue Lane"));
    }

    // ----- Add -----

    // An added contact can be found by its ID
    @Test
    void testAddContact() {
        Contact contact = service.getById("12345");
        assertEquals("First", contact.getFirstName());
        assertEquals(1, service.getAll().size());
    }

    // A second contact with the same ID is rejected
    @Test
    void testAddContactUniqueId() {
        assertThrows(DuplicateIdException.class, ()->{
            service.add(new Contact("12345", "Blue", "Bowl", "5555555555", "5678 Green Street"));
        });
    }

    // A duplicate ID gives a clear error message
    @Test
    void testAddContactDuplicateMessage() {
        DuplicateIdException exception = assertThrows(DuplicateIdException.class, ()->{
            service.add(new Contact("12345", "Blue", "Bowl", "5555555555", "5678 Green Street"));
        });
        assertEquals("Contact with ID 12345 already exists.", exception.getMessage());
    }

    // A null contact is rejected
    @Test
    void testAddContactNull() {
        assertThrows(ValidationException.class, ()->{
            service.add(null);
        });
    }

    // Contacts with different IDs can both be added
    @Test
    void testAddSecondContact() {
        service.add(new Contact("67890", "Blue", "Bowl", "5555555555", "5678 Green Street"));
        assertEquals(2, service.getAll().size());
    }

    // ----- Find -----

    // Looking up a missing ID gives a clear "not found" error
    @Test
    void testGetByIdNotFound() {
        NotFoundException exception = assertThrows(NotFoundException.class, ()->{
            service.getById("98765");
        });
        assertEquals("Contact with ID 98765 was not found.", exception.getMessage());
    }

    // Looking up a null ID is rejected
    @Test
    void testGetByIdNull() {
        assertThrows(ValidationException.class, ()->{
            service.getById(null);
        });
    }

    // Looking up a blank ID is rejected
    @Test
    void testGetByIdBlank() {
        assertThrows(ValidationException.class, ()->{
            service.getById(" ");
        });
    }

    // ----- Delete -----

    // A deleted contact can no longer be found
    @Test
    void testDeleteContact() {
        service.delete("12345");
        assertThrows(NotFoundException.class, ()->{
            service.getById("12345");
        });
        assertEquals(0, service.getAll().size());
    }

    // Deleting a missing ID gives a "not found" error
    @Test
    void testDeleteContactInvalidId() {
        assertThrows(NotFoundException.class, ()->{
            service.delete("98765");
        });
    }

    // Deleting a null ID is rejected
    @Test
    void testDeleteContactIdNull() {
        assertThrows(ValidationException.class, ()->{
            service.delete(null);
        });
    }

    // ----- Update one field -----

    // The first name can be changed through the service
    @Test
    void testUpdateFirstName() {
        service.updateFirstName("12345", "New");
        assertEquals("New", service.getById("12345").getFirstName());
    }

    // The last name can be changed through the service
    @Test
    void testUpdateLastName() {
        service.updateLastName("12345", "Name");
        assertEquals("Name", service.getById("12345").getLastName());
    }

    // The phone number can be changed through the service
    @Test
    void testUpdatePhone() {
        service.updatePhone("12345", "5555555555");
        assertEquals("5555555555", service.getById("12345").getPhone());
    }

    // The address can be changed through the service
    @Test
    void testUpdateAddress() {
        service.updateAddress("12345", "5678 Green Street");
        assertEquals("5678 Green Street", service.getById("12345").getAddress());
    }

    // A bad first name is rejected and the old one is kept
    @Test
    void testUpdateFirstNameInvalid() {
        assertThrows(ValidationException.class, ()->{
            service.updateFirstName("12345", "abcdefghijk");
        });
        assertEquals("First", service.getById("12345").getFirstName());
    }

    // A bad phone number is rejected and the old one is kept
    @Test
    void testUpdatePhoneInvalid() {
        assertThrows(ValidationException.class, ()->{
            service.updatePhone("12345", "123");
        });
        assertEquals("1234567891", service.getById("12345").getPhone());
    }

    // Updating a missing contact gives a "not found" error
    @Test
    void testUpdateContactNotFound() {
        assertThrows(NotFoundException.class, ()->{
            service.updateFirstName("98765", "New");
        });
    }

    // ----- Update every field at once -----

    // updateContact() changes every field at once
    @Test
    void testUpdateContact() {
        service.updateContact("12345", "New", "Name", "5555555555", "5678 Green Street");
        Contact contact = service.getById("12345");
        assertEquals("New", contact.getFirstName());
        assertEquals("Name", contact.getLastName());
        assertEquals("5555555555", contact.getPhone());
        assertEquals("5678 Green Street", contact.getAddress());
    }

    // If one value is bad, updateContact() changes nothing
    @Test
    void testUpdateContactOneBadValueChangesNothing() {
        assertThrows(ValidationException.class, ()->{
            service.updateContact("12345", "New", "Name", "5555555555", null);
        });
        Contact contact = service.getById("12345");
        assertEquals("First", contact.getFirstName());
        assertEquals("1234 Blue Lane", contact.getAddress());
    }
}