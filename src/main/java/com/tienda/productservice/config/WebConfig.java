package com.tienda.productservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Mantenemos el prefijo virtual /uploads/** para no cambiar la lógica de la DB,
        // pero apuntamos físicamente a la carpeta de Descargas.
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:///C:/Users/arior/Downloads/uploads/");
    }
}