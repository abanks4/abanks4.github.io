package test;

import main.Contact;
import main.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the Contact class against the client's requirements.
// Every rule is checked at its limit (the longest value allowed) and one past it.
class ContactTest {

    // A valid contact that the tests can change one field at a time
    private Contact createContact() {
        return new Contact("12345", "First", "Last", "1234567891", "1234 Blue Lane");
    }

    // A valid contact stores every value it was given
    @Test
    void testContactClass() {
        Contact contact = createContact();
        assertEquals("12345", contact.getId());
        assertEquals("First", contact.getFirstName());
        assertEquals("Last", contact.getLastName());
        assertEquals("1234567891", contact.getPhone());
        assertEquals("1234 Blue Lane", contact.getAddress());
    }

    // ----- Contact ID -----

    // An ID of exactly 10 characters is allowed
    @Test
    void testContactIdBoundaryValid() {
        Contact contact = new Contact("1234567890", "First", "Last", "1234567891", "1234 Blue Lane");
        assertEquals("1234567890", contact.getId());
    }

    // An ID longer than 10 characters is rejected
    @Test
    void testContactIdLong() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345678901", "First", "Last", "1234567891", "1234 Blue Lane");
        });
    }

    // A missing ID is rejected
    @Test
    void testContactIdNull() {
        assertThrows(ValidationException.class, ()->{
            new Contact(null, "First", "Last", "1234567891", "1234 Blue Lane");
        });
    }

    // An ID of only spaces is rejected
    @Test
    void testContactIdBlank() {
        assertThrows(ValidationException.class, ()->{
            new Contact("   ", "First", "Last", "1234567891", "1234 Blue Lane");
        });
    }

    // ----- First name -----

    // A first name of exactly 10 characters is allowed
    @Test
    void testFirstNameBoundaryValid() {
        Contact contact = new Contact("12345", "abcdefghij", "Last", "1234567891", "1234 Blue Lane");
        assertEquals("abcdefghij", contact.getFirstName());
    }

    // A first name longer than 10 characters is rejected
    @Test
    void testFirstNameLong() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "abcdefghijk", "Last", "1234567891", "1234 Blue Lane");
        });
    }

    // A missing first name is rejected
    @Test
    void testFirstNameNull() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", null, "Last", "1234567891", "1234 Blue Lane");
        });
    }

    // An empty first name is rejected
    @Test
    void testFirstNameBlank() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "", "Last", "1234567891", "1234 Blue Lane");
        });
    }

    // ----- Last name -----

    // A last name of exactly 10 characters is allowed
    @Test
    void testLastNameBoundaryValid() {
        Contact contact = new Contact("12345", "First", "abcdefghij", "1234567891", "1234 Blue Lane");
        assertEquals("abcdefghij", contact.getLastName());
    }

    // A last name longer than 10 characters is rejected
    @Test
    void testLastNameLong() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "abcdefghijk", "1234567891", "1234 Blue Lane");
        });
    }

    // A missing last name is rejected
    @Test
    void testLastNameNull() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", null, "1234567891", "1234 Blue Lane");
        });
    }

    // ----- Phone -----

    // A phone number with more than 10 digits is rejected
    @Test
    void testPhoneGreaterTen() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "Last", "12345678912", "1234 Blue Lane");
        });
    }

    // A phone number with fewer than 10 digits is rejected
    @Test
    void testPhoneLessTen() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "Last", "123456789", "1234 Blue Lane");
        });
    }

    // A phone number with letters in it is rejected
    @Test
    void testPhoneLetters() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "Last", "12345abcde", "1234 Blue Lane");
        });
    }

    // A missing phone number is rejected
    @Test
    void testPhoneNull() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "Last", null, "1234 Blue Lane");
        });
    }

    // A bad phone number gives a clear error message
    @Test
    void testPhoneErrorMessage() {
        ValidationException exception = assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "Last", "123", "1234 Blue Lane");
        });
        assertEquals("Phone must be exactly 10 digits.", exception.getMessage());
    }

    // ----- Address -----

    // An address of exactly 30 characters is allowed
    @Test
    void testAddressBoundaryValid() {
        String thirty = "123456789012345678901234567890";
        Contact contact = new Contact("12345", "First", "Last", "1234567891", thirty);
        assertEquals(thirty, contact.getAddress());
    }

    // An address longer than 30 characters is rejected
    @Test
    void testAddressLong() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "Last", "1234567891", "1234567890123456789012345678901");
        });
    }

    // A missing address is rejected
    @Test
    void testAddressNull() {
        assertThrows(ValidationException.class, ()->{
            new Contact("12345", "First", "Last", "1234567891", null);
        });
    }

    // ----- Setters -----

    // Each setter changes its field when the new value is valid
    @Test
    void testSetters() {
        Contact contact = createContact();
        contact.setFirstName("New");
        contact.setLastName("Name");
        contact.setPhone("5555555555");
        contact.setAddress("5678 Green Street");

        assertEquals("New", contact.getFirstName());
        assertEquals("Name", contact.getLastName());
        assertEquals("5555555555", contact.getPhone());
        assertEquals("5678 Green Street", contact.getAddress());
    }

    // A bad first name leaves the old first name in place
    @Test
    void testSetFirstNameInvalidKeepsOldValue() {
        Contact contact = createContact();
        assertThrows(ValidationException.class, ()->{
            contact.setFirstName(null);
        });
        assertEquals("First", contact.getFirstName());
    }

    // A bad phone number leaves the old phone number in place
    @Test
    void testSetPhoneInvalidKeepsOldValue() {
        Contact contact = createContact();
        assertThrows(ValidationException.class, ()->{
            contact.setPhone("123");
        });
        assertEquals("1234567891", contact.getPhone());
    }

    // ----- Update all fields at once -----

    // update() changes every field at once
    @Test
    void testUpdate() {
        Contact contact = createContact();
        contact.update("New", "Name", "5555555555", "5678 Green Street");
        assertEquals("New", contact.getFirstName());
        assertEquals("Name", contact.getLastName());
        assertEquals("5555555555", contact.getPhone());
        assertEquals("5678 Green Street", contact.getAddress());
    }

    // If one value in update() is bad, none of the fields change
    @Test
    void testUpdateOneBadValueChangesNothing() {
        Contact contact = createContact();
        // The phone is invalid, so none of the other new values should be saved
        assertThrows(ValidationException.class, ()->{
            contact.update("New", "Name", "123", "5678 Green Street");
        });
        assertEquals("First", contact.getFirstName());
        assertEquals("Last", contact.getLastName());
        assertEquals("1234567891", contact.getPhone());
        assertEquals("1234 Blue Lane", contact.getAddress());
    }
}