package hexlet.code.app.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import net.datafaker.Faker;

public final class FixtureUtils {
    private static final Faker FAKER = new Faker();

    private FixtureUtils() {
    }

    public static String unique(String prefix) {
        return prefix + "-" + FAKER.internet().uuidv4();
    }

    public static String email() {
        return unique("user") + "@example.com";
    }

    public static ObjectWriter requestWriter(ObjectMapper mapper) {
        return mapper.copy()
                .setSerializationInclusion(JsonInclude.Include.NON_NULL)
                .writer();
    }
}