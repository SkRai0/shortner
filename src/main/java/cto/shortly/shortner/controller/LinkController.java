package cto.shortly.shortner.controller;

import cto.shortly.shortner.dto.CreateLinkRequest;
import cto.shortly.shortner.dto.CreateLinkResponse;
import cto.shortly.shortner.dto.ErrorResponse;
import cto.shortly.shortner.dto.LinkStatsResponse;
import cto.shortly.shortner.model.Link;
import cto.shortly.shortner.service.LinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/links")
@Tag(name = "Links", description = "Create short links and fetch link analytics")
public class LinkController {

	private final LinkService linkService;

	public LinkController(LinkService linkService) {
		this.linkService = linkService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create short URL", description = "Creates a new short link from an original URL")
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "201",
					description = "Link created",
					content = @Content(schema = @Schema(implementation = CreateLinkResponse.class))
			),
			@ApiResponse(
					responseCode = "400",
					description = "Invalid request payload",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))
			),
			@ApiResponse(
					responseCode = "409",
					description = "Alias already exists",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))
			),
			@ApiResponse(responseCode = "429", description = "Rate limit exceeded")
	})
	public CreateLinkResponse createLink(@Valid @RequestBody CreateLinkRequest request) {
		Link saved = linkService.createLink(request);
		String shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/{alias}")
				.buildAndExpand(saved.getAlias())
				.toUriString();
		return new CreateLinkResponse(
				shortUrl,
				saved.getAlias(),
				saved.getExpiryDate(),
				saved.getCreatedAt()
		);
	}

	@GetMapping("/{alias}/stats")
	@Operation(summary = "Get link analytics", description = "Returns click and lifecycle stats for a short alias")
	@ApiResponses(value = {
			@ApiResponse(
					responseCode = "200",
					description = "Stats fetched",
					content = @Content(schema = @Schema(implementation = LinkStatsResponse.class))
			),
			@ApiResponse(
					responseCode = "404",
					description = "Alias not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))
			)
	})
	public LinkStatsResponse stats(@PathVariable String alias) {
		return linkService.getStats(alias);
	}
}
