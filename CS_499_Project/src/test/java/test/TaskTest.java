package test;

import main.Task;
import main.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests the Task class against the client's requirements
class TaskTest {

    // A valid task that the tests can change one field at a time
    private Task createTask() {
        return new Task("12345", "Name", "Task Description");
    }

    // A valid task stores every value it was given
    @Test
    void testTaskClass() {
        Task task = createTask();
        assertEquals("12345", task.getId());
        assertEquals("Name", task.getName());
        assertEquals("Task Description", task.getDescription());
    }

    // ----- Task ID -----

    // An ID of exactly 10 characters is allowed
    @Test
    void testTaskIdBoundaryValid() {
        Task task = new Task("1234567890", "Name", "Task Description");
        assertEquals("1234567890", task.getId());
    }

    // An ID longer than 10 characters is rejected
    @Test
    void testTaskIdLong() {
        assertThrows(ValidationException.class, ()->{
            new Task("12345678901", "Name", "Task Description");
        });
    }

    // A missing ID is rejected
    @Test
    void testTaskIdNull() {
        assertThrows(ValidationException.class, ()->{
            new Task(null, "Name", "Task Description");
        });
    }

    // An ID of only spaces is rejected
    @Test
    void testTaskIdBlank() {
        assertThrows(ValidationException.class, ()->{
            new Task(" ", "Name", "Task Description");
        });
    }

    // A missing ID gives a clear error message
    @Test
    void testTaskIdErrorMessage() {
        ValidationException exception = assertThrows(ValidationException.class, ()->{
            new Task(null, "Name", "Task Description");
        });
        assertEquals("Task ID is required.", exception.getMessage());
    }

    // ----- Name -----

    // A name of exactly 20 characters is allowed
    @Test
    void testNameBoundaryValid() {
        Task task = new Task("12345", "12345678901234567890", "Task Description");
        assertEquals("12345678901234567890", task.getName());
    }

    // A name longer than 20 characters is rejected
    @Test
    void testNameLong() {
        assertThrows(ValidationException.class, ()->{
            new Task("12345", "123456789012345678901", "Task Description");
        });
    }

    // A missing name is rejected
    @Test
    void testNameNull() {
        assertThrows(ValidationException.class, ()->{
            new Task("12345", null, "Task Description");
        });
    }

    // ----- Description -----

    // A description of exactly 50 characters is allowed
    @Test
    void testDescriptionBoundaryValid() {
        String fifty = "12345678901234567890123456789012345678901234567890";
        Task task = new Task("12345", "Name", fifty);
        assertEquals(fifty, task.getDescription());
    }

    // A description longer than 50 characters is rejected
    @Test
    void testDescriptionLong() {
        assertThrows(ValidationException.class, ()->{
            new Task("12345", "Name", "123456789012345678901234567890123456789012345678901");
        });
    }

    // A missing description is rejected
    @Test
    void testDescriptionNull() {
        assertThrows(ValidationException.class, ()->{
            new Task("12345", "Name", null);
        });
    }

    // ----- Setters and update -----

    // Each setter changes its field when the new value is valid
    @Test
    void testSetters() {
        Task task = createTask();
        task.setName("New Name");
        task.setDescription("New Description");
        assertEquals("New Name", task.getName());
        assertEquals("New Description", task.getDescription());
    }

    // A bad name leaves the old name in place
    @Test
    void testSetNameInvalidKeepsOldValue() {
        Task task = createTask();
        assertThrows(ValidationException.class, ()->{
            task.setName(null);
        });
        assertEquals("Name", task.getName());
    }

    // update() changes the name and description at once
    @Test
    void testUpdate() {
        Task task = createTask();
        task.update("New Name", "New Description");
        assertEquals("New Name", task.getName());
        assertEquals("New Description", task.getDescription());
    }

    // If one value in update() is bad, neither field changes
    @Test
    void testUpdateOneBadValueChangesNothing() {
        Task task = createTask();
        assertThrows(ValidationException.class, ()->{
            task.update("New Name", null);
        });
        assertEquals("Name", task.getName());
        assertEquals("Task Description", task.getDescription());
    }
}
