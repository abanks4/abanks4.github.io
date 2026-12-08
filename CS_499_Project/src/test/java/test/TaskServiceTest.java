package test;

import main.DuplicateIdException;
import main.NotFoundException;
import main.Task;
import main.TaskService;
import main.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the TaskService class. The no-argument constructor keeps tasks in a HashMap,
// so these tests do not need MySQL.
class TaskServiceTest {

    // A new service is made before every test
    private TaskService service;

    // Runs before every test, so each test starts with a new service holding one task
    @BeforeEach
    void setUp() {
        service = new TaskService();
        service.add(new Task("12345", "Name", "Task Description"));
    }

    // ----- Add -----

    // An added task can be found by its ID
    @Test
    void testAddTask() {
        Task task = service.getById("12345");
        assertEquals("Name", task.getName());
        assertEquals("Task Description", task.getDescription());
    }

    // A second task with the same ID is rejected
    @Test
    void testAddTaskDuplicateId() {
        assertThrows(DuplicateIdException.class, ()->{
            service.add(new Task("12345", "New Name", "New Task Description"));
        });
    }

    // A null task is rejected
    @Test
    void testAddTaskNull() {
        assertThrows(ValidationException.class, ()->{
            service.add(null);
        });
    }

    // getAll() returns every task
    @Test
    void testGetAll() {
        service.add(new Task("67890", "Other", "Other Description"));
        assertEquals(2, service.getAll().size());
    }

    // ----- Find and delete -----

    // Looking up a missing ID gives a clear "not found" error
    @Test
    void testGetByIdNotFound() {
        NotFoundException exception = assertThrows(NotFoundException.class, ()->{
            service.getById("98765");
        });
        assertEquals("Task with ID 98765 was not found.", exception.getMessage());
    }

    // A deleted task can no longer be found
    @Test
    void testDeleteTask() {
        service.delete("12345");
        assertThrows(NotFoundException.class, ()->{
            service.getById("12345");
        });
    }

    // Deleting a missing ID gives a "not found" error
    @Test
    void testDeleteTaskInvalid() {
        assertThrows(NotFoundException.class, ()->{
            service.delete("98765");
        });
    }

    // Deleting a null ID is rejected
    @Test
    void testDeleteTaskNull() {
        assertThrows(ValidationException.class, ()->{
            service.delete(null);
        });
    }

    // ----- Update -----

    // The name can be changed through the service
    @Test
    void testUpdateName() {
        service.updateName("12345", "New Name");
        assertEquals("New Name", service.getById("12345").getName());
    }

    // A new name of exactly 20 characters is allowed
    @Test
    void testUpdateNameBoundaryValid() {
        service.updateName("12345", "12345678901234567890");
        assertEquals("12345678901234567890", service.getById("12345").getName());
    }

    // A name that is too long is rejected and the old one is kept
    @Test
    void testUpdateNameInvalid() {
        assertThrows(ValidationException.class, ()->{
            service.updateName("12345", "123456789012345678901");
        });
        assertEquals("Name", service.getById("12345").getName());
    }

    // The description can be changed through the service
    @Test
    void testUpdateDescription() {
        service.updateDescription("12345", "New Description");
        assertEquals("New Description", service.getById("12345").getDescription());
    }

    // A missing description is rejected and the old one is kept
    @Test
    void testUpdateDescriptionNull() {
        assertThrows(ValidationException.class, ()->{
            service.updateDescription("12345", null);
        });
        assertEquals("Task Description", service.getById("12345").getDescription());
    }

    // updateTask() changes the name and description at once
    @Test
    void testUpdateTask() {
        service.updateTask("12345", "New Name", "New Description");
        Task task = service.getById("12345");
        assertEquals("New Name", task.getName());
        assertEquals("New Description", task.getDescription());
    }

    // If one value is bad, updateTask() changes nothing
    @Test
    void testUpdateTaskOneBadValueChangesNothing() {
        assertThrows(ValidationException.class, ()->{
            service.updateTask("12345", "New Name", null);
        });
        assertEquals("Name", service.getById("12345").getName());
    }

    // Updating a missing task gives a "not found" error
    @Test
    void testUpdateTaskNotFound() {
        assertThrows(NotFoundException.class, ()->{
            service.updateName("98765", "New Name");
        });
    }
}
