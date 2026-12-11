package hexlet.code.app.controller.api;

import hexlet.code.app.fixture.TaskFixtures;
import hexlet.code.app.fixture.UserFixtures;
import hexlet.code.app.model.Task;
import hexlet.code.app.repository.TaskRepository;
import hexlet.code.app.repository.TaskStatusRepository;
import hexlet.code.app.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import hexlet.code.app.util.FixtureUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser
class TasksControllerTest {
    private static final String URL = "/api/tasks";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper om;
    @Autowired private TaskRepository repository;
    @Autowired private TaskStatusRepository statuses;
    @Autowired private UserRepository users;
    @Autowired private PasswordEncoder encoder;

    private Task fixture;
    private Long createdId;
    private ObjectWriter body;

    @BeforeEach
    void setUp() {
        body = FixtureUtils.requestWriter(om);
        var draft = statuses.findBySlug("draft").orElseThrow();
        fixture = repository.save(TaskFixtures.newTask("Fixture", draft));
    }

    @AfterEach
    void tearDown() {
        repository.deleteById(fixture.getId());
        if (createdId != null) {
            repository.deleteById(createdId);
        }
    }

    @Test
    void testCreate() throws Exception {
        var data = TaskFixtures.create();
        var request = post(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(data));

        var response = mvc.perform(request)
                .andExpect(status().isCreated())
                .andReturn().getResponse();

        createdId = om.readTree(response.getContentAsByteArray()).get("id").asLong();
        var saved = repository.findById(createdId).orElseThrow();
        assertThat(saved.getName()).isEqualTo(data.getTitle());
    }

    @Test
    void testIndex() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(fixture.getId().intValue())));
    }

    @Test
    void testShow() throws Exception {
        mvc.perform(get(URL + "/{id}", fixture.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fixture"))
                .andExpect(jsonPath("$.createdAt").isString());
    }

    @Test
    void testUpdate() throws Exception {
        var data = TaskFixtures.rename();
        var request = put(URL + "/{id}", fixture.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(data));

        mvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(data.getTitle()));

        var saved = repository.findById(fixture.getId()).orElseThrow();
        assertThat(saved.getName()).isEqualTo(data.getTitle());
    }

    @Test
    void testDelete() throws Exception {
        mvc.perform(delete(URL + "/{id}", fixture.getId()))
                .andExpect(status().isNoContent());

        assertThat(repository.existsById(fixture.getId())).isFalse();
    }

    @Test
    void testCreateWithInvalidData() throws Exception {
        long before = repository.count();

        mvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.writeValueAsString(TaskFixtures.withoutStatus())))
                .andExpect(status().isBadRequest());

        assertThat(repository.count()).isEqualTo(before);
    }

    @Test
    void testDeleteStatusInUse() throws Exception {
        mvc.perform(delete("/api/task_statuses/{id}", fixture.getTaskStatus().getId()))
                .andExpect(status().isConflict());
    }

    @Test
    void testDeleteAssigneeInUse() throws Exception {
        var user = users.save(UserFixtures.newUser(encoder.encode("secret")));

        try {
            fixture.setAssignee(user);
            repository.save(fixture);

            mvc.perform(delete("/api/users/{id}", user.getId())
                            .with(jwt().jwt(claims -> claims.subject(user.getId().toString()))))
                    .andExpect(status().isConflict());
        } finally {
            fixture.setAssignee(null);
            repository.save(fixture);
            users.delete(user);
        }
    }
}
