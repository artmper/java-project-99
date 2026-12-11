package hexlet.code.app.service;

import hexlet.code.app.dto.TaskCreateDTO;
import hexlet.code.app.dto.TaskDTO;
import hexlet.code.app.dto.TaskParamsDTO;
import hexlet.code.app.dto.TaskUpdateDTO;
import hexlet.code.app.mapper.TaskMapper;
import hexlet.code.app.model.Label;
import hexlet.code.app.model.Task;
import hexlet.code.app.model.TaskStatus;
import hexlet.code.app.model.User;
import hexlet.code.app.repository.LabelRepository;
import hexlet.code.app.repository.TaskRepository;
import hexlet.code.app.repository.TaskStatusRepository;
import hexlet.code.app.repository.UserRepository;
import hexlet.code.app.specification.TaskSpecification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

@Service
public class TaskServiceImpl implements TaskService {
    @Autowired private TaskRepository repository;
    @Autowired private TaskMapper mapper;
    @Autowired private TaskSpecification specification;
    @Autowired private TaskStatusRepository statuses;
    @Autowired private UserRepository users;
    @Autowired private LabelRepository labels;

    @Override
    public List<TaskDTO> findAll(TaskParamsDTO params) {
        var tasks = repository.findAll(specification.build(params));
        return tasks.stream().map(mapper::map).toList();
    }

    @Override
    public TaskDTO findById(Long id) {
        return mapper.map(findTask(id));
    }

    @Override
    public TaskDTO create(TaskCreateDTO data) {
        var task = mapper.map(data);

        task.setTaskStatus(findStatus(data.getStatus()));
        task.setAssignee(findUser(data.getAssigneeId()));
        task.setLabels(findLabels(data.getTaskLabelIds()));

        return mapper.map(repository.save(task));
    }

    @Override
    public TaskDTO update(Long id, TaskUpdateDTO data) {
        var task = findTask(id);
        mapper.update(data, task);

        if (data.getStatus() != null) {
            task.setTaskStatus(findStatus(data.getStatus()));
        }
        if (data.getAssigneeId().isPresent()) {
            task.setAssignee(findUser(data.getAssigneeId().get()));
        }
        if (data.getTaskLabelIds() != null) {
            task.setLabels(findLabels(data.getTaskLabelIds()));
        }

        return mapper.map(repository.save(task));
    }

    @Override
    public void delete(Long id) {
        repository.delete(findTask(id));
    }

    private Task findTask(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task with id " + id + " was not found"));
    }

    private TaskStatus findStatus(String slug) {
        return statuses.findBySlug(slug).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Task status was not found"));
    }

    private User findUser(Long id) {
        if (id == null) {
            return null;
        }
        return users.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignee was not found"));
    }

    private Set<Label> findLabels(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }

        var found = labels.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Label not found");
        }
        return new LinkedHashSet<>(found);
    }
}