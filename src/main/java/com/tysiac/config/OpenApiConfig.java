package com.tysiac.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//Dokumentacja REST API dostępna pod /swagger-ui.html
@Configuration
public class OpenApiConfig {

    //Opis API widoczny w Swagger UI
    @Bean
    public OpenAPI tysiacOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Tysiąc - API")
                .version("0.1.0")
                .description("Dwuosobowy Tysiąc: człowiek kontra agent uczony ze wzmocnieniem (MaskablePPO, ONNX)."));
    }
}
