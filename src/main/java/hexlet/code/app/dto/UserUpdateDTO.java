package hexlet.code.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateDTO {
    private String firstName;

    private String lastName;

    @Email
    @Size(min = 1)
    private String email;

    @Size(min = 3)
    private String password;
}
