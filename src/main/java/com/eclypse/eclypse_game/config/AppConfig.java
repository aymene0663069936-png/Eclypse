// com/eclypse/eclypse_game/config/AppConfig.java
package com.eclypse.eclypse_game.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.servlet.config.annotation.*;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableWebMvc
@EnableTransactionManagement
@ComponentScan(basePackages = "com.eclypse.eclypse_game")
@EnableJpaRepositories(basePackages = "com.eclypse.eclypse_game.repository")
public class AppConfig implements WebMvcConfigurer {

    // ═══════════════════════════════════════════
    //  BASE DE DONNÉES — remplace application.properties
    // ═══════════════════════════════════════════
    @Bean
    public DataSource dataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setJdbcUrl("jdbc:mysql://localhost:3306/eclypse_db");
        ds.setUsername("root");
        ds.setPassword("");
        return ds;
    }

    // ═══════════════════════════════════════════
    //  JPA / HIBERNATE
    // ═══════════════════════════════════════════
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource());
        em.setPackagesToScan("com.eclypse.eclypse_game.entity");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Properties props = new Properties();
        //props.setProperty("hibernate.hbm2ddl.auto", "create");  // au lieu de "update"
       props.setProperty("hibernate.hbm2ddl.auto",   "update");  // comme ddl-auto=update
        props.setProperty("hibernate.show_sql",        "true");
        em.setJpaProperties(props);

        return em;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    // ═══════════════════════════════════════════
    //  THYMELEAF — remplace spring.thymeleaf.*
    // ═══════════════════════════════════════════
    @Bean
    public ClassLoaderTemplateResolver templateResolver() {
        ClassLoaderTemplateResolver r = new ClassLoaderTemplateResolver();
        r.setPrefix("templates/");   // src/main/resources/templates/
        r.setSuffix(".html");
        r.setTemplateMode("HTML");
        r.setCharacterEncoding("UTF-8");
        r.setCacheable(false);       // comme thymeleaf.cache=false
        return r;
    }

    @Bean
    public SpringTemplateEngine templateEngine() {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templateResolver());
        engine.setEnableSpringELCompiler(true);
        return engine;
    }

    @Bean
    public ThymeleafViewResolver viewResolver() {
        ThymeleafViewResolver vr = new ThymeleafViewResolver();
        vr.setTemplateEngine(templateEngine());
        vr.setCharacterEncoding("UTF-8");
        return vr;
    }

    // ═══════════════════════════════════════════
    //  FICHIERS STATIQUES (css, js, images)
    //  remplace le comportement auto de Spring Boot
    // ═══════════════════════════════════════════
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/");
        registry.addResourceHandler("/sounds/**")
                .addResourceLocations("classpath:/static/sounds/");
    }
}