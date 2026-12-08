package main;

//The JSON body for updating a task (PUT). There is no ID field because the ID can never change
public record TaskUpdateDto(String name, String description) {
}
