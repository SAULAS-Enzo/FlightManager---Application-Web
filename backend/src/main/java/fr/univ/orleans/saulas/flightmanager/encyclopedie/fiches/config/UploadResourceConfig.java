package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration Spring MVC exposant les documents statiques (PDF et logos des fiches)
 * sous le préfixe d'URL {@code /uploads/**}.
 */
@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {

    /**
     * Constructeur par défaut de la configuration des ressources statiques d'upload.
     */
    public UploadResourceConfig() {
    }

    /**
     * Associe la route HTTP {@code /uploads/**} aux répertoires physiques et au classpath
     * contenant les fichiers PDF des fiches encyclopédiques.
     *
     * @param registry le registre des gestionnaires de ressources statiques Spring MVC
     */
    @Override
    public void addResourceHandlers(final ResourceHandlerRegistry registry) {
        String uploadsDisque = Paths.get("uploads").toAbsolutePath().toUri().toString();
        String uploadsStaticSrc = Paths.get("src", "main", "resources", "static", "uploads")
                .toAbsolutePath().toUri().toString();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(
                        uploadsDisque,
                        uploadsStaticSrc,
                        "classpath:/static/uploads/");
    }
}
