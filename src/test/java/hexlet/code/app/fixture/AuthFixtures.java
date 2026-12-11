package hexlet.code.app.fixture;

import hexlet.code.app.dto.AuthRequest;

public final class AuthFixtures {
    public static final String ADMIN_EMAIL = "hexlet@example.com";

    private AuthFixtures() {
    }

    public static AuthRequest login(String username, String password) {
        var data = new AuthRequest();
        data.setUsername(username);
        data.setPassword(password);
        return data;
    }
}
