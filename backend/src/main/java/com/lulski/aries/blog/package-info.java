/**
 * The main Aries backend (blog): blog posts, users, authentication and security,
 * image uploads to S3, and the shared DTOs, exceptions, filters and Mongo
 * configuration they use.
 * <p>
 * Its sub-packages are internal to this module. The only part other modules
 * may use is the {@code user} named interface (see
 * {@link com.lulski.aries.blog.user}), which the seeder needs to create users.
 */
@ApplicationModule(displayName = "Blog")
package com.lulski.aries.blog;

import org.springframework.modulith.ApplicationModule;
