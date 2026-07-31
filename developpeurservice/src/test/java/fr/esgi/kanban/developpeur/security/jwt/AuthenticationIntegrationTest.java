package fr.esgi.kanban.developpeur.security.jwt;

import fr.esgi.kanban.developpeur.config.SecurityConfiguration;
import fr.esgi.kanban.developpeur.config.SecurityJwtConfiguration;
import fr.esgi.kanban.developpeur.config.WebConfigurer;
import fr.esgi.kanban.developpeur.management.SecurityMetersService;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import tech.jhipster.config.JHipsterProperties;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        JHipsterProperties.class,
        WebConfigurer.class,
        SecurityConfiguration.class,
        SecurityJwtConfiguration.class,
        SecurityMetersService.class,
        JwtAuthenticationTestUtils.class,
    }
)
public @interface AuthenticationIntegrationTest {}
