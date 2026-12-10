package com.demo.restdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    /**
     * Esta descripcion es publica (la ve quien consume el servicio): explica la forma de los
     * errores pero NO incluye el catalogo de codigos, que es documentacion interna.
     */
    private static final String DESCRIPTION = "Microservicio de ejemplo: usuarios, expedientes de empleado y envio"
            + " de correo.\n\n"
            + "**Respuestas de error**\n\n"
            + "- Validacion de datos (HTTP 400): `{ \"DE-400\": [ { \"campo\": \"mensaje\" } ] }`\n"
            + "- Cualquier otro error: `{ \"codigo\": \"BE-nnn\", \"mensaje\": \"mensaje generico\" }`\n\n"
            + "Los mensajes son genericos a proposito. Para reportar un problema indique el `codigo` y el valor"
            + " del header `X-Trace-Id` de la respuesta.";

    @Bean
    public OpenAPI restDemoOpenApi() {
        return new OpenAPI().info(new Info()
                .title("rest-demo API")
                .version("v1")
                .description(DESCRIPTION));
    }
}
