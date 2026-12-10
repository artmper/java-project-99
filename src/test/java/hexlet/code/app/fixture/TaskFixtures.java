package hexlet.code.app.fixture;

import hexlet.code.app.model.Task;
import hexlet.code.app.model.TaskStatus;
import hexlet.code.app.model.User;

public final class TaskFixtures {

    public static final String CREATE_TASK = """
            {"title":"New item","status":"draft"}
            """;

    public static final String UPDATE_TASK_TITLE = """
            {"title":"Changed"}
            """;

    public static final String CREATE_TASK_WITHOUT_STATUS = """
            {"title":"Missing status"}
            """;

    public static final String REMOVE_LABELS = """
            {"taskLabelIds":[]}
            """;

    public static String createWithLabel(Long labelId) {
        return """
                {"title":"New task","status":"draft","taskLabelIds":[%d]}
                """.formatted(labelId);
    }

    public static Task newTask(String title, TaskStatus status) {
        var task = new Task();
        task.setName(title);
        task.setTaskStatus(status);
        return task;
    }

    public static User newAssignee(String encodedPassword) {
        var user = new User();
        user.setEmail("assignee@example.com");
        user.setPassword(encodedPassword);
        return user;
    }

    private TaskFixtures() {
    }
}