package test;

import main.CS499Application;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Tests the basic /appointments endpoints: create, get, update, and delete.
// The scheduling endpoints are tested in ScheduleApiTest.
// IDs start with "aa", and every appointment is on its own day at 10:00 AM, so none of them
// overlap with each other or with the other API tests.
@SpringBootTest(classes = CS499Application.class)
@AutoConfigureMockMvc
class AppointmentApiTest {

    // Sends fake HTTP requests to the API without starting a real server
    @Autowired
    private MockMvc mockMvc;

    // The same format the API uses for dates in JSON, like "2026-12-01T10:00:00"
    private static final DateTimeFormatter JSON_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // A date that is always in the future, at 10:00 AM
    private String getFutureDate(int daysFromNow) {
        return LocalDateTime.now().plusDays(daysFromNow).withHour(10).withMinute(0).withSecond(0).withNano(0)
                .format(JSON_DATE);
    }

    // Builds the JSON for an appointment with no end time
    private String appointmentJson(String id, String date, String description) {
        return "{\"appointmentId\": \"" + id + "\", \"appointmentDate\": \"" + date + "\", "
                + "\"description\": \"" + description + "\"}";
    }

    // Creates a valid appointment through the API
    private void createAppointment(String id, int daysFromNow) throws Exception {
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(id, getFutureDate(daysFromNow), "Description")))
                .andExpect(status().isCreated());
    }

    // ----- Create -----

    // POST creates the appointment and returns 201 with its location
    @Test
    void testCreateAppointment() throws Exception {
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson("aa1", getFutureDate(1), "Description")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/appointments/aa1"))
                .andExpect(jsonPath("$.appointmentId").value("aa1"))
                .andExpect(jsonPath("$.description").value("Description"));
    }

    // Without an end time, the API gives the appointment 30 minutes
    @Test
    void testCreateAppointmentDefaultLength() throws Exception {
        // No end time is sent, so the appointment lasts 30 minutes
        String start = getFutureDate(2);
        String end = LocalDateTime.parse(start).plusMinutes(30).format(JSON_DATE);
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson("aa2", start, "Description")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.endTime").value(end));
    }

    // A past date returns 400 with a clear message
    @Test
    void testCreateAppointmentInPast() throws Exception {
        String past = LocalDateTime.now().minusDays(1).format(JSON_DATE);
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson("aa3", past, "Description")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Appointment date cannot be in the past."));
    }

    // A duplicate ID returns 409 with a clear message
    @Test
    void testCreateAppointmentDuplicateId() throws Exception {
        createAppointment("aa4", 4);
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson("aa4", getFutureDate(50), "Description")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Appointment with ID aa4 already exists."));
    }

    // Linking to a contact that doesn't exist returns 404
    @Test
    void testCreateAppointmentUnknownContact() throws Exception {
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentId\": \"aa5\", \"appointmentDate\": \"" + getFutureDate(5) + "\", "
                                + "\"description\": \"Description\", \"contactId\": \"missing\"}"))
                .andExpect(status().isNotFound());
    }

    // ----- Get -----

    // GET returns the appointment
    @Test
    void testGetAppointment() throws Exception {
        createAppointment("aa6", 6);
        mockMvc.perform(get("/appointments/aa6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentDate").value(getFutureDate(6)));
    }

    // GET for a missing appointment returns 404
    @Test
    void testGetAppointmentNotFound() throws Exception {
        mockMvc.perform(get("/appointments/missing"))
                .andExpect(status().isNotFound());
    }

    // ----- Update -----

    // PUT moves the appointment and changes its description
    @Test
    void testUpdateAppointment() throws Exception {
        createAppointment("aa7", 7);
        mockMvc.perform(put("/appointments/aa7").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentDate\": \"" + getFutureDate(17) + "\", \"description\": \"Moved\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentDate").value(getFutureDate(17)))
                .andExpect(jsonPath("$.description").value("Moved"));
    }

    // A PUT with a bad value returns 400 and changes nothing
    @Test
    void testUpdateAppointmentInvalidChangesNothing() throws Exception {
        createAppointment("aa8", 8);
        mockMvc.perform(put("/appointments/aa8").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentDate\": \"" + getFutureDate(18) + "\", \"description\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/appointments/aa8"))
                .andExpect(jsonPath("$.appointmentDate").value(getFutureDate(8)))
                .andExpect(jsonPath("$.description").value("Description"));
    }

    // PUT for a missing appointment returns 404
    @Test
    void testUpdateAppointmentNotFound() throws Exception {
        mockMvc.perform(put("/appointments/missing").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentDate\": \"" + getFutureDate(19) + "\", \"description\": \"Moved\"}"))
                .andExpect(status().isNotFound());
    }

    // ----- Delete -----

    // DELETE removes the appointment and returns 204
    @Test
    void testDeleteAppointment() throws Exception {
        createAppointment("aa9", 9);
        mockMvc.perform(delete("/appointments/aa9"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/appointments/aa9"))
                .andExpect(status().isNotFound());
    }

    // DELETE for a missing appointment returns 404
    @Test
    void testDeleteAppointmentNotFound() throws Exception {
        mockMvc.perform(delete("/appointments/missing"))
                .andExpect(status().isNotFound());
    }
}