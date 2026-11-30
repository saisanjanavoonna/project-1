package com.deloitte.its.projectservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * springdoc builds the OpenAPI document (/v3/api-docs) from the controllers. This bean adds
 * the title, description and version shown at the top of Swagger UI. The title is taken from
 * spring.application.name, so the same class works unchanged in user, project and issue service.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi(@Value("${spring.application.name}") String serviceName) {
        return new OpenAPI().info(new Info()
                .title(serviceName + " API")
                .description("Issue Tracking System: REST API of " + serviceName)
                .version("1.0.0")
                .contact(new Contact().name("ITS Team")));
    }
}