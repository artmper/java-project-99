package hexlet.code.app.component;

import hexlet.code.app.model.User;
import hexlet.code.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder encoder;

    @Override
    public void run(ApplicationArguments args) {
        String email = "hexlet@example.com";
        if (users.findByEmail(email).isEmpty()) {
            var user = new User();
            user.setEmail(email);
            user.setPassword(encoder.encode("qwerty"));
            users.save(user);
        }
    }
}
