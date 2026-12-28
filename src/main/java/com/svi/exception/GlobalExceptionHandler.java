package com.svi.exception;

import com.svi.constant.ErrorMessage;
import com.svi.dto.response.MessageResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException e) {
        return error(HttpStatus.BAD_REQUEST, ErrorMessage.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<Object> handleInvalid(InvalidRequestException e) {
        return error(HttpStatus.BAD_REQUEST, e.reason());
    }

    @ExceptionHandler(RecordNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(RecordNotFoundException e) {
        return error(HttpStatus.NOT_FOUND, e.reason());
    }

    @ExceptionHandler(GameRuleException.class)
    public ResponseEntity<Object> handleGameRule(GameRuleException e) {
        return error(HttpStatus.CONFLICT, e.reason());
    }

    @ExceptionHandler(StorageUnavailableException.class)
    public ResponseEntity<Object> handleUnavailable(StorageUnavailableException e) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, e.reason());
    }

    @ExceptionHandler(StorageException.class)
    public ResponseEntity<Object> handleStorage(StorageException e) {
        return error(HttpStatus.SERVICE_UNAVAILABLE, e.reason());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception e) {
        LOG.error("Unexpected exception", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessage.SERVER_ERROR);
    }

    /** Every error raised by Spring itself (validation, bad JSON, 404, 405, 415) ends up here. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        return ResponseEntity.status(status)
                .headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new MessageResponse(messageFor(status).text()));
    }

    private static ResponseEntity<Object> error(HttpStatus status, ErrorMessage message) {
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new MessageResponse(message.text()));
    }

    private static ErrorMessage messageFor(HttpStatusCode status) {
        if (status.is5xxServerError()) {
            return ErrorMessage.SERVER_ERROR;
        }
        return switch (status.value()) {
            case 404 -> ErrorMessage.NOT_FOUND;
            case 405 -> ErrorMessage.METHOD_NOT_ALLOWED;
            case 406, 415 -> ErrorMessage.UNSUPPORTED_MEDIA_TYPE;
            default -> ErrorMessage.BAD_REQUEST;
        };
    }
}
