package hexlet.code.app.fixture;

public final class AuthFixtures {

    public static final String VALID_LOGIN = """
            {"username":"hexlet@example.com","password":"qwerty"}
            """;

    public static final String WRONG_PASSWORD = """
            {"username":"hexlet@example.com","password":"incorrect"}
            """;

    public static final String UNKNOWN_USER = """
            {"username":"missing@example.com","password":"qwerty"}
            """;

    public static final String INVALID_EMAIL = """
            {"username":"hello","password":"qwerty"}
            """;

    public static final String EMPTY_UPDATE = "{}";

    private AuthFixtures() {
    }
}