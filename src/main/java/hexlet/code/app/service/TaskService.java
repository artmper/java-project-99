package hexlet.code.app.service;

import hexlet.code.app.dto.TaskCreateDTO;
import hexlet.code.app.dto.TaskDTO;
import hexlet.code.app.dto.TaskParamsDTO;
import hexlet.code.app.dto.TaskUpdateDTO;

import java.util.List;

public interface TaskService {
    List<TaskDTO> findAll(TaskParamsDTO params);

    TaskDTO findById(Long id);

    TaskDTO create(TaskCreateDTO data);

    TaskDTO update(Long id, TaskUpdateDTO data);

    void delete(Long id);
}
