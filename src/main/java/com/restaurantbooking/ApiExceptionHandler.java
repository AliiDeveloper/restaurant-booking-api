package com.restaurantbooking;

import com.restaurantbooking.openinghours.InvalidOpeningHoursException;
import com.restaurantbooking.reservation.BookingRuleException;
import com.restaurantbooking.reservation.ReservationNotFoundException;
import com.restaurantbooking.table.TableNotFoundException;
import java.util.List;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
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
    ProblemDetail handleInvalidOpeningHours(InvalidOpeningHoursException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler({ReservationNotFoundException.class, TableNotFoundException.class})
    ProblemDetail handleNotFound(RuntimeException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * Wrong or missing credentials. There is no WWW-Authenticate header on purpose: with it, the browser would open
     * its own login window and then send the credentials by itself.
     */
    @ExceptionHandler
    ProblemDetail handleUnauthenticated(AuthenticationException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Staff only: wrong or missing credentials");
    }

    /** The database rejected a change. The name of the broken constraint tells us why. */
    @ExceptionHandler
    ProblemDetail handleBrokenConstraint(DataIntegrityViolationException exception) {
        String message = String.valueOf(exception.getMostSpecificCause().getMessage());
        if (message.contains("reservation_no_overlap")) { // Two customers asked for the same table at once
            return tableJustTaken();
        }
        if (message.contains("dining_table_table_number_key")) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Another table already has that number");
        }
        throw exception;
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
