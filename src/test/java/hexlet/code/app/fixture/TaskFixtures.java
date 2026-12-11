package hexlet.code.app.fixture;

import hexlet.code.app.dto.TaskCreateDTO;
import hexlet.code.app.dto.TaskUpdateDTO;
import hexlet.code.app.model.Task;
import hexlet.code.app.model.TaskStatus;
import java.util.Set;

public final class TaskFixtures {
    private TaskFixtures() {
    }

    public static TaskCreateDTO create() {
        var data = new TaskCreateDTO();
        data.setTitle("New item");
        data.setStatus("draft");
        return data;
    }

    public static TaskCreateDTO withoutStatus() {
        var data = create();
        data.setStatus(null);
        return data;
    }

    public static TaskCreateDTO createWithLabel(Long labelId) {
        var data = create();
        data.setTaskLabelIds(Set.of(labelId));
        return data;
    }

    public static TaskUpdateDTO rename() {
        var data = new TaskUpdateDTO();
        data.setTitle("Changed");
        return data;
    }

    public static TaskUpdateDTO removeLabels() {
        var data = new TaskUpdateDTO();
        data.setTaskLabelIds(Set.of());
        return data;
    }

    public static Task newTask(String title, TaskStatus status) {
        var task = new Task();
        task.setName(title);
        task.setTaskStatus(status);
        return task;
    }
}
