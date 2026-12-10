package hexlet.code.app.service;

import hexlet.code.app.dto.LabelCreateDTO;
import hexlet.code.app.dto.LabelDTO;
import hexlet.code.app.dto.LabelUpdateDTO;

import java.util.List;

public interface LabelService {
    List<LabelDTO> findAll();

    LabelDTO findById(Long id);

    LabelDTO create(LabelCreateDTO data);

    LabelDTO update(Long id, LabelUpdateDTO data);

    void delete(Long id);
}
