package com.example.mechimate.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("智启机电-迎新小助手 API")
                        .version("1.0.0")
                        .description("武汉理工大学机电工程学院迎新系统后端API文档")
                        .contact(new Contact()
                                .name("机电工程学院")
                                .email("jdx@whut.edu.cn")));
    }
}