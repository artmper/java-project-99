package hexlet.code.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskDTO {
    private Long id;

    private String title;

    private String content;

    private Integer index;

    private String status;

    @JsonProperty("assignee_id") private Long assigneeId;

    private Set<Long> taskLabelIds;

    private LocalDate createdAt;
}
