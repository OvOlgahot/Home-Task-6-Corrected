package homeTask4.models;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;


@Component
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Данные пользователя")
public class UserDTO {
    @Schema(description = "id пользователя", example = "123", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Size(min = 2, max = 50, message = "Длина имени должна быть от 2 до 50 символов")
    @Pattern(regexp = "[a-zA-Z\\s]+", message = "Имя может содержать только буквы, пробелы и должно быть не пустым")
    @Schema(description = "Имя пользователя. Должно содержать только буквы, пробелы; не должно быть пустым, должно быть уникальным", example = "Bob")
    private String name;

    @NotNull(message = "Возраст обязателен")
    @Min(value = 18, message = "Возраст должен быть не менее 18 лет")
    @Max(value = 120, message = "Возраст не может быть больше 120 лет")
    @Schema(description = "Возраст пользователя. Проверка: 18<=age<=120", example = "25")
    private int age;

    @Email(regexp = ".+@.+\\..+", message = "Некорректный формат электронной почты")
    @Schema(description = "Почта пользователя. Проверка на формат", example = "user@post.com")
    private String email;

    @Schema(description = "Дата и время регистрации пользователя. Проставляется системно", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    public UserDTO(String name, int age, String email, LocalDateTime createdAt) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.createdAt = createdAt;
    }
}
