package fr.el.pocjhipsterreact;

import fr.el.pocjhipsterreact.config.AsyncSyncConfiguration;
import fr.el.pocjhipsterreact.config.EmbeddedRedis;
import fr.el.pocjhipsterreact.config.EmbeddedSQL;
import fr.el.pocjhipsterreact.config.JacksonConfiguration;
import fr.el.pocjhipsterreact.config.TestSecurityConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = { PocjhipsterreactApp.class, JacksonConfiguration.class, AsyncSyncConfiguration.class, TestSecurityConfiguration.class }
)
@EmbeddedRedis
@EmbeddedSQL
public @interface IntegrationTest {
}
