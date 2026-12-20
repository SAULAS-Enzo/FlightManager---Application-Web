package fr.univ.orleans.saulas.flightmanager.configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration Web MVC pour exposer les documents PDF et ressources uploadées.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configure les gestionnaires de ressources statiques afin de servir les fichiers du dossier {@code /uploads/**}.
     *
     * @param registry le registre des gestionnaires de ressources Spring MVC
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        List<String> locations = new ArrayList<>();
        for (Path candidate : List.of(
                Paths.get("data", "uploads"),
                Paths.get("backend", "data", "uploads"))) {
            Path resolved = candidate.toAbsolutePath().normalize();
            if (Files.isDirectory(resolved)) {
                String uri = resolved.toUri().toString();
                locations.add(uri.endsWith("/") ? uri : uri + "/");
            }
        }

        if (locations.isEmpty()) {
            String fallback = Paths.get("data", "uploads").toAbsolutePath().normalize().toUri().toString();
            locations.add(fallback.endsWith("/") ? fallback : fallback + "/");
        }

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(locations.toArray(String[]::new));
    }
}
