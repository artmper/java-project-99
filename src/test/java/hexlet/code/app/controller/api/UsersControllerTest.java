package hexlet.code.app.controller.api;

import hexlet.code.app.dto.UserCreateDTO;
import hexlet.code.app.dto.UserDTO;
import hexlet.code.app.fixture.UserFixtures;
import hexlet.code.app.model.User;
import hexlet.code.app.repository.UserRepository;
import hexlet.code.app.util.FixtureUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UsersControllerTest {
    private static final String USERS = "/api/users";

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder encoder;

    private JwtRequestPostProcessor token;
    private User testUser;
    private String newEmail;

    private ObjectWriter body;

    @BeforeEach
    void setUp() {
        body = FixtureUtils.requestWriter(om);
        newEmail = FixtureUtils.email();
        testUser = userRepository.save(UserFixtures.newUser(encoder.encode("secret")));
        token = jwt().jwt(claims -> claims.subject(testUser.getId().toString()));
    }

    @AfterEach
    void tearDown() {
        userRepository.findById(testUser.getId()).ifPresent(userRepository::delete);
        userRepository.findByEmail(newEmail).ifPresent(userRepository::delete);
    }

    @Test
    void testCreate() throws Exception {
        var data = UserFixtures.create(newEmail);
        var request = post(USERS).with(token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(data));

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(newEmail))
                .andExpect(jsonPath("$.password").doesNotHaveJsonPath());

        var saved = userRepository.findByEmail(newEmail).orElseThrow();
        assertThat(saved.getFirstName()).isEqualTo(data.getFirstName());
        assertThat(saved.getLastName()).isEqualTo(data.getLastName());
        assertThat(encoder.matches(data.getPassword(), saved.getPassword())).isTrue();
    }

    @Test
    void testCreateWithOnlyRequiredFields() throws Exception {
        var request = post(USERS).with(token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(UserFixtures.required(newEmail, "abc")));

        mockMvc.perform(request).andExpect(status().isCreated());
        assertThat(userRepository.findByEmail(newEmail)).isPresent();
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
        var data = UserFixtures.rename();
        var request = put(USERS + "/{id}", testUser.getId()).with(token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(data));

        mockMvc.perform(request).andExpect(status().isOk());

        var saved = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(saved.getFirstName()).isEqualTo(data.getFirstName());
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
        assertInvalidCreate(UserFixtures.required("wrong-email", "abc"));
    }

    @Test
    void testCreateWithShortPassword() throws Exception {
        assertInvalidCreate(UserFixtures.required(newEmail, "ab"));
    }

    @Test
    void testCreateWithoutEmail() throws Exception {
        assertInvalidCreate(UserFixtures.required(null, "abc"));
    }

    @Test
    void testCreateWithoutPassword() throws Exception {
        assertInvalidCreate(UserFixtures.required(newEmail, null));
    }

    @Test
    void testUpdateWithInvalidEmail() throws Exception {
        var request = put(USERS + "/{id}", testUser.getId()).with(token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(UserFixtures.invalidEmailUpdate()));

        mockMvc.perform(request).andExpect(status().isBadRequest());

        var saved = userRepository.findById(testUser.getId()).orElseThrow();
        assertThat(saved.getEmail()).isEqualTo(testUser.getEmail());
    }

    @Test
    void testCreateWithDuplicateEmail() throws Exception {
        long before = userRepository.count();
        var data = UserFixtures.required(testUser.getEmail(), "abc");
        var request = post(USERS).with(token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(data));

        mockMvc.perform(request).andExpect(status().isConflict());
        assertThat(userRepository.count()).isEqualTo(before);
    }

    private void assertInvalidCreate(UserCreateDTO data) throws Exception {
        long countBefore = userRepository.count();

        var request = post(USERS).with(token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body.writeValueAsString(data));

        mockMvc.perform(request).andExpect(status().isBadRequest());
        assertThat(userRepository.count()).isEqualTo(countBefore);
    }
}
