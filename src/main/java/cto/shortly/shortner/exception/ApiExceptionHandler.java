package cto.shortly.shortner.exception;

import cto.shortly.shortner.dto.ErrorResponse;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(AliasAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> handleAliasExists(AliasAlreadyExistsException ex) {
		return build(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(LinkNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(LinkNotFoundException ex) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(ExpiredLinkException.class)
	public ResponseEntity<ErrorResponse> handleExpired(ExpiredLinkException ex) {
		return build(HttpStatus.GONE, ex.getMessage());
	}

	@ExceptionHandler(InvalidRequestException.class)
	public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex) {
		return build(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
		FieldError first = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
		String message = first == null ? "Invalid request" : first.getField() + ": " + first.getDefaultMessage();
		return build(HttpStatus.BAD_REQUEST, message);
	}

	private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
		ErrorResponse body = new ErrorResponse(
				Instant.now(),
				status.value(),
				status.getReasonPhrase(),
				message
		);
		return ResponseEntity.status(status).body(body);
	}
}
