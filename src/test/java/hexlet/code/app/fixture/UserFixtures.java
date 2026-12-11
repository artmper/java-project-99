package hexlet.code.app.fixture;

import hexlet.code.app.dto.UserCreateDTO;
import hexlet.code.app.dto.UserUpdateDTO;
import hexlet.code.app.model.User;
import hexlet.code.app.util.FixtureUtils;

public final class UserFixtures {
    private UserFixtures() {
    }

    public static UserCreateDTO required(String email, String password) {
        var data = new UserCreateDTO();
        data.setEmail(email);
        data.setPassword(password);
        return data;
    }

    public static UserCreateDTO create(String email) {
        var data = required(email, "secret123");
        data.setFirstName("Ivan");
        data.setLastName("Petrov");
        return data;
    }

    public static UserUpdateDTO rename() {
        var data = new UserUpdateDTO();
        data.setFirstName("Mike");
        return data;
    }

    public static UserUpdateDTO invalidEmailUpdate() {
        var data = new UserUpdateDTO();
        data.setEmail("wrong-email");
        return data;
    }

    public static User newUser(String encodedPassword) {
        var user = new User();
        user.setEmail(FixtureUtils.email());
        user.setFirstName("Anna");
        user.setLastName("Petrova");
        user.setPassword(encodedPassword);
        return user;
    }
}
