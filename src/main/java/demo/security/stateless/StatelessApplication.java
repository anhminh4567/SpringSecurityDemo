package demo.security.stateless;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.ConfigurableEnvironment;

@SpringBootApplication
public class StatelessApplication {

	public static void main(String[] args) {
        ConfigurableApplicationContext context =
                SpringApplication.run(StatelessApplication.class, args);
        Logger logger = LoggerFactory.getLogger(StatelessApplication.class);
        ConfigurableEnvironment env = context.getEnvironment();
        logger.info("Active profiles: {}", String.join(",", env.getActiveProfiles()));
        logger.info("Server port: {}", env.getProperty("server.port", "8080"));
        logger.info("Application name: {}", env.getProperty("spring.application.name", "StatelessApplication"));

        // Print all environment variables (optional)
        System.getenv().forEach((key, value) -> logger.debug("ENV: {}={}", key, value));
        logger.info("Application Url: {} ",
                "http://localhost:" + env.getProperty("server.port", "8080"));
    }


}
