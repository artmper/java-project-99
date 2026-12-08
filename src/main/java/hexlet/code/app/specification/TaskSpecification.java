package hexlet.code.app.specification;

import hexlet.code.app.dto.TaskParamsDTO;
import hexlet.code.app.model.Task;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class TaskSpecification {
    public Specification<Task> build(TaskParamsDTO params) {
        return withTitle(params.getTitleCont())
            .and(withAssignee(params.getAssigneeId()))
            .and(withStatus(params.getStatus()))
            .and(withLabel(params.getLabelId()));
    }

    private Specification<Task> withTitle(String text) {
        return (root, query, cb) -> text == null ? cb.conjunction()
            : cb.gt(cb.locate(cb.lower(root.get("name")), text.toLowerCase(Locale.ROOT)), 0);
    }

    private Specification<Task> withAssignee(Long id) {
        return (root, query, cb) -> id == null ? cb.conjunction() : cb.equal(root.get("assignee").get("id"), id);
    }

    private Specification<Task> withStatus(String slug) {
        return (root, query, cb) -> slug == null ? cb.conjunction() : cb.equal(root.get("taskStatus").get("slug"), slug);
    }

    private Specification<Task> withLabel(Long id) {
        return (root, query, cb) -> id == null ? cb.conjunction() : cb.equal(root.join("labels").get("id"), id);
    }
}
