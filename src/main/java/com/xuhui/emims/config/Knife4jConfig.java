package com.xuhui.emims.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("环境监测管理系统 API")
                        .description("EMIMS - Environmental Monitoring Information Management System")
                        .version("1.0.0")
                        .contact(new Contact().name("EMIMS Team")));
    }
}
