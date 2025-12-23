package ru.staraks.clothingstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // Разрешенные источники (React dev)
        config.addAllowedOrigin("http://localhost:3000");

        // Разрешаем куки + JWT
        config.setAllowCredentials(true);

        // Разрешенные заголовки
        config.addAllowedHeader("*");

        // Разрешенные методы
        config.addAllowedMethod("*");

        // Разрешаем отправлять Authorization: Bearer
        config.addExposedHeader("Authorization");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
