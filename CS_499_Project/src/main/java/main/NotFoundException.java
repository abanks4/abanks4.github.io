package main;

//Thrown when no record exists with the requested ID.
//The REST API turns this into HTTP 404 Not Found
public class NotFoundException extends RuntimeException {
    //Builds a message like "Contact with ID C1 was not found."
    public NotFoundException(String recordType, String id){
        super(recordType + " with ID " + id + " was not found.");
    }
}
