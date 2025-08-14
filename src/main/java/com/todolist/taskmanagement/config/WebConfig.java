package com.todolist.taskmanagement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración web para el manejo de recursos estáticos y rutas
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Configurar el manejo de recursos estáticos
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600); // Cache por 1 hora
        
        // Configurar específicamente para archivos CSS y JS
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/");
        
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Mapear la ruta raíz a index.html
        registry.addViewController("/").setViewName("forward:/index.html");
        
        // Mapear otras rutas comunes
        registry.addViewController("/home").setViewName("forward:/index.html");
        registry.addViewController("/tasks").setViewName("forward:/index.html");
    }
}
