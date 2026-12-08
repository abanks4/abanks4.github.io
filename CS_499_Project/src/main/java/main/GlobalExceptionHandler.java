package main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.dao.DataIntegrityViolationException;

//Turns the custom exceptions into the right HTTP status codes in one place,
//so the controllers don't need try/catch blocks
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    //Writes unexpected errors to the server log so developers can see the details
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //A field broke one of the client's requirements: 400 Bad Request
    @ExceptionHandler(ValidationException.class)
    public ProblemDetail handleValidation(ValidationException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());

    }

    //No record has that ID: 404 Not Found
    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    //The ID is already in use: 409 Conflict
    @ExceptionHandler(DuplicateIdException.class)
    public ProblemDetail handleDuplicate(DuplicateIdException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    //The appointment time overlaps another appointment: 409 Conflict
    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    //A database rule blocked the change: 409 Conflict.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDatabaseRule(DataIntegrityViolationException ex) {
        log.warn("A database rule blocked a change", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "This change breaks a database rule, such as deleting a contact that still has appointments.");
    }

    //Anything unexpected: 500 Internal Server Error. Details are written to
    //the server log for developers, but the user only sees a generic message, so the
    //response does not reveal internal information
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error while handling a request", ex);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred.");
    }
}

