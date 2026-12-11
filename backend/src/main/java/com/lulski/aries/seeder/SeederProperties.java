package com.lulski.aries.seeder;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.io.Resource;

/**
 * {@code aries.seeder.*} settings.
 *
 * @param enabled          run the seeder on startup
 * @param usersCsv         CSV with columns
 *                         {@code username,password,firstName,lastName,email,authorities}
 * @param exitOnCompletion shut the application down once seeding is done
 */
@ConfigurationProperties("aries.seeder")
record SeederProperties(
        boolean enabled,
        @DefaultValue("classpath:seed/users.csv") Resource usersCsv,
        boolean exitOnCompletion) {
}
