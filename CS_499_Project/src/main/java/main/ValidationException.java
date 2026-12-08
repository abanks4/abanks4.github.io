package main;

//Thrown when a value breaks one of the client's requirements, such as a name that
//that is too long or a phone number that is not 10 digits.
//The REST API turns this into HTTP 400 Bad request
public class ValidationException extends RuntimeException{
    //The message explains which rule was broken, like "Phone must be exactly 10 digits."
    public ValidationException(String message){
        super(message);
    }
}
