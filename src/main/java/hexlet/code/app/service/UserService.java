package hexlet.code.app.service;

import hexlet.code.app.dto.UserCreateDTO;
import hexlet.code.app.dto.UserDTO;
import hexlet.code.app.mapper.UserMapper;
import hexlet.code.app.model.User;
import hexlet.code.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    @Autowired private UserRepository repository;
    @Autowired private UserMapper mapper;
    @Autowired private PasswordEncoder encoder;

    public UserDTO create(UserCreateDTO data) {
        var user = mapper.map(data);
        user.setPassword(encoder.encode(data.getPassword()));
        return save(user);
    }

    public UserDTO save(User user) {
        try {
            return mapper.map(repository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user data");
        }
    }
}
