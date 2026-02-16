package cto.shortly.shortner.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Schema(description = "Request payload for creating a short URL")
public class CreateLinkRequest {

	@NotBlank(message = "originalUrl is required")
	@Schema(
			description = "Target URL that will be shortened",
			example = "https://example.com/very/long/url"
	)
	private String originalUrl;

	@Schema(
			description = "Optional custom alias. Allowed: letters, numbers, underscore, hyphen",
			example = "gojo123"
	)
	private String customAlias;

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@Schema(
			description = "Optional expiry date-time in UTC (yyyy-MM-dd'T'HH:mm:ss)",
			example = "2026-12-31T23:59:59"
	)
	private LocalDateTime expiryDate;

	public String getOriginalUrl() {
		return originalUrl;
	}

	public void setOriginalUrl(String originalUrl) {
		this.originalUrl = originalUrl;
	}

	public String getCustomAlias() {
		return customAlias;
	}

	public void setCustomAlias(String customAlias) {
		this.customAlias = customAlias;
	}

	public LocalDateTime getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(LocalDateTime expiryDate) {
		this.expiryDate = expiryDate;
	}
}
