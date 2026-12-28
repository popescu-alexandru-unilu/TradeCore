package dev.tradecore.api.error;
import dev.tradecore.exception.AccountNotFoundException;
import dev.tradecore.exception.OrderNotFoundException;
import dev.tradecore.exception.InstrumentNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({
    ResourceNotFoundException.class,
    OrderNotFoundException.class,
    AccountNotFoundException.class,
    InstrumentNotFoundException.class})
    public ResponseEntity<ApiError> handleNotFound (RuntimeException ex,HttpServletRequest request){
        HttpStatus status = HttpStatus.NOT_FOUND;
       ApiError error = new ApiError(status.value(),"RESOURCE_NOT_FOUND", request.getRequestURI(),ex.getMessage());
       return ResponseEntity.status(status).body(error);
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleInvalid(IllegalArgumentException ex,HttpServletRequest request){
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ApiError error = new ApiError(status.value(),"BAD_REQUEST",request.getRequestURI(),ex.getMessage());
        return ResponseEntity.status(status).body(error);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex,HttpServletRequest request){
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ApiError error = new ApiError(status.value(),"INTERNAL_SERVER_ERROR",request.getRequestURI(),"Something went wrong");
        return ResponseEntity.status(status).body(error);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request){
        String message = ex.getBindingResult().getFieldErrors().stream().map(error -> error.getField() + ":" + error.getDefaultMessage()).collect(Collectors.joining(", "));
        ApiError errorApi =  new ApiError(400,"VALIDATION_ERROR", request.getRequestURI(),message);
        return ResponseEntity.badRequest().body(errorApi);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleMalformedRequest(HttpMessageNotReadableException ex, HttpServletRequest request){
        ApiError error = new ApiError(400,"BAD_REQUEST", request.getRequestURI(), "Invalid request body");
        return ResponseEntity.badRequest().body(error);
    }
}
