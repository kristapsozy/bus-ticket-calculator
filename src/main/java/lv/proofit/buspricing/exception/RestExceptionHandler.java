package lv.proofit.buspricing.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestControllerAdvice
class RestExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });

        return createErrorResponse("Validation Failed", null, fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Map<String, Object>> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        return createErrorResponse("Invalid JSON", "Request body contains invalid JSON or data type mismatch", null);
    }

    private static ResponseEntity<Map<String, Object>> createErrorResponse(String error, String message, Object fieldErrors) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", error);
        
        if (message != null) {
            errorResponse.put("message", message);
        }
        if (fieldErrors != null) {
            errorResponse.put("fieldErrors", fieldErrors);
        }
        
        return new ResponseEntity<>(errorResponse, BAD_REQUEST);
    }
}