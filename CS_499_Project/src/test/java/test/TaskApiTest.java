package test;

import main.CS499Application;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Tests the /tasks endpoints by sending real HTTP requests to the API.
// IDs start with "ta" so they never clash with the other API tests.
@SpringBootTest(classes = CS499Application.class)
@AutoConfigureMockMvc
class TaskApiTest {

    // Sends fake HTTP requests to the API without starting a real server
    @Autowired
    private MockMvc mockMvc;

    // Builds the JSON for a task with the given ID and name
    private String taskJson(String id, String name) {
        return "{\"taskId\": \"" + id + "\", \"name\": \"" + name + "\", \"description\": \"Task Description\"}";
    }

    // Creates a valid task through the API
    private void createTask(String id) throws Exception {
        mockMvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson(id, "Name")))
                .andExpect(status().isCreated());
    }

    // POST creates the task and returns 201 with its location
    @Test
    void testCreateTask() throws Exception {
        mockMvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("ta1", "Name")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/tasks/ta1"))
                .andExpect(jsonPath("$.taskId").value("ta1"))
                .andExpect(jsonPath("$.name").value("Name"));
    }

    // A name that is too long returns 400 with a clear message
    @Test
    void testCreateTaskNameTooLong() throws Exception {
        mockMvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("ta2", "123456789012345678901")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Task name cannot be longer than 20 characters."));
    }

    // A duplicate ID returns 409
    @Test
    void testCreateTaskDuplicateId() throws Exception {
        createTask("ta3");
        mockMvc.perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("ta3", "Name")))
                .andExpect(status().isConflict());
    }

    // GET returns the task
    @Test
    void testGetTask() throws Exception {
        createTask("ta4");
        mockMvc.perform(get("/tasks/ta4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Task Description"));
    }

    // GET for a missing task returns 404 with a clear message
    @Test
    void testGetTaskNotFound() throws Exception {
        mockMvc.perform(get("/tasks/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Task with ID missing was not found."));
    }

    // GET /tasks includes a task that was just added
    @Test
    void testGetAllTasks() throws Exception {
        createTask("ta5");
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.taskId == 'ta5')]").exists());
    }

    // PUT changes the task and returns the new values
    @Test
    void testUpdateTask() throws Exception {
        createTask("ta6");
        mockMvc.perform(put("/tasks/ta6").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"New Name\", \"description\": \"New Description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.description").value("New Description"));
    }

    // A PUT with a bad value returns 400 and changes nothing
    @Test
    void testUpdateTaskInvalidChangesNothing() throws Exception {
        createTask("ta7");
        mockMvc.perform(put("/tasks/ta7").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"New Name\", \"description\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/tasks/ta7"))
                .andExpect(jsonPath("$.name").value("Name"));
    }

    // DELETE removes the task and returns 204
    @Test
    void testDeleteTask() throws Exception {
        createTask("ta8");
        mockMvc.perform(delete("/tasks/ta8"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/tasks/ta8"))
                .andExpect(status().isNotFound());
    }

    // DELETE for a missing task returns 404
    @Test
    void testDeleteTaskNotFound() throws Exception {
        mockMvc.perform(delete("/tasks/missing"))
                .andExpect(status().isNotFound());
    }
}