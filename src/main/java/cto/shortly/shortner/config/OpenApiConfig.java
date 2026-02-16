package cto.shortly.shortner.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI shortnerOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Shortner API")
						.description("URL shortener service APIs for link creation, redirection, and analytics")
						.version("v1")
						.contact(new Contact().name("Shortner Team"))
						.license(new License().name("Proprietary")));
	}
}
