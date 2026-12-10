package hexlet.code.app.service;

import hexlet.code.app.dto.UserCreateDTO;
import hexlet.code.app.dto.UserDTO;
import hexlet.code.app.dto.UserUpdateDTO;
import hexlet.code.app.mapper.UserMapper;
import hexlet.code.app.model.User;
import hexlet.code.app.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired private UserRepository repository;
    @Autowired private UserMapper mapper;
    @Autowired private PasswordEncoder encoder;

    @Override
    public List<UserDTO> findAll() {
        return repository.findAll().stream()
                .map(mapper::map)
                .toList();
    }

    @Override
    public UserDTO findById(Long id) {
        return mapper.map(findUser(id));
    }

    @Override
    public UserDTO create(UserCreateDTO data) {
        var user = mapper.map(data);
        user.setPassword(encoder.encode(data.getPassword()));
        return save(user);
    }

    @Override
    public UserDTO update(Long id, UserUpdateDTO data) {
        var user = findUser(id);
        mapper.update(data, user);

        if (data.getPassword() != null) {
            user.setPassword(encoder.encode(data.getPassword()));
        }

        return save(user);
    }

    @Override
    public void delete(Long id) {
        var user = findUser(id);
        repository.delete(user);
    }

    private User findUser(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User with id " + id + " was not found"));
    }

    private UserDTO save(User user) {
        try {
            return mapper.map(repository.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user data", e);
        }
    }
}
