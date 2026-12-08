package hexlet.code.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Set;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.openapitools.jackson.nullable.JsonNullable;

@Getter
@Setter
public class TaskUpdateDTO {
    @Size(min = 1) private String title;

    private JsonNullable<String> content = JsonNullable.undefined();

    private JsonNullable<Integer> index = JsonNullable.undefined();

    @Size(min = 1) private String status;

    @JsonProperty("assignee_id") private JsonNullable<Long> assigneeId = JsonNullable.undefined();

    private Set<Long> taskLabelIds;
}
