package hexlet.code.app.fixture;

import hexlet.code.app.model.TaskStatus;

public final class StatusFixtures {

    public static final String CREATE_STATUS = """
            {"name":"New item","slug":"new-item"}
            """;

    public static final String UPDATE_NAME = """
            {"name":"Changed"}
            """;

    public static final String MISSING_SLUG = """
            {"name":"Missing slug"}
            """;

    public static TaskStatus newStatus() {
        var status = new TaskStatus();
        status.setName("Fixture");
        status.setSlug("fixture-status");
        return status;
    }

    private StatusFixtures() {
    }
}