package hexlet.code.app.component;

import hexlet.code.app.model.Label;
import hexlet.code.app.model.TaskStatus;
import hexlet.code.app.dto.UserCreateDTO;
import hexlet.code.app.repository.LabelRepository;
import hexlet.code.app.repository.TaskStatusRepository;
import hexlet.code.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import hexlet.code.app.service.UserService;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {
    @Autowired private UserRepository users;
    @Autowired private UserService userService;
    @Autowired private TaskStatusRepository statuses;
    @Autowired private LabelRepository labels;

    @Override
    public void run(ApplicationArguments args) {
        String email = "hexlet@example.com";
        if (users.findByEmail(email).isEmpty()) {
            var user = new UserCreateDTO();
            user.setEmail(email);
            user.setPassword("qwerty");
            userService.create(user);
        }

        addStatus("Draft", "draft");
        addStatus("ToReview", "to_review");
        addStatus("ToBeFixed", "to_be_fixed");
        addStatus("ToPublish", "to_publish");
        addStatus("Published", "published");
        addLabel("feature");
        addLabel("bug");
    }

    private void addStatus(String name, String slug) {
        if (statuses.findBySlug(slug).isEmpty() && !statuses.existsByName(name)) {
            var status = new TaskStatus();
            status.setName(name);
            status.setSlug(slug);
            statuses.save(status);
        }
    }

    private void addLabel(String name) {
        if (labels.findByName(name).isEmpty()) {
            var label = new Label();
            label.setName(name);
            labels.save(label);
        }
    }
}
