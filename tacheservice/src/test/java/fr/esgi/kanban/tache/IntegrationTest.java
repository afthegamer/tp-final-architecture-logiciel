package fr.esgi.kanban.tache;

import fr.esgi.kanban.tache.config.AsyncSyncConfiguration;
import fr.esgi.kanban.tache.config.DatabaseTestcontainer;
import fr.esgi.kanban.tache.config.JacksonConfiguration;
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
        TacheserviceApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        fr.esgi.kanban.tache.config.JacksonHibernateConfiguration.class,
    }
)
@ImportTestcontainers(DatabaseTestcontainer.class)
public @interface IntegrationTest {}
