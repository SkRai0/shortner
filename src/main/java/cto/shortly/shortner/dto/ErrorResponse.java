package cto.shortly.shortner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Standard API error payload")
public class ErrorResponse {

	@Schema(example = "2026-02-16T17:25:45Z")
	private Instant timestamp;

	@Schema(example = "400")
	private int status;

	@Schema(example = "Bad Request")
	private String error;

	@Schema(example = "Only http/https URLs are allowed")
	private String message;

	public ErrorResponse(Instant timestamp, int status, String error, String message) {
		this.timestamp = timestamp;
		this.status = status;
		this.error = error;
		this.message = message;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public int getStatus() {
		return status;
	}

	public String getError() {
		return error;
	}

	public String getMessage() {
		return message;
	}
}
