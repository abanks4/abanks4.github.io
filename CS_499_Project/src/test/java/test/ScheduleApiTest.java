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

// Tests the scheduling endpoints added in Enhancement Two: double-booking, searching by date,
// the next appointment, and free time slots.
// IDs start with "sa", and each test uses its own day in June 2040, so the tests never affect
// each other or the other API tests.
@SpringBootTest(classes = CS499Application.class)
@AutoConfigureMockMvc
class ScheduleApiTest {

    // Sends fake HTTP requests to the API without starting a real server
    @Autowired
    private MockMvc mockMvc;

    // Builds the JSON for an appointment with a start and end time
    private String appointmentJson(String id, String start, String end) {
        return "{\"appointmentId\": \"" + id + "\", \"appointmentDate\": \"" + start + "\", "
                + "\"endTime\": \"" + end + "\", \"description\": \"Visit\"}";
    }

    // Books an appointment through the API and checks it was created
    private void book(String id, String start, String end) throws Exception {
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson(id, start, end)))
                .andExpect(status().isCreated());
    }

    // ----- Double-booking -----

    // An overlapping appointment returns 409 with a clear message
    @Test
    void testOverlapReturnsConflict() throws Exception {
        book("sa1", "2040-06-01T09:00:00", "2040-06-01T10:00:00");
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson("sa2", "2040-06-01T09:30:00", "2040-06-01T10:30:00")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "Appointment time overlaps an existing appointment from 2040-06-01T09:00 to 2040-06-01T10:00."));
    }

    // Back-to-back appointments are both accepted
    @Test
    void testBackToBackAllowed() throws Exception {
        book("sa3", "2040-06-02T09:00:00", "2040-06-02T10:00:00");
        book("sa4", "2040-06-02T10:00:00", "2040-06-02T11:00:00");
    }

    // An end time before the start time returns 400
    @Test
    void testEndBeforeStart() throws Exception {
        mockMvc.perform(post("/appointments").contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson("sa5", "2040-06-03T10:00:00", "2040-06-03T09:00:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("End time must be after the start time."));
    }

    // Moving into another appointment's time returns 409 and nothing moves
    @Test
    void testRescheduleIntoConflict() throws Exception {
        book("sa6", "2040-06-04T09:00:00", "2040-06-04T10:00:00");
        book("sa7", "2040-06-04T11:00:00", "2040-06-04T12:00:00");
        mockMvc.perform(put("/appointments/sa6").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentDate\": \"2040-06-04T11:30:00\", \"description\": \"Visit\"}"))
                .andExpect(status().isConflict());

        // sa6 did not move
        mockMvc.perform(get("/appointments/sa6"))
                .andExpect(jsonPath("$.appointmentDate").value("2040-06-04T09:00:00"));
    }

    // A PUT with a new end time changes the length
    @Test
    void testRescheduleWithEndTime() throws Exception {
        book("sa8", "2040-06-05T09:00:00", "2040-06-05T10:00:00");
        mockMvc.perform(put("/appointments/sa8").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appointmentDate\": \"2040-06-05T13:00:00\", \"endTime\": \"2040-06-05T15:00:00\", "
                                + "\"description\": \"Longer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endTime").value("2040-06-05T15:00:00"));
    }

    // ----- Searching by date -----

    // A date range returns only that day's appointments, in order
    @Test
    void testAppointmentsInRange() throws Exception {
        book("sa9", "2040-06-06T14:00:00", "2040-06-06T15:00:00");
        book("sa10", "2040-06-06T09:00:00", "2040-06-06T10:00:00");
        mockMvc.perform(get("/appointments")
                        .param("from", "2040-06-06T00:00:00")
                        .param("to", "2040-06-07T00:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                // In order by start time
                .andExpect(jsonPath("$[0].appointmentId").value("sa10"))
                .andExpect(jsonPath("$[1].appointmentId").value("sa9"));
    }

    // A range without an end returns 400
    @Test
    void testRangeMissingTo() throws Exception {
        mockMvc.perform(get("/appointments").param("from", "2040-06-06T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("The 'to' value is required."));
    }

    // A badly written date returns 400
    @Test
    void testRangeBadDate() throws Exception {
        mockMvc.perform(get("/appointments")
                        .param("from", "June 6")
                        .param("to", "2040-06-07T00:00:00"))
                .andExpect(status().isBadRequest());
    }

    // A range that ends before it starts returns 400
    @Test
    void testRangeBackwards() throws Exception {
        mockMvc.perform(get("/appointments")
                        .param("from", "2040-06-07T00:00:00")
                        .param("to", "2040-06-06T00:00:00"))
                .andExpect(status().isBadRequest());
    }

    // ----- Next appointment -----

    // GET /appointments/next returns an upcoming appointment
    @Test
    void testNextAppointment() throws Exception {
        // Other test classes may have booked sooner appointments, so this only checks
        // that an upcoming appointment is returned
        book("sa11", "2040-06-08T09:00:00", "2040-06-08T10:00:00");
        mockMvc.perform(get("/appointments/next"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentId").exists());
    }

    // ----- Free time slots -----

    // An empty day returns one open slot from 9:00 to 17:00
    @Test
    void testFreeSlotsEmptyDay() throws Exception {
        mockMvc.perform(get("/appointments/free-slots").param("date", "2040-06-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].start").value("2040-06-20T09:00:00"))
                .andExpect(jsonPath("$[0].end").value("2040-06-20T17:00:00"));
    }

    // The open times before and after an appointment are returned
    @Test
    void testFreeSlotsAroundAppointment() throws Exception {
        book("sa12", "2040-06-21T10:00:00", "2040-06-21T11:00:00");
        mockMvc.perform(get("/appointments/free-slots").param("date", "2040-06-21"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].end").value("2040-06-21T10:00:00"))
                .andExpect(jsonPath("$[1].start").value("2040-06-21T11:00:00"));
    }

    // Custom hours and a minimum length are used when given
    @Test
    void testFreeSlotsCustomHoursAndMinimum() throws Exception {
        // 8:00 to 8:30 is open but shorter than 60 minutes, so only 9:00 to 12:00 is returned
        book("sa13", "2040-06-22T08:30:00", "2040-06-22T09:00:00");
        mockMvc.perform(get("/appointments/free-slots")
                        .param("date", "2040-06-22")
                        .param("start", "08:00")
                        .param("end", "12:00")
                        .param("minMinutes", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].start").value("2040-06-22T09:00:00"));
    }

    // A badly written date returns 400 with a clear message
    @Test
    void testFreeSlotsBadDate() throws Exception {
        mockMvc.perform(get("/appointments/free-slots").param("date", "tomorrow"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("The 'date' value must look like 2026-12-01."));
    }

    // Leaving out the date returns 400
    @Test
    void testFreeSlotsMissingDate() throws Exception {
        mockMvc.perform(get("/appointments/free-slots"))
                .andExpect(status().isBadRequest());
    }
}