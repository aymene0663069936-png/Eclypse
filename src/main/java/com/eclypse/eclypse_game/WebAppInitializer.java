// com/eclypse/eclypse_game/WebAppInitializer.java
package com.eclypse.eclypse_game;

import com.eclypse.eclypse_game.config.AppConfig;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Remplace Spring Boot main + web.xml.
 * Tomcat détecte cette classe automatiquement au démarrage.
 */
public class WebAppInitializer
        extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{ AppConfig.class }; // JPA, DataSource, Services
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return null; // tout est dans AppConfig
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{ "/" }; // intercepte toutes les requêtes
    }
}