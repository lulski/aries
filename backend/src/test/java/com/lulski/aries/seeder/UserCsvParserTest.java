package com.lulski.aries.seeder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

import com.lulski.aries.blog.user.UserRequestDto;

class UserCsvParserTest {

    @Test
    void parsesQuotedAuthorities() {
        var csv = csv("""
                # comment
                system,system123,Son,Goku,sgoku@dbz.com,"ADMIN,USER"

                vegeta,pw,Vegeta,Prince,v@dbz.com,USER
                """);

        List<UserRequestDto> users = UserCsvParser.parse(csv);

        assertThat(users).hasSize(2);
        UserRequestDto goku = users.get(0);
        assertThat(goku.username()).isEqualTo("system");
        assertThat(goku.password()).isEqualTo("system123");
        assertThat(goku.firstname()).isEqualTo("Son");
        assertThat(goku.lastname()).isEqualTo("Goku");
        assertThat(goku.email()).isEqualTo("sgoku@dbz.com");
        assertThat(goku.authorities()).containsExactly("ADMIN", "USER");
        assertThat(users.get(1).authorities()).containsExactly("USER");
    }

    @Test
    void handlesEscapedQuotes() {
        assertThat(UserCsvParser.splitLine("a,\"b \"\"c\"\"\",d"))
                .containsExactly("a", "b \"c\"", "d");
    }

    @Test
    void rejectsWrongColumnCount() {
        assertThatThrownBy(() -> UserCsvParser.parse(csv("only,three,columns")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("line 1");
    }

    @Test
    void bundledSeedFileIsValid() {
        assertThat(UserCsvParser.parse(new ClassPathResource("seed/users.csv"))).isNotEmpty();
    }

    private static ByteArrayResource csv(String content) {
        return new ByteArrayResource(content.getBytes(StandardCharsets.UTF_8));
    }
}
