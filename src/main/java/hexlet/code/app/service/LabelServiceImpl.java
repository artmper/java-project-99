package hexlet.code.app.service;

import hexlet.code.app.dto.LabelCreateDTO;
import hexlet.code.app.dto.LabelDTO;
import hexlet.code.app.dto.LabelUpdateDTO;
import hexlet.code.app.mapper.LabelMapper;
import hexlet.code.app.model.Label;
import hexlet.code.app.repository.LabelRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LabelServiceImpl implements LabelService {
    @Autowired private LabelRepository repository;
    @Autowired private LabelMapper mapper;

    @Override
    public List<LabelDTO> findAll() {
        return repository.findAll().stream()
                .map(mapper::map)
                .toList();
    }

    @Override
    public LabelDTO findById(Long id) {
        return mapper.map(findLabel(id));
    }

    @Override
    public LabelDTO create(LabelCreateDTO data) {
        var label = mapper.map(data);
        return mapper.map(repository.save(label));
    }

    @Override
    public LabelDTO update(Long id, LabelUpdateDTO data) {
        var label = findLabel(id);
        mapper.update(data, label);
        return mapper.map(repository.save(label));
    }

    @Override
    public void delete(Long id) {
        var label = findLabel(id);
        repository.delete(label);
    }

    private Label findLabel(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Label with id = " + id + " was not found"));
    }
}
