package main;

import java.time.Clock;
import java.time.LocalDateTime;

//Holds every field rule from the client's requirements
public class Validator {
    //Longest ID allowed for a contact, task, or appointment
    public static final int MAX_ID_LENGTH = 10;
    //Longest first or last name allowed
    public static final int MAX_PERSON_NAME_LENGTH = 10;
    //Longest address allowed
    public static final int MAX_ADDRESS_LENGTH = 30;
    //A phone number must have exactly this many digits
    public static final int PHONE_LENGTH = 10;
    //Longest task name allowed
    public static final int MAX_TASK_NAME_LENGTH = 20;
    //Longest task or appointment description allowed
    public static final int MAX_DESCRIPTION_LENGTH = 50;

    //A pattern that only matches exactly 10 digits
    private static final String PHONE_FORMAT = "\\d{" + PHONE_LENGTH + "}";

    //Checks a required text field is present, not null, and within its length limit
    //returns the value unchanged, so callers can validate and assign in one step
    //throws ValidationException if the value is null, blank, or too long
    public static String requireText(String value, String fieldName, int maxLength){
        if (value == null || value.isBlank()){
            throw new ValidationException(
                    fieldName + " is required.");
            }
        if (value.length() > maxLength){
            throw new ValidationException(
                    fieldName + " cannot be longer than " + maxLength + " characters.");
            }
        return value;
        }
        //Checks an ID. Each record type shares the same ID rule
    public static String requireId(String id, String fieldName){
        return requireText(id, fieldName, MAX_ID_LENGTH);
    }

    //Checks that a phone number is 10 digits exactly
    public static String requirePhone(String phone){
        if (phone == null || !phone.matches(PHONE_FORMAT)){
            throw new ValidationException("Phone must be exactly " + PHONE_LENGTH + " digits.");
        }
        return phone;
    }
    //Checks that an appointment date is present and not in the past
    //The clock is passed in so tests can control what "now" means
    public static LocalDateTime requireFutureDate(LocalDateTime date, Clock clock) {
        if (date == null){
            throw new ValidationException("Appointment date is required");
        }
        if (date.isBefore(LocalDateTime.now(clock))){
            throw new ValidationException("Appointment date cannot be in the past.");
        }
        return date;
    }
    //Checks that an appointment's end time is present and comes after its start time
    public static LocalDateTime requireEndAfterStart(LocalDateTime start, LocalDateTime end){
        if (end == null) {
            throw new ValidationException("End time is required");
        }
        if (!end.isAfter(start)){
            throw new ValidationException("End time must be after the start time.");
        }
        return end;
    }
}
