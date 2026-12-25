/**
 * Seeds initial data (currently users from a CSV file) into MongoDB.
 * <p>
 * Replaces the former standalone {@code seeder/} Spring Batch application. It
 * goes through the blog module's {@code user} named interface ({@code UserService}), so seeded users get
 * the same password encoding and document shape as users created via the API.
 * <p>
 * Off by default. Turn it on with the {@code seed} profile (seed, then exit) or
 * with {@code aries.seeder.enabled=true} (seed on startup, keep serving).
 */
@ApplicationModule(displayName = "Seeder", allowedDependencies = "blog :: user")
package com.lulski.aries.seeder;

import org.springframework.modulith.ApplicationModule;
