package main;

public class Task {
	
	//Immutable task Id
    private final String taskId;
    //Task name
    private String name;
    //Task Description
    private String description;

    //Constructor for Task object with validation using setters
    public Task(String taskId, String name, String description){
    	
    	validateTaskId(taskId);
    	this.taskId = taskId;

    	setName(name);
    	setDescription(description);

    }

    //Getter for task ID
    public String getTaskId() {
        return taskId;
    }
    
    //Getter for task name
    public String getName() {
        return name;
    }

    //Getter for task description
    public String getDescription() {
        return description;
    }

    //Setter for task name with validation
    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    //Setter for task description with validation	
    public void setDescription(String description) {
        validateDescription(description);
        this.description = description;
    }
    
    //Validation methods for fields
    private static void validateTaskId(String taskId) {
    	 if(taskId == null){
             throw new IllegalArgumentException("Invalid Task Id");
         }
    	 
    	 if(taskId.length() > 10){
             throw new IllegalArgumentException("Invalid Task Id");
         }
        
    }
    
    private static void validateName(String name) {
    	if(name == null){
            throw new IllegalArgumentException("Invalid name");
        }
    	
    	if(name.length() > 20){
            throw new IllegalArgumentException("Invalid name");
        }
    }
    
    private static void validateDescription(String description) {
    if(description == null) {           
    	throw new IllegalArgumentException("Invalid description");
    }
    if(description.length() > 50) {           
    	throw new IllegalArgumentException("Invalid description");
    	}
    }
}
