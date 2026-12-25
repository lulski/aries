package com.lulski.aries.seeder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;

import com.lulski.aries.blog.user.UserService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Inserts users from a CSV file through {@link UserService}. Users whose
 * username already exists are skipped, so running it twice is safe.
 */
class UserSeeder {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserSeeder.class);

    private final UserService userService;

    UserSeeder(UserService userService) {
        this.userService = userService;
    }

    Mono<SeedResult> seed(Resource usersCsv) {
        return Flux.defer(() -> Flux.fromIterable(UserCsvParser.parse(usersCsv)))
                .concatMap(dto -> userService.existsByUsername(dto.username())
                        .flatMap(exists -> {
                            if (exists) {
                                LOGGER.info("skipping existing user: {}", dto.username());
                                return Mono.just(Boolean.FALSE);
                            }
                            return userService.insertNew(dto)
                                    .doOnNext(user -> LOGGER.info("seeded user: {}, {}",
                                            user.getUsername(), user.getAuthoritiesNames()))
                                    .thenReturn(Boolean.TRUE);
                        }))
                .reduce(SeedResult.EMPTY, SeedResult::add);
    }

    record SeedResult(int inserted, int skipped) {
        static final SeedResult EMPTY = new SeedResult(0, 0);

        SeedResult add(boolean wasInserted) {
            return wasInserted
                    ? new SeedResult(inserted + 1, skipped)
                    : new SeedResult(inserted, skipped + 1);
        }
    }
}
