package hexlet.code.app.component;

import hexlet.code.app.dto.UserCreateDTO;
import hexlet.code.app.repository.UserRepository;
import hexlet.code.app.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {
    @Autowired private UserRepository users;
    @Autowired private UserService userService;
    @Autowired private PasswordEncoder encoder;

    @Override
    public void run(ApplicationArguments args) {
        String email = "hexlet@example.com";

        if (users.findByEmail(email).isEmpty()) {
            var data = new UserCreateDTO();
            data.setEmail(email);
            data.setPassword("qwerty");
            userService.create(data);
        }
    }
}
