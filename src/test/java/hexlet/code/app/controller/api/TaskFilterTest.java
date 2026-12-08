package hexlet.code.app.controller.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;

import hexlet.code.app.model.Label;
import hexlet.code.app.model.Task;
import hexlet.code.app.model.User;
import hexlet.code.app.repository.LabelRepository;
import hexlet.code.app.repository.TaskRepository;
import hexlet.code.app.repository.TaskStatusRepository;
import hexlet.code.app.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser
class TaskFilterTest {
    @Autowired private MockMvc mvc;
    @Autowired private TaskRepository tasks;
    @Autowired private TaskStatusRepository statuses;
    @Autowired private UserRepository users;
    @Autowired private LabelRepository labels;
    private User user;
    private Label label;
    private Task first;
    private Task second;

    @BeforeEach
    void setUp() {
        user = users.findByEmail("hexlet@example.com").orElseThrow();
        label = labels.findByName("feature").orElseThrow();
        first = new Task();
        first.setName("Build a form");
        first.setTaskStatus(statuses.findBySlug("draft").orElseThrow());
        first.setAssignee(user);
        first.getLabels().add(label);
        tasks.save(first);
        second = new Task();
        second.setName("Review code");
        second.setTaskStatus(statuses.findBySlug("published").orElseThrow());
        tasks.save(second);
    }

    @AfterEach
    void tearDown() {
        tasks.deleteById(first.getId());
        tasks.deleteById(second.getId());
    }

    private void assertOnlyFirst(MockHttpServletRequestBuilder request) throws Exception {
        mvc.perform(request).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", containsInAnyOrder(first.getId().intValue())));
    }

    @Test
    void testFilterByTitle() throws Exception {
        assertOnlyFirst(get("/api/tasks").param("titleCont", "UILD"));
    }

    @Test
    void testFilterByStatus() throws Exception {
        assertOnlyFirst(get("/api/tasks").param("status", "draft"));
    }

    @Test
    void testFilterByAssignee() throws Exception {
        assertOnlyFirst(get("/api/tasks").param("assigneeId", user.getId().toString()));
    }

    @Test
    void testFilterByLabel() throws Exception {
        assertOnlyFirst(get("/api/tasks").param("labelId", label.getId().toString()));
    }

    @Test
    void testCombinedFilters() throws Exception {
        var request = get("/api/tasks").param("titleCont", "build").param("status", "draft")
                .param("assigneeId", user.getId().toString()).param("labelId", label.getId().toString());
        assertOnlyFirst(request);
    }

    @Test
    void testFiltersMustMatchSameTask() throws Exception {
        mvc.perform(get("/api/tasks").param("titleCont", "build").param("status", "published"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }
}
