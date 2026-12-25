package com.lulski.aries.seeder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;

import com.lulski.aries.blog.user.UserRequestDto;

/**
 * Reads seed users from CSV into the user module's {@link UserRequestDto}.
 * <p>
 * One user per line, no header:
 * {@code username,password,firstName,lastName,email,authorities}. Fields
 * containing commas are double-quoted, e.g. {@code "ADMIN,USER"}. Blank lines
 * and lines starting with {@code #} are ignored.
 */
final class UserCsvParser {

    private static final int COLUMNS = 6;

    private UserCsvParser() {
    }

    static List<UserRequestDto> parse(Resource resource) {
        try (var reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            List<UserRequestDto> users = new ArrayList<>();
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                List<String> cols = splitLine(line);
                if (cols.size() != COLUMNS) {
                    throw new IllegalArgumentException(String.format(
                            "%s line %d: expected %d columns but found %d",
                            resource.getDescription(), lineNumber, COLUMNS, cols.size()));
                }
                users.add(new UserRequestDto(
                        cols.get(0),
                        cols.get(1),
                        authorities(cols.get(5)),
                        cols.get(2),
                        cols.get(3),
                        cols.get(4)));
            }
            return users;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resource.getDescription(), e);
        }
    }

    /** Splits one CSV line on commas, honouring double quotes ("" is a literal quote). */
    static List<String> splitLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static Set<String> authorities(String field) {
        return Arrays.stream(field.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
