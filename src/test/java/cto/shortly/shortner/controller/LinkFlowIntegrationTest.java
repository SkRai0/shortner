package cto.shortly.shortner.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LinkFlowIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void createAndRedirectAndStatsFlow() throws Exception {
		mockMvc.perform(
						post("/api/links")
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
										{
										  "originalUrl": "https://example.com/very/long/url",
										  "customAlias": "gojo123"
										}
										""")
				)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.alias").value("gojo123"))
				.andExpect(jsonPath("$.shortUrl").value("http://localhost/gojo123"));

		mockMvc.perform(get("/gojo123"))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", "https://example.com/very/long/url"));

		mockMvc.perform(get("/api/links/gojo123/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.alias").value("gojo123"))
				.andExpect(jsonPath("$.totalClicks").value(1));
	}

	@Test
	void rejectInvalidScheme() throws Exception {
		mockMvc.perform(
						post("/api/links")
								.contentType(MediaType.APPLICATION_JSON)
								.content("""
										{
										  "originalUrl": "ftp://example.com/file"
										}
										""")
				)
				.andExpect(status().isBadRequest());
	}

	@Test
	void rejectDuplicateAlias() throws Exception {
		String body = """
				{
				  "originalUrl": "https://example.com/a",
				  "customAlias": "dupe001"
				}
				""";

		mockMvc.perform(post("/api/links").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated());
		mockMvc.perform(post("/api/links").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isConflict());
	}
}
