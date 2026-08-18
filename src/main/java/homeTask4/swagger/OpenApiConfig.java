package homeTask4.swagger;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;

@OpenAPIDefinition(
        info = @Info(
                title = "API взаимодействие с пользователем",
                description = "API для регистрации, изменения, поиска, удаления пользователя",
                version = "1.0.0"
        )
)
public class OpenApiConfig {
}
