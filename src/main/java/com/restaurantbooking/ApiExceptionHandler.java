package com.restaurantbooking;

import com.restaurantbooking.reservation.BookingRuleException;
import com.restaurantbooking.reservation.ReservationNotFoundException;
import java.util.List;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns exceptions into ProblemDetail responses. The parent class covers Spring's own errors, such as bad JSON. */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler
    ProblemDetail handleBrokenRule(BookingRuleException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handleNotFound(ReservationNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /** Two customers asked for the same table at once, and the database rejected the second one. */
    @ExceptionHandler
    ProblemDetail handleDoubleBooking(DataIntegrityViolationException exception) {
        String message = exception.getMostSpecificCause().getMessage();
        if (message == null || !message.contains("reservation_no_overlap")) {
            throw exception;
        }
        return tableJustTaken();
    }

    /** Simultaneous bookings can also block each other. PostgreSQL then cancels one of them (a deadlock). */
    @ExceptionHandler
    ProblemDetail handleDeadlock(CannotAcquireLockException exception) {
        return tableJustTaken();
    }

    private static ProblemDetail tableJustTaken() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Somebody has just booked that table. Please try again");
    }

    /** Adds which fields are wrong to the standard 400 response. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<String> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .sorted()
                .toList();
        exception.getBody().setProperty("errors", errors);
        return handleExceptionInternal(exception, null, headers, status, request);
    }
}
