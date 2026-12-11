package hexlet.code.app.fixture;

import hexlet.code.app.dto.TaskStatusCreateDTO;
import hexlet.code.app.dto.TaskStatusUpdateDTO;
import hexlet.code.app.model.TaskStatus;
import hexlet.code.app.util.FixtureUtils;

public final class StatusFixtures {
    private StatusFixtures() {
    }

    public static TaskStatusCreateDTO create() {
        var data = new TaskStatusCreateDTO();
        data.setName(FixtureUtils.unique("status"));
        data.setSlug(FixtureUtils.unique("slug"));
        return data;
    }

    public static TaskStatusCreateDTO withoutSlug() {
        var data = create();
        data.setSlug(null);
        return data;
    }

    public static TaskStatusUpdateDTO rename() {
        var data = new TaskStatusUpdateDTO();
        data.setName(FixtureUtils.unique("updated-status"));
        return data;
    }

    public static TaskStatus newStatus() {
        var data = create();
        var status = new TaskStatus();
        status.setName(data.getName());
        status.setSlug(data.getSlug());
        return status;
    }
}
