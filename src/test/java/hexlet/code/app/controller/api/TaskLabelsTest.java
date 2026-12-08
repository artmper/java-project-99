package hexlet.code.app.controller.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import hexlet.code.app.model.Label;
import hexlet.code.app.model.Task;
import hexlet.code.app.repository.LabelRepository;
import hexlet.code.app.repository.TaskRepository;
import hexlet.code.app.repository.TaskStatusRepository;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser
class TaskLabelsTest {
    @Autowired private MockMvc mvc;
    @Autowired private TaskRepository tasks;
    @Autowired private TaskStatusRepository statuses;
    @Autowired private LabelRepository labels;
    @Autowired private ObjectMapper json;
    private Long createdTaskId;
    private Task task;
    private Label label;

    @BeforeEach
    void setUp() {
        label = new Label();
        label.setName("temporary label");
        labels.save(label);
        task = new Task();
        task.setName("Fix bug");
        task.setTaskStatus(statuses.findBySlug("draft").orElseThrow());
        task.getLabels().add(label);
        tasks.save(task);
    }

    @AfterEach
    void tearDown() {
        if (createdTaskId != null) {
            tasks.deleteById(createdTaskId);
        }
        tasks.deleteById(task.getId());
        labels.deleteById(label.getId());
    }

    @Test
    void testCreateWithLabels() throws Exception {
        var request = post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"title":"New task","status":"draft","taskLabelIds":[%d]}
                    """.formatted(label.getId()));
        var response = mvc.perform(request).andExpect(status().isCreated())
                .andReturn().getResponse();
        createdTaskId = json.readTree(response.getContentAsByteArray()).get("id").asLong();
        mvc.perform(get("/api/tasks/{id}", createdTaskId))
                .andExpect(jsonPath("$.taskLabelIds[0]").value(label.getId()));
    }

    @Test
    void testRemoveLabel() throws Exception {
        mvc.perform(delete("/api/labels/{id}", label.getId())).andExpect(status().isConflict());
    }

    @Test
    void testRemoveLabelFromTask() throws Exception {
        mvc.perform(get("/api/tasks/{id}", task.getId()))
                .andExpect(jsonPath("$.taskLabelIds[0]").value(label.getId()));
        mvc.perform(put("/api/tasks/{id}", task.getId()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"taskLabelIds\":[]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.taskLabelIds").isEmpty());
        mvc.perform(delete("/api/labels/{id}", label.getId())).andExpect(status().isNoContent());
    }
}
