package cto.shortly.shortner.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Analytics response for a short link alias")
public class LinkStatsResponse {
	@Schema(example = "gojo123")
	private String alias;
	@Schema(example = "1240")
	private long totalClicks;
	@Schema(example = "2026-02-16T21:30:00Z")
	private Instant createdAt;
	@Schema(example = "2026-12-31T23:59:59Z")
	private Instant expiryDate;
	@Schema(example = "2026-02-16T21:49:20Z")
	private Instant lastAccessedAt;

	public LinkStatsResponse(
			String alias,
			long totalClicks,
			Instant createdAt,
			Instant expiryDate,
			Instant lastAccessedAt
	) {
		this.alias = alias;
		this.totalClicks = totalClicks;
		this.createdAt = createdAt;
		this.expiryDate = expiryDate;
		this.lastAccessedAt = lastAccessedAt;
	}

	public String getAlias() {
		return alias;
	}

	public long getTotalClicks() {
		return totalClicks;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getExpiryDate() {
		return expiryDate;
	}

	public Instant getLastAccessedAt() {
		return lastAccessedAt;
	}
}
