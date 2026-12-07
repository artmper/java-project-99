package hexlet.code.app.controller.api;

import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import hexlet.code.app.dto.UserDTO;
import hexlet.code.app.model.User;
import hexlet.code.app.repository.UserRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UsersControllerTest {
    private static final String USERS = "/api/users";
    private static final String NEW_EMAIL = "new-user@example.com";

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder encoder;

    private JwtRequestPostProcessor token;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setEmail("fixture@example.com");
        testUser.setFirstName("Anna");
        testUser.setLastName("Petrova");
        testUser.setPassword(encoder.encode("secret"));
        userRepository.save(testUser);
        token = jwt().jwt(claims -> claims.subject(testUser.getId().toString()));
    }

    @AfterEach
    void tearDown() {
        userRepository.findById(testUser.getId()).ifPresent(userRepository::delete);
        userRepository.findByEmail(NEW_EMAIL).ifPresent(userRepository::delete);
    }

    @Test
    void testCreate() throws Exception {
        var data = Map.of("email", NEW_EMAIL, "firstName", "Ivan",
                "lastName", "Petrov", "password", "secret123");

        var request = post(USERS).with(token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(data));

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(NEW_EMAIL))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());

        var saved = userRepository.findByEmail(NEW_EMAIL).orElseThrow();
        assertThat(saved.getFirstName()).isEqualTo("Ivan");
        assertThat(saved.getLastName()).isEqualTo("Petrov");
        assertThat(encoder.matches("secret123", saved.getPassword())).isTrue();
    }

    @Test
    void testCreateWithOnlyRequiredFields() throws Exception {
        var data = Map.of("email", NEW_EMAIL, "password", "abc");
        var request = post(USERS).with(token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(data));

        mockMvc.perform(request).andExpect(status().isCreated());
        assertThat(userRepository.findByEmail(NEW_EMAIL)).isPresent();
    }

    @Test
    void testIndex() throws Exception {
        var response = mockMvc.perform(get(USERS).with(token))
                .andExpect(status().isOk())
                .andReturn().getResponse();

        List<UserDTO> actual = om.readValue(response.getContentAsByteArray(), new TypeReference<>() {});
        var expectedIds = userRepository.findAll().stream().map(User::getId).toList();
        assertThat(actual).extracting(UserDTO::getId).containsExactlyInAnyOrderElementsOf(expectedIds);
    }

    @Test
    void testShow() throws Exception {
        mockMvc.perform(get(USERS + "/{id}", testUser.getId()).with(token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(testUser.getEmail()))
                .andExpect(jsonPath("$.firstName").value(testUser.getFirstName()))
                .andExpect(jsonPath("$.lastName").value(testUser.getLastName()))
                .andExpect(jsonPath("$.createdAt").isString())
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());
    }

    @Test
    void testUpdate() throws Exception {
        var data = Map.of("firstName", "Mike");
        var request = put(USERS + "/{id}", testUser.getId()).with(token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(data));

        mockMvc.perform(request).andExpect(status().isOk());

        var saved = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(saved.getFirstName()).isEqualTo("Mike");
        assertThat(saved.getLastName()).isEqualTo(testUser.getLastName());
        assertThat(saved.getEmail()).isEqualTo(testUser.getEmail());
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete(USERS + "/{id}", testUser.getId()).with(token))
                .andExpect(status().isNoContent());

        assertThat(userRepository.findById(testUser.getId())).isEmpty();
    }

    @Test
    void testCreateWithInvalidEmail() throws Exception {
        assertInvalidCreate(Map.of("email", "wrong-email", "password", "abc"));
    }

    @Test
    void testCreateWithShortPassword() throws Exception {
        assertInvalidCreate(Map.of("email", NEW_EMAIL, "password", "ab"));
    }

    @Test
    void testCreateWithoutEmail() throws Exception {
        assertInvalidCreate(Map.of("password", "abc"));
    }

    @Test
    void testCreateWithoutPassword() throws Exception {
        assertInvalidCreate(Map.of("email", NEW_EMAIL));
    }

    @Test
    void testUpdateWithInvalidEmail() throws Exception {
        var data = Map.of("email", "wrong-email");
        var request = put(USERS + "/{id}", testUser.getId()).with(token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(data));

        mockMvc.perform(request).andExpect(status().isBadRequest());

        var saved = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(saved.getEmail()).isEqualTo(testUser.getEmail());
    }

    @Test
    void testCreateWithDuplicateEmail() throws Exception {
        assertInvalidCreate(Map.of("email", testUser.getEmail(), "password", "abc"));
    }

    private void assertInvalidCreate(Map<String, String> data) throws Exception {
        long countBefore = userRepository.count();
        var request = post(USERS).with(token).contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(data));

        mockMvc.perform(request).andExpect(status().isBadRequest());
        assertThat(userRepository.count()).isEqualTo(countBefore);
    }
}
