package test;
import main.Task;

import main.TaskService;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;

import org.junit.jupiter.api.Test;
public class TaskServiceTest {
	
	@Test
	void testAddTask(){
		TaskService service = new TaskService();
		Task task = new Task("12345",  "Name", "Task Description");
		
		service.addTask(task);
		
		assertTrue(task.getTaskId().equals("12345"));
		assertTrue(task.getName().equals("Name"));
		assertTrue(task.getDescription().equals("Task Description"));
		
	}
	
	@Test 
	void testAddTaskBoundaryValidId() {
		TaskService service = new TaskService();
		Task task = new Task("1234567891",  "Name", "Task Description");
		service.addTask(task);
		
		assertEquals("1234567891", task.getTaskId());
	}
	
	@Test
	void testAddTaskDuplicateID() {
		TaskService service = new TaskService();
		Task task1 = new Task("12345", "Name", "Task Description");
		Task task2 = new Task("12345", "New Name", "New Task Description");
		
		service.addTask(task1);
		
		assertThrows(IllegalArgumentException.class,()->{
			service.addTask(task2);
		});
	}
	
	@Test
	void testAddTaskNull() {
		TaskService service = new TaskService();
		assertThrows(IllegalArgumentException.class, ()->{
			service.addTask(null);
		});		
	}
	
	@Test
	void testDeleteTask() {
		TaskService service = new TaskService();
		Task task = new Task("12345",  "Name", "Task Description");
		
		service.addTask(task);;
		service.deleteTask("12345");
		
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskName("12345", "New Name");			
		});
	}

	@Test
	void testDeleteTaskInvalid() {
		TaskService service = new TaskService();
		assertThrows(IllegalArgumentException.class,()->{
			service.deleteTask("567463");
		});
	}
		
	@Test
	void testUpdateTaskNameBoundaryValid() {
		TaskService service = new TaskService();
		Task task = new Task("12345",  "Name", "Task Description");
		
		service.addTask(task);
		service.updateTaskName("12345",  "abcdefghijklmnopqrst");
		
		assertEquals("abcdefghijklmnopqrst", task.getName());
	}
	
	@Test 
	void testUpdateNameInvalidID(){
		TaskService service = new TaskService();
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskName("56445", "New Name");
		});
	}
	
	@Test
	void testUpdateNameLong() {
		TaskService service = new TaskService();
		Task task = new Task("12345", "Name", "Task Description");
		service.addTask(task);
		
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskName("12345","Name is more than the allowed twenty characters");
		});
	}
	
	@Test
	void testUpdateNameNull() {
		TaskService service = new TaskService();
		Task task = new Task("12345", "Name", "Task Description");
		service.addTask(task);
		
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskName("12345",null);
		});
	}
	
	@Test 
	void testUpdateNameIdNull() {
		TaskService service = new TaskService();
		Task task = new Task("12345", "Name", "Task Description");
		service.addTask(task);
		
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskName(null,"First");
		});
	}
	@Test
	void testUpdateTaskDescriptionBoundaryValid(){
		TaskService service = new TaskService();
		Task task = new Task("12345",  "Name", "Task Description");
		
		service.addTask(task);
		service.updateTaskDescription("12345", "abcdefghijklmnopqrstuvwxyabcdefghijklmnopqrstuvwxy");
		
		assertEquals("abcdefghijklmnopqrstuvwxyabcdefghijklmnopqrstuvwxy", task.getDescription());
	}
	
	@Test
	void testUpdateDescriptionInvalidID() {
		TaskService service = new TaskService();
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskDescription("54673", "New Description");
		});
	}
	
	@Test
	void testUpdateDescriptionLong() {
		TaskService service = new TaskService(); 
		Task task = new Task("12345", "Name", "Task Description");
		service.addTask(task);
		
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskDescription("12345", "This description exceeds the fifty character limit by so many characters");
		});
	}
	@Test
	void testUpdateDescriptionNull() {
		TaskService service = new TaskService();
		Task task = new Task("12345", "Name","Task Description");
		service.addTask(task);
		
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskDescription("12345", null);
		});
	}
	
	@Test
	void testUpdateDescriptionIdNull() {
		TaskService service = new TaskService();
		Task task = new Task("12345", "Name","Task Description");
		service.addTask(task);
		
		assertThrows(IllegalArgumentException.class,()->{
			service.updateTaskDescription(null, "New Description");
		});
	}

}
