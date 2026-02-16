package cto.shortly.shortner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Response payload for a newly created short URL")
public class CreateLinkResponse {
	@Schema(example = "http://localhost:8080/gojo123")
	private String shortUrl;
	@Schema(example = "gojo123")
	private String alias;
	@Schema(example = "2026-12-31T23:59:59Z")
	private Instant expiryDate;
	@Schema(example = "2026-02-16T21:30:00Z")
	private Instant createdAt;

	public CreateLinkResponse(String shortUrl, String alias, Instant expiryDate, Instant createdAt) {
		this.shortUrl = shortUrl;
		this.alias = alias;
		this.expiryDate = expiryDate;
		this.createdAt = createdAt;
	}

	public String getShortUrl() {
		return shortUrl;
	}

	public String getAlias() {
		return alias;
	}

	public Instant getExpiryDate() {
		return expiryDate;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
