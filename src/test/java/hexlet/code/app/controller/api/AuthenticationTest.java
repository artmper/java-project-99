package hexlet.code.app.controller.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import hexlet.code.app.dto.UserUpdateDTO;
import hexlet.code.app.fixture.AuthFixtures;
import hexlet.code.app.repository.UserRepository;
import hexlet.code.app.util.FixtureUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthenticationTest {
    @Autowired private MockMvc mvc;
    @Autowired private UserRepository users;
    @Autowired private ObjectMapper om;

    private Long adminId;
    private ObjectWriter body;

    @BeforeEach
    void setUp() {
        body = FixtureUtils.requestWriter(om);
        adminId = users.findByEmail(AuthFixtures.ADMIN_EMAIL).orElseThrow().getId();
    }

    @Test
    void testLogin() throws Exception {
        var request = post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(AuthFixtures.login(AuthFixtures.ADMIN_EMAIL, "qwerty")));

        var token = mvc.perform(request).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        mvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void testLoginWithInvalidPassword() throws Exception {
        mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(AuthFixtures.login(AuthFixtures.ADMIN_EMAIL, "incorrect"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testLoginWithUnknownEmail() throws Exception {
        mvc.perform(post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(AuthFixtures.login(FixtureUtils.email(), "qwerty"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testIndexWithoutToken() throws Exception {
        mvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "0")
    void testUpdateAnotherUser() throws Exception {
        mvc.perform(put("/api/users/{id}", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(new UserUpdateDTO())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "0")
    void testDeleteAnotherUser() throws Exception {
        mvc.perform(delete("/api/users/{id}", adminId))
                .andExpect(status().isForbidden());
    }

    @Test
    void testLoginWithInvalidEmailFormat() throws Exception {
        var request = post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(AuthFixtures.login("hello", "qwerty")));

        var result = mvc.perform(request)
                .andExpect(status().isUnauthorized())
                .andReturn();

        assertInstanceOf(MethodArgumentNotValidException.class, result.getResolvedException());
    }
}
