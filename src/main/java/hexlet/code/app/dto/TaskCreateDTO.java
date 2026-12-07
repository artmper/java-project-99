package hexlet.code.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskCreateDTO {
    @NotBlank private String title;

    private String content;

    private Integer index;

    @NotBlank private String status;

    @JsonProperty("assignee_id") private Long assigneeId;

    private Set<Long> taskLabelIds;
}
