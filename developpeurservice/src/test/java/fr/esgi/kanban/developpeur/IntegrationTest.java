package fr.esgi.kanban.developpeur;

import fr.esgi.kanban.developpeur.config.AsyncSyncConfiguration;
import fr.esgi.kanban.developpeur.config.DatabaseTestcontainer;
import fr.esgi.kanban.developpeur.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        DeveloppeurserviceApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        fr.esgi.kanban.developpeur.config.JacksonHibernateConfiguration.class,
    }
)
@ImportTestcontainers(DatabaseTestcontainer.class)
public @interface IntegrationTest {}
