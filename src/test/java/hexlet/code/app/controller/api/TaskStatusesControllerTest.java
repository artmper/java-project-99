package hexlet.code.app.controller.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import hexlet.code.app.model.TaskStatus;
import hexlet.code.app.repository.TaskStatusRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser
class TaskStatusesControllerTest {
    private static final String URL = "/api/task_statuses";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private TaskStatusRepository repository;

    private TaskStatus fixture;
    private Long createdId;

    @BeforeEach
    void setUp() {
        fixture = new TaskStatus();
        fixture.setName("Fixture");
        fixture.setSlug("fixture-status");
        repository.save(fixture);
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
        var response = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"New item","slug":"new-item"}
                    """))
                .andExpect(status().isCreated())
                .andReturn().getResponse();

        createdId = json.readTree(response.getContentAsByteArray()).get("id").asLong();
        var saved = repository.findById(createdId).orElseThrow();
        assertThat(saved.getName()).isEqualTo("New item");
    }

    @Test
    void testIndex() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(fixture.getId().intValue())));
    }

    @Test
    void testShow() throws Exception {
        mvc.perform(get(URL + "/{id}", fixture.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Fixture"))
                .andExpect(jsonPath("$.createdAt").isString());
    }

    @Test
    void testUpdate() throws Exception {
        mvc.perform(put(URL + "/{id}", fixture.getId()).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Changed"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Changed"));
        assertThat(repository.findById(fixture.getId()).orElseThrow().getName()).isEqualTo("Changed");
    }

    @Test
    void testDelete() throws Exception {
        mvc.perform(delete(URL + "/{id}", fixture.getId())).andExpect(status().isNoContent());
        assertThat(repository.existsById(fixture.getId())).isFalse();
    }

    @Test
    void testCreateWithInvalidData() throws Exception {
        long before = repository.count();
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Missing slug"}
                    """)).andExpect(status().isBadRequest());
        assertThat(repository.count()).isEqualTo(before);
    }
}
