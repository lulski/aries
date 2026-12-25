package com.lulski.aries.seeder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.ByteArrayResource;

import com.lulski.aries.blog.user.User;
import com.lulski.aries.blog.user.UserRequestDto;
import com.lulski.aries.blog.user.UserService;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class UserSeederTest {

    private final UserService userService = mock(UserService.class);
    private final UserSeeder seeder = new UserSeeder(userService);

    @Test
    void insertsNewUsersAndSkipsExistingOnes() {
        when(userService.existsByUsername("goku")).thenReturn(Mono.just(false));
        when(userService.existsByUsername("vegeta")).thenReturn(Mono.just(true));
        when(userService.insertNew(any())).thenAnswer(inv -> {
            UserRequestDto dto = inv.getArgument(0);
            return Mono.just(new User.UserBuilder()
                    .username(dto.username())
                    .authorities(dto.authorities())
                    .build());
        });

        var csv = new ByteArrayResource("""
                goku,pw1,Son,Goku,g@dbz.com,"ADMIN,USER"
                vegeta,pw2,Vegeta,Prince,v@dbz.com,USER
                """.getBytes(StandardCharsets.UTF_8));

        StepVerifier.create(seeder.seed(csv))
                .expectNext(new UserSeeder.SeedResult(1, 1))
                .verifyComplete();

        ArgumentCaptor<UserRequestDto> inserted = ArgumentCaptor.forClass(UserRequestDto.class);
        verify(userService).insertNew(inserted.capture());
        // the raw password is handed to UserService, which owns encoding
        assertThat(inserted.getValue().username()).isEqualTo("goku");
        assertThat(inserted.getValue().password()).isEqualTo("pw1");
    }

    @Test
    void emptyFileInsertsNothing() {
        StepVerifier.create(seeder.seed(new ByteArrayResource(new byte[0])))
                .expectNext(UserSeeder.SeedResult.EMPTY)
                .verifyComplete();
        verify(userService, never()).insertNew(any());
    }
}
