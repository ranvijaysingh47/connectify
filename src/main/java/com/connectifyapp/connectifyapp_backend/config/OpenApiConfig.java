//package com.connectifyapp.connectifyapp_backend.config;
//
//import io.swagger.v3.oas.models.OpenAPI;
//import io.swagger.v3.oas.models.info.Info;
//import io.swagger.v3.oas.models.servers.Server;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//
//import java.util.List;
//
//
//@Configuration
//public class OpenApiConfig {
//
//    @Value("${server.servlet.context-path:/}")
//    private String contextPath;
//
//    @Bean
//    public OpenAPI customOpenAPI() {
//        Server server = new Server();
//        server.setUrl(contextPath);
//
//        return new OpenAPI()
//                .servers(List.of(server))
//                .info(new Info()
//                        .title("ConnectifyApp API")
//                        .version("1.0")
//                        .description("ConnectifyApp Backend API"));
//    }
//}
