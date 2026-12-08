package main;
import java.util.HashMap;

import java.util.Map;

public class TaskService {

	//Stores tasks mapped by Id
    private final Map<String, Task> tasks = new HashMap<>();

    //Adds a task to the service with validation
    public void addTask(Task task) {
    	if (task == null) {
    		throw new IllegalArgumentException("Task cannot be null");
    	}
    	if (tasks.containsKey(task.getTaskId())) {
    		throw new IllegalArgumentException("Task ID already exists");
    	}
    	tasks.put(task.getTaskId(), task);
    	
    }

    //Deletes a task from the service using task ID with validation
    public void deleteTask(String taskId) {
     if(!tasks.containsKey(taskId)) {
    	 throw new IllegalArgumentException("Invalid Task ID");
     }
     tasks.remove(taskId);
    }

    //Updates name of a task using task ID with validation
    public void updateTaskName(String taskId, String name) {
        Task task = tasks.get(taskId);
        if(task==null) {
        throw new IllegalArgumentException("Task not found");
    }
        task.setName(name);
    }
    //Updates task description using task ID with validation
    public void updateTaskDescription(String taskId, String description){
        Task task = tasks.get(taskId);
        if (task==null) {
        throw new IllegalArgumentException("Task not found");
}
        task.setDescription(description);
}
    }
