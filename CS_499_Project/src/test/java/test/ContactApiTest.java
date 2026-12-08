package test;

import main.CS499Application;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Tests the /contacts endpoints by sending real HTTP requests to the API.
// The API tests use the cs499_test database, which is emptied at the start of each test run.
// IDs start with "ca" and appointments are in 2041, so they never clash with the other API tests.
@SpringBootTest(classes = CS499Application.class)
@AutoConfigureMockMvc
class ContactApiTest {

    // Sends fake HTTP requests to the API without starting a real server
    @Autowired
    private MockMvc mockMvc;

    // Builds the JSON for a contact with the given ID and phone number
    private String contactJson(String id, String phone) {
        return "{\"contactId\": \"" + id + "\", \"firstName\": \"First\", \"lastName\": \"Last\", "
                + "\"phone\": \"" + phone + "\", \"address\": \"1234 Blue Lane\"}";
    }

    // Creates a valid contact through the API
    private void createContact(String id) throws Exception {
        mockMvc.perform(post("/contacts").contentType(MediaType.APPLICATION_JSON)
                        .content(contactJson(id, "1234567891")))
                .andExpect(status().isCreated());
    }

    // Creates an appointment linked to a contact through the API
    private void createAppointment(String id, String start, String contactId) throws Exception {
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentId\": \"" + id + "\", \"appointmentDate\": \"" + start + "\", "
                                + "\"description\": \"Checkup\", \"contactId\": \"" + contactId + "\"}"))
                .andExpect(status().isCreated());
    }

    // ----- Create -----

    // POST creates the contact and returns 201 with its location
    @Test
    void testCreateContact() throws Exception {
        mockMvc.perform(post("/contacts").contentType(MediaType.APPLICATION_JSON)
                        .content(contactJson("ca1", "1234567891")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/contacts/ca1"))
                .andExpect(jsonPath("$.contactId").value("ca1"))
                .andExpect(jsonPath("$.firstName").value("First"));
    }

    // A bad phone number returns 400 with a clear message
    @Test
    void testCreateContactInvalidPhone() throws Exception {
        mockMvc.perform(post("/contacts").contentType(MediaType.APPLICATION_JSON)
                        .content(contactJson("ca2", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Phone must be exactly 10 digits."));
    }

    // A duplicate ID returns 409 with a clear message
    @Test
    void testCreateContactDuplicateId() throws Exception {
        createContact("ca3");
        mockMvc.perform(post("/contacts").contentType(MediaType.APPLICATION_JSON)
                        .content(contactJson("ca3", "1234567891")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Contact with ID ca3 already exists."));
    }

    // Broken JSON returns 400 instead of crashing
    @Test
    void testCreateContactBadJson() throws Exception {
        mockMvc.perform(post("/contacts").contentType(MediaType.APPLICATION_JSON)
                        .content("{ this is not json"))
                .andExpect(status().isBadRequest());
    }

    // ----- Get -----

    // GET returns the contact
    @Test
    void testGetContact() throws Exception {
        createContact("ca4");
        mockMvc.perform(get("/contacts/ca4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("1234567891"));
    }

    // GET for a missing contact returns 404 with a clear message
    @Test
    void testGetContactNotFound() throws Exception {
        mockMvc.perform(get("/contacts/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Contact with ID missing was not found."));
    }

    // GET /contacts includes a contact that was just added
    @Test
    void testGetAllContacts() throws Exception {
        createContact("ca5");
        mockMvc.perform(get("/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.contactId == 'ca5')]").exists());
    }

    // ----- Update -----

    // PUT changes the contact and returns the new values
    @Test
    void testUpdateContact() throws Exception {
        createContact("ca6");
        mockMvc.perform(put("/contacts/ca6").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\": \"New\", \"lastName\": \"Name\", \"phone\": \"5555555555\", "
                                + "\"address\": \"5678 Green Street\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("New"))
                .andExpect(jsonPath("$.address").value("5678 Green Street"));
    }

    // A PUT with a bad value returns 400 and changes nothing
    @Test
    void testUpdateContactInvalidChangesNothing() throws Exception {
        createContact("ca7");
        mockMvc.perform(put("/contacts/ca7").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\": \"New\", \"lastName\": \"Name\", \"phone\": \"123\", "
                                + "\"address\": \"5678 Green Street\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/contacts/ca7"))
                .andExpect(jsonPath("$.firstName").value("First"));
    }

    // PUT for a missing contact returns 404
    @Test
    void testUpdateContactNotFound() throws Exception {
        mockMvc.perform(put("/contacts/missing").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\": \"New\", \"lastName\": \"Name\", \"phone\": \"5555555555\", "
                                + "\"address\": \"5678 Green Street\"}"))
                .andExpect(status().isNotFound());
    }

    // ----- Delete -----

    // DELETE removes the contact and returns 204
    @Test
    void testDeleteContact() throws Exception {
        createContact("ca8");
        mockMvc.perform(delete("/contacts/ca8"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/contacts/ca8"))
                .andExpect(status().isNotFound());
    }

    // DELETE for a missing contact returns 404
    @Test
    void testDeleteContactNotFound() throws Exception {
        mockMvc.perform(delete("/contacts/missing"))
                .andExpect(status().isNotFound());
    }

    // ----- Linked appointments (Enhancement Three) -----

    // The stored procedure returns the contact's appointments in order by start time
    @Test
    void testGetContactAppointmentsInOrder() throws Exception {
        createContact("ca9");
        createAppointment("ca9-2", "2041-03-01T13:00:00", "ca9");
        createAppointment("ca9-1", "2041-03-01T09:00:00", "ca9");

        // The stored procedure returns them in order by start time
        mockMvc.perform(get("/contacts/ca9/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].appointmentId").value("ca9-1"))
                .andExpect(jsonPath("$[1].appointmentId").value("ca9-2"));
    }

    // A contact with no appointments gets an empty list
    @Test
    void testGetContactAppointmentsNone() throws Exception {
        createContact("ca10");
        mockMvc.perform(get("/contacts/ca10/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // Asking for a missing contact's appointments returns 404
    @Test
    void testGetAppointmentsForMissingContact() throws Exception {
        mockMvc.perform(get("/contacts/missing/appointments"))
                .andExpect(status().isNotFound());
    }

    // The foreign key stops a contact with appointments from being deleted
    @Test
    void testDeleteContactWithAppointments() throws Exception {
        createContact("ca11");
        createAppointment("ca11-1", "2041-03-02T09:00:00", "ca11");

        // The foreign key stops the delete, and the API returns 409
        mockMvc.perform(delete("/contacts/ca11"))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/contacts/ca11"))
                .andExpect(status().isOk());
    }
}