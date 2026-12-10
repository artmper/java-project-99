package hexlet.code.app.fixture;

import hexlet.code.app.model.User;
import java.util.Map;

public final class UserFixtures {

    public static final String NEW_EMAIL = "new-user@example.com";

    public static final Map<String, String> CREATE_USER = Map.of(
            "email", NEW_EMAIL,
            "firstName", "Ivan",
            "lastName", "Petrov",
            "password", "secret123"
    );

    public static final Map<String, String> REQUIRED_FIELDS =
            Map.of("email", NEW_EMAIL, "password", "abc");

    public static final Map<String, String> UPDATE_FIRST_NAME =
            Map.of("firstName", "Mike");

    public static final Map<String, String> WRONG_EMAIL =
            Map.of("email", "wrong-email", "password", "abc");

    public static final Map<String, String> SHORT_PASSWORD =
            Map.of("email", NEW_EMAIL, "password", "ab");

    public static final Map<String, String> MISSING_EMAIL =
            Map.of("password", "abc");

    public static final Map<String, String> MISSING_PASSWORD =
            Map.of("email", NEW_EMAIL);

    public static final Map<String, String> INVALID_EMAIL_UPDATE =
            Map.of("email", "wrong-email");

    public static Map<String, String> duplicateEmail(String email) {
        return Map.of("email", email, "password", "abc");
    }

    public static User newUser(String encodedPassword) {
        var user = new User();
        user.setEmail("fixture@example.com");
        user.setFirstName("Anna");
        user.setLastName("Petrova");
        user.setPassword(encodedPassword);
        return user;
    }

    private UserFixtures() {
    }
}