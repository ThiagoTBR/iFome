package br.com.fiap.ifome.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class OpenApiConfigTest {
    @Test
    void openApiConfig_DeveCriarCustomOpenAPI() {
        OpenApiConfig config = new OpenApiConfig();
        assertNotNull(config.customOpenAPI());
    }
}
