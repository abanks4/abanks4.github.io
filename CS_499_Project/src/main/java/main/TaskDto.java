package main;

//The JSON shape of a task, used for creating a task (POST) and in responses
public record TaskDto(String taskId, String name, String description) {

    //Copies a task into the JSON shape sent back to the client
    public static TaskDto from(Task task) {
        return new TaskDto(task.getId(), task.getName(), task.getDescription());
    }
}
