package hexlet.code.app.fixture;

import hexlet.code.app.dto.LabelCreateDTO;
import hexlet.code.app.dto.LabelUpdateDTO;
import hexlet.code.app.model.Label;
import hexlet.code.app.util.FixtureUtils;

public final class LabelFixtures {
    private LabelFixtures() {
    }

    public static LabelCreateDTO create(String name) {
        var data = new LabelCreateDTO();
        data.setName(name);
        return data;
    }

    public static LabelUpdateDTO rename() {
        var data = new LabelUpdateDTO();
        data.setName(FixtureUtils.unique("updated-label"));
        return data;
    }

    public static Label newLabel(String prefix) {
        var label = new Label();
        label.setName(FixtureUtils.unique(prefix));
        return label;
    }
}
