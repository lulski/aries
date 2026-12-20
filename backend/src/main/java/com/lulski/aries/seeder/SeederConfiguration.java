package com.lulski.aries.seeder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lulski.aries.blog.user.UserService;

/**
 * Wires the seeder only when {@code aries.seeder.enabled=true}.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnBooleanProperty("aries.seeder.enabled")
@EnableConfigurationProperties(SeederProperties.class)
class SeederConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(SeederConfiguration.class);

    @Bean
    UserSeeder userSeeder(UserService userService) {
        return new UserSeeder(userService);
    }

    @Bean
    ApplicationRunner userSeederRunner(
            UserSeeder userSeeder, SeederProperties properties, ApplicationContext context) {
        return args -> {
            LOGGER.info("seeding users from {}", properties.usersCsv().getDescription());
            UserSeeder.SeedResult result = userSeeder.seed(properties.usersCsv()).block();
            LOGGER.info("!!! SEEDING FINISHED !!! inserted={}, skipped={}",
                    result.inserted(), result.skipped());

            if (properties.exitOnCompletion()) {
                System.exit(SpringApplication.exit(context));
            }
        };
    }
}
