package hexlet.code.app.service;

import hexlet.code.app.dto.TaskCreateDTO;
import hexlet.code.app.dto.TaskDTO;
import hexlet.code.app.dto.TaskParamsDTO;
import hexlet.code.app.dto.TaskUpdateDTO;
import hexlet.code.app.mapper.TaskMapper;
import hexlet.code.app.model.Task;
import hexlet.code.app.repository.TaskRepository;
import hexlet.code.app.specification.TaskSpecification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {
    @Autowired private TaskRepository repository;
    @Autowired private TaskMapper mapper;
    @Autowired private TaskSpecification specification;

    @Override
    public List<TaskDTO> findAll(TaskParamsDTO params) {
        var filter = specification.build(params);
        var tasks = repository.findAll(filter);
        return tasks.stream().map(mapper::map).toList();
    }

    @Override
    public TaskDTO findById(Long id) {
        return mapper.map(findTask(id));
    }

    @Override
    public TaskDTO create(TaskCreateDTO data) {
        var task = mapper.map(data);
        return mapper.map(repository.save(task));
    }

    @Override
    public TaskDTO update(Long id, TaskUpdateDTO data) {
        var task = findTask(id);
        mapper.update(data, task);
        return mapper.map(repository.save(task));
    }

    @Override
    public void delete(Long id) {
        var task = findTask(id);
        repository.delete(task);
    }

    private Task findTask(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task with id " + id + " was not found"));
    }
}
