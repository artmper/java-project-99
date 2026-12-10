package hexlet.code.app.fixture;

import hexlet.code.app.model.Label;

public final class LabelFixtures {

    public static final String CREATE_LABEL = """
            {"name":"New item"}
            """;

    public static final String UPDATE_NAME = """
            {"name":"Changed"}
            """;

    public static final String NAME_TOO_SHORT = """
            {"name":"ab"}
            """;

    public static Label newLabel(String name) {
        var label = new Label();
        label.setName(name);
        return label;
    }

    private LabelFixtures() {
    }
}