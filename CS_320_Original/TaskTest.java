package test;

import main.Task;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;

import org.junit.jupiter.api.Test;

class TaskTest {
	
	@Test
	void testTaskBoundary() {
		Task task = new Task("1234567891", "abcdefghijklmnopqrst","abcdefghijklmnopqrstuvwxyabcdefghijklmnopqrstuvwxy");
		assertTrue(task.getTaskId().equals("1234567891"));
		assertTrue(task.getName().equals("abcdefghijklmnopqrst"));
		assertTrue(task.getDescription().equals("abcdefghijklmnopqrstuvwxyabcdefghijklmnopqrstuvwxy"));
		
	}
	
	@Test
	void testTaskIDNotUpdatable() {
		Task task = new Task("12345","Name","Task Description");
		assertEquals("12345",task.getTaskId());
	}
	
	@Test
	void testTaskLongID() {
			Assertions.assertThrows(IllegalArgumentException.class,()->{
			new Task("12345678910", "Name","Task Description");
		});
	}
	
	@Test
	void testTaskNullID() {
		Assertions.assertThrows(IllegalArgumentException.class,()->{
			new Task(null, "Name","Task Description");
		});
	}

	@Test
	void testTaskNameLong() {
		Assertions.assertThrows(IllegalArgumentException.class,()->{
			new Task("12345", "Name is too long, It is over twenty characters","Task Description");
		});
	}
	
	@Test
	void testTaskNameNull() {
		Assertions.assertThrows(IllegalArgumentException.class,()->{
			new Task("12345", null,"Task Description");
		});
	}
	
	@Test 
	void testSetNameTooLong() {
		Task task = new Task("12345", "Name","Task Description");
		assertThrows(IllegalArgumentException.class,()->{
			task.setName("Name is too long, It is over twenty characters");
	});
	}		
	
	@Test
	void testSetNameNull() {
		Task task = new Task("12345", "Name","Task Description");
		assertThrows(IllegalArgumentException.class,()->{
			task.setName(null);
	});
	}
	
	@Test
	void testTaskDescriptionLong() {
		Assertions.assertThrows(IllegalArgumentException.class,()->{
			new Task("12345", "Name","Task Description is over the alotted amount of fifty characters");
		});
	}
	
	@Test
	void testTaskDescriptionNull() {
		Assertions.assertThrows(IllegalArgumentException.class,()->{
			new Task("12345", "Name",null);
		});
	}
	
	@Test 
	void testSetDescriptionLong() {
	Task task = new Task ("12345", "Name", "Task Description");
	assertThrows(IllegalArgumentException.class,()->{
		task.setDescription("Task Description is over the alotted amount of fifty characters");
	});
	}
	
	@Test
	void testSetDescriptionNull() {
		Task task = new Task("12345", "Name", "Task Description");
		assertThrows(IllegalArgumentException.class,()->{
			task.setDescription(null);
		});
	}

}

