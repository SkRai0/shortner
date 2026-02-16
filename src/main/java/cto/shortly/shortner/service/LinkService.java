package cto.shortly.shortner.service;

import cto.shortly.shortner.dto.CreateLinkRequest;
import cto.shortly.shortner.dto.LinkStatsResponse;
import cto.shortly.shortner.exception.AliasAlreadyExistsException;
import cto.shortly.shortner.exception.ExpiredLinkException;
import cto.shortly.shortner.exception.InvalidRequestException;
import cto.shortly.shortner.exception.LinkNotFoundException;
import cto.shortly.shortner.model.Link;
import cto.shortly.shortner.repository.LinkRepository;
import cto.shortly.shortner.util.Base62Encoder;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LinkService {

	private static final int MAX_ALIAS_LENGTH = 32;
	private static final String ALIAS_PATTERN = "^[A-Za-z0-9_-]{3,32}$";

	private final LinkRepository linkRepository;

	public LinkService(LinkRepository linkRepository) {
		this.linkRepository = linkRepository;
	}

	@Transactional
	public Link createLink(CreateLinkRequest request) {
		validateOriginalUrl(request.getOriginalUrl());
		validateExpiry(request.getExpiryDate());
		Instant expiryInstant = toInstant(request.getExpiryDate());

		String customAlias = normalizeAlias(request.getCustomAlias());
		if (customAlias != null) {
			validateAlias(customAlias);
			if (linkRepository.existsByAlias(customAlias)) {
				throw new AliasAlreadyExistsException(customAlias);
			}
		}

		Link link = new Link();
		link.setOriginalUrl(request.getOriginalUrl().trim());
		link.setExpiryDate(expiryInstant);
		link.setClickCount(0L);
		link.setActive(true);

		if (customAlias != null) {
			link.setAlias(customAlias);
			return linkRepository.save(link);
		}

		// Save first to obtain an ID, then convert to Base62 alias.
		Link saved = linkRepository.save(link);
		saved.setAlias(Base62Encoder.encode(saved.getId()));
		return linkRepository.save(saved);
	}

	@Transactional
	public String resolveAliasAndTrack(String alias) {
		Link link = findActiveByAlias(alias);
		validateNotExpired(link);

		link.setClickCount(link.getClickCount() + 1);
		link.setLastAccessedAt(Instant.now());
		linkRepository.save(link);
		return link.getOriginalUrl();
	}

	@Transactional(readOnly = true)
	public LinkStatsResponse getStats(String alias) {
		Link link = findActiveByAlias(alias);
		return new LinkStatsResponse(
				link.getAlias(),
				link.getClickCount(),
				link.getCreatedAt(),
				link.getExpiryDate(),
				link.getLastAccessedAt()
		);
	}

	private Link findActiveByAlias(String alias) {
		String normalized = normalizeAlias(alias);
		if (normalized == null) {
			throw new InvalidRequestException("Alias is required");
		}

		return linkRepository.findByAliasAndActiveTrue(normalized)
				.orElseThrow(() -> new LinkNotFoundException(normalized));
	}

	private void validateOriginalUrl(String originalUrl) {
		if (originalUrl == null || originalUrl.isBlank()) {
			throw new InvalidRequestException("originalUrl is required");
		}

		URI uri;
		try {
			uri = URI.create(originalUrl.trim());
		} catch (IllegalArgumentException ex) {
			throw new InvalidRequestException("Invalid URL format");
		}
		String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
		if (!scheme.equals("http") && !scheme.equals("https")) {
			throw new InvalidRequestException("Only http/https URLs are allowed");
		}
		if (uri.getHost() == null || uri.getHost().isBlank()) {
			throw new InvalidRequestException("URL host is required");
		}
	}

	private void validateExpiry(LocalDateTime expiryDate) {
		if (expiryDate != null && !expiryDate.toInstant(ZoneOffset.UTC).isAfter(Instant.now())) {
			throw new InvalidRequestException("expiryDate must be in the future");
		}
	}

	private void validateAlias(String alias) {
		if (alias.length() > MAX_ALIAS_LENGTH) {
			throw new InvalidRequestException("Alias exceeds max length " + MAX_ALIAS_LENGTH);
		}
		if (!alias.matches(ALIAS_PATTERN)) {
			throw new InvalidRequestException("Alias must be 3-32 chars and use [A-Za-z0-9_-]");
		}
	}

	private void validateNotExpired(Link link) {
		if (link.getExpiryDate() != null && !link.getExpiryDate().isAfter(Instant.now())) {
			throw new ExpiredLinkException(link.getAlias());
		}
	}

	private String normalizeAlias(String alias) {
		if (alias == null) {
			return null;
		}
		String trimmed = alias.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private Instant toInstant(LocalDateTime time) {
		if (time == null) {
			return null;
		}
		return time.toInstant(ZoneOffset.UTC);
	}
}
