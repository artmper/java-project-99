package hexlet.code.app.mapper;

import hexlet.code.app.dto.TaskCreateDTO;
import hexlet.code.app.dto.TaskDTO;
import hexlet.code.app.dto.TaskUpdateDTO;
import hexlet.code.app.model.Label;
import hexlet.code.app.model.Task;
import hexlet.code.app.model.TaskStatus;
import hexlet.code.app.model.User;
import hexlet.code.app.repository.LabelRepository;
import hexlet.code.app.repository.TaskStatusRepository;
import hexlet.code.app.repository.UserRepository;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class TaskMapper {
    @Autowired private TaskStatusRepository statuses;
    @Autowired private UserRepository users;
    @Autowired private LabelRepository labels;

    public TaskDTO map(Task task) {
        var dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setTitle(task.getName());
        dto.setContent(task.getDescription());
        dto.setIndex(task.getIndex());
        dto.setStatus(task.getTaskStatus().getSlug());
        if (task.getAssignee() != null) {
            dto.setAssigneeId(task.getAssignee().getId());
        }
        dto.setCreatedAt(task.getCreatedAt());
        dto.setTaskLabelIds(task.getLabels().stream().map(Label::getId).collect(Collectors.toSet()));
        return dto;
    }

    public Task map(TaskCreateDTO dto) {
        var task = new Task();
        task.setName(dto.getTitle());
        task.setDescription(dto.getContent());
        task.setIndex(dto.getIndex());
        task.setTaskStatus(findStatus(dto.getStatus()));
        task.setAssignee(findUser(dto.getAssigneeId()));
        task.setLabels(findLabels(dto.getTaskLabelIds()));
        return task;
    }

    public void update(TaskUpdateDTO dto, Task task) {
        if (dto.getTitle() != null) {
            task.setName(dto.getTitle());
        }
        if (dto.getStatus() != null) {
            task.setTaskStatus(findStatus(dto.getStatus()));
        }
        if (dto.getContent().isPresent()) {
            task.setDescription(dto.getContent().get());
        }
        if (dto.getIndex().isPresent()) {
            task.setIndex(dto.getIndex().get());
        }
        if (dto.getAssigneeId().isPresent()) {
            task.setAssignee(findUser(dto.getAssigneeId().get()));
        }
        if (dto.getTaskLabelIds() != null) {
            task.setLabels(findLabels(dto.getTaskLabelIds()));
        }
    }

    private TaskStatus findStatus(String slug) {
        return statuses.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private User findUser(Long id) {
        if (id == null) {
            return null;
        }
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Set<Label> findLabels(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }
        var result = labels.findAllById(ids);
        if (result.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Label not found");
        }
        return new LinkedHashSet<>(result);
    }
}
