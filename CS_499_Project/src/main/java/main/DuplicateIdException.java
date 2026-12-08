package main;

//Thrown when adding a record whose ID is already in use.
//The REST API turns this into HTTP 409 Conflict
public class DuplicateIdException extends RuntimeException{
    //Builds a message like "Contact with ID C1 already exists."
    public DuplicateIdException(String recordType, String id){
        super(recordType + " with ID " + id + " already exists.");
    }
}
