package hexlet.code.app.service;

import hexlet.code.app.dto.UserCreateDTO;
import hexlet.code.app.dto.UserDTO;
import hexlet.code.app.mapper.UserMapper;
import hexlet.code.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired private UserRepository repository;
    @Autowired private UserMapper mapper;
    @Autowired private PasswordEncoder encoder;

    public UserDTO create(UserCreateDTO data) {
        var user = mapper.map(data);
        user.setPassword(encoder.encode(data.getPassword()));
        return mapper.map(repository.save(user));
    }
}