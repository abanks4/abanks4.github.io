package main;

//A Task for the project. The ID cannot change, and the name and
//description are checked by Validator before they are saved
public final class Task implements Entity {

    //The task ID can't change after the task is created
    private final String taskId;
    //Fields that can be updated
    private String name;
    private String description;

    //Checks the ID once, then uses update() so the field checks are only written once
    public Task(String taskId, String name, String description) {
        this.taskId = Validator.requireId(taskId, "Task ID");
        update(name, description);
    }

    //Returns the task ID
    @Override
    public String getId() {
        return taskId;
    }

    //Returns the task name
    public String getName() {
        return name;
    }

    //Returns the description
    public String getDescription() {
        return description;
    }

    //Changes the name. It is checked first, so a bad value leaves the old one in place
    public void setName(String name) {
        this.name = checkName(name);
    }

    //Changes the description. It is checked first, so a bad value leaves the old one in place
    public void setDescription(String description) {
        this.description = checkDescription(description);
    }

    //Changes the name and description together. Both are checked first,
    //so a bad value leaves the task unchanged
    public void update(String name, String description) {
        String checkedName = checkName(name);
        String checkedDescription = checkDescription(description);

        this.name = checkedName;
        this.description = checkedDescription;
    }

    //Task name is required and cannot be longer than 20 characters
    private static String checkName(String value) {
        return Validator.requireText(value, "Task name", Validator.MAX_TASK_NAME_LENGTH);
    }

    //Description is required and cannot be longer than 50 characters
    private static String checkDescription(String value) {
        return Validator.requireText(value, "Description", Validator.MAX_DESCRIPTION_LENGTH);
    }
}
