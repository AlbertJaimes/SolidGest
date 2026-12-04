package com.puntosacopio.backend.config;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

// Render entrega DATABASE_URL como postgres://usuario:clave@host:5432/base.
// Spring necesita una URL JDBC y el usuario y la clave por separado.
public class RenderDatabaseUrlProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String databaseUrl = environment.getProperty("DATABASE_URL");
        if (!tieneTexto(databaseUrl)) {
            return;
        }
        if (tieneTexto(environment.getProperty("DB_URL"))
                || tieneTexto(environment.getProperty("SPRING_DATASOURCE_URL"))) {
            return;
        }

        String normalizada = databaseUrl;
        if (normalizada.startsWith("postgres://")) {
            normalizada = "postgresql://" + normalizada.substring("postgres://".length());
        }

        URI uri = URI.create(normalizada);
        String userInfo = uri.getUserInfo();
        if (userInfo == null || !userInfo.contains(":")) {
            return;
        }

        String[] partes = userInfo.split(":", 2);
        String usuario = URLDecoder.decode(partes[0], StandardCharsets.UTF_8);
        String clave = URLDecoder.decode(partes[1], StandardCharsets.UTF_8);
        int puerto = uri.getPort() == -1 ? 5432 : uri.getPort();
        String jdbcUrl = "jdbc:postgresql://" + uri.getHost() + ":" + puerto + uri.getPath() + "?sslmode=require";

        Map<String, Object> propiedades = new HashMap<>();
        propiedades.put("spring.datasource.url", jdbcUrl);
        propiedades.put("spring.datasource.username", usuario);
        propiedades.put("spring.datasource.password", clave);
        environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", propiedades));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    private boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
