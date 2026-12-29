package com.wipro.talentnext.student.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI studentManagementOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Student Management REST API")
                .description("API documentation for Wipro TalentNext Student Management System")
                .version("1.0.0")
                .contact(new Contact().name("Wipro TalentNext").email("support@wipro.edu")));
    }
}
