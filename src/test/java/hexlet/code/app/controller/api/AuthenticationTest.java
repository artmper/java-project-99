package hexlet.code.app.controller.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;

import hexlet.code.app.repository.UserRepository;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthenticationTest {
    @Autowired private MockMvc mvc;
    @Autowired private UserRepository users;
    private Long adminId;

    @BeforeEach
    void setUp() {
        adminId = users.findByEmail("hexlet@example.com").orElseThrow().getId();
    }

    @Test
    void testLogin() throws Exception {
        var request = post("/api/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"hexlet@example.com","password":"qwerty"}
                    """);
        var token = mvc.perform(request).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void testLoginWithInvalidPassword() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"hexlet@example.com","password":"incorrect"}
                    """)).andExpect(status().isUnauthorized());
    }

    @Test
    void testLoginWithUnknownEmail() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"missing@example.com","password":"qwerty"}
                    """)).andExpect(status().isUnauthorized());
    }

    @Test
    void testIndexWithoutToken() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "0")
    void testUpdateAnotherUser() throws Exception {
        mvc.perform(put("/api/users/{id}", adminId).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "0")
    void testDeleteAnotherUser() throws Exception {
        mvc.perform(delete("/api/users/{id}", adminId)).andExpect(status().isForbidden());
    }

    @Test
    void testLoginWithInvalidEmailFormat() throws Exception {
        var request = post("/api/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"hello","password":"qwerty"}
                    """);

        var result = mvc.perform(request)
                .andExpect(status().isUnauthorized())
                .andReturn();

        assertInstanceOf(MethodArgumentNotValidException.class, result.getResolvedException());
    }
}
