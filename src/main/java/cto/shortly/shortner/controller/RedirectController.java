package cto.shortly.shortner.controller;

import cto.shortly.shortner.dto.ErrorResponse;
import cto.shortly.shortner.service.LinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Redirect", description = "Resolve alias and redirect to original URL")
public class RedirectController {

	private final LinkService linkService;

	public RedirectController(LinkService linkService) {
		this.linkService = linkService;
	}

	@GetMapping("/{alias}")
	@Operation(summary = "Redirect by alias", description = "Resolves alias and returns HTTP 302 redirect")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "302", description = "Redirect to original URL"),
			@ApiResponse(
					responseCode = "404",
					description = "Alias not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))
			),
			@ApiResponse(
					responseCode = "410",
					description = "Alias expired",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))
			)
	})
	public ResponseEntity<Void> redirect(@PathVariable String alias) {
		String originalUrl = linkService.resolveAliasAndTrack(alias);
		HttpHeaders headers = new HttpHeaders();
		headers.setLocation(URI.create(originalUrl));
		return new ResponseEntity<>(headers, HttpStatus.FOUND);
	}
}
