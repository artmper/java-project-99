package hexlet.code.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import hexlet.code.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTest {
    @Autowired private MockMvc mvc;

    @Autowired private UserRepository users;

    @Test
    void userCrud() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {"email":"student@example.com","password":"abc"}
                    """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.password").doesNotExist());

        var id = users.findByEmail("student@example.com").orElseThrow().getId();
        mvc.perform(get("/api/users")).andExpect(status().isOk());
        mvc.perform(get("/api/users/{id}", id)).andExpect(jsonPath("$.email")
                .value("student@example.com"));

        mvc.perform(put("/api/users/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Anna\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Anna"));

        mvc.perform(delete("/api/users/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/users/{id}", id)).andExpect(status().isNotFound());
    }
}

