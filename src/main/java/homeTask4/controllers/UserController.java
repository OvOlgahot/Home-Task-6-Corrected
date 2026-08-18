package homeTask4.controllers;

import homeTask4.models.UserDTO;
import homeTask4.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;


@Validated
@RestController
@Tag(name = "UserController", description = "Взаимодействие с пользователем: регистрация, удаление, изменение, поиск пользователя. Возвращает пользователя с HATEOAS-ссылками ")
public class UserController {
    @Autowired
    private UserService userService;

    @Operation(
            summary = "Регистрация пользователя",
            description = "Сохраняет нового пользователя. Возвращает пользователя с присовенным id"
    )
    @ApiResponse(responseCode = "409", description = "Имя не уникально")
    @ApiResponse(responseCode = "201", description = "Регистрация прошла успешно")
    @PostMapping("/save")
    public ResponseEntity<EntityModel<UserDTO>> saveUserController(@Valid @RequestBody  UserDTO userDTO){
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        userDTO.setCreatedAt(now);
        UserDTO userDTOSaved=userService.saveUserService(userDTO);
        if (userDTOSaved==null) return new ResponseEntity<>(HttpStatus.CONFLICT);
        Link selfLink = linkTo(methodOn(UserController.class).findUserByIdController(userDTOSaved.getId()))
                .withRel("self");
        Link allLink = linkTo(methodOn(UserController.class).findAllUsersController())
                .withRel("all-users");
        Link updateLink = linkTo(methodOn(UserController.class).updateUserController(userDTOSaved.getId(), null ))
                .withRel("update");
        Link deleteLink = linkTo(methodOn(UserController.class).removeUserController(userDTOSaved.getId()))
                .withRel("delete");
        return new ResponseEntity((EntityModel.of(userDTOSaved, selfLink, allLink, updateLink, deleteLink)),
                   HttpStatus.CREATED);
    }


    @Operation(
            summary = "Поиск пользователя по id",
            description = "Возвращает пользователя с заданным id, если id найден"
    )
    @ApiResponse(responseCode = "404", description = "Пользователь с таким id не найден")
    @ApiResponse(responseCode = "200", description = "Пользователь с таким id найден")
    @GetMapping("/find/{id}")
    public ResponseEntity<EntityModel<UserDTO>> findUserByIdController(@Parameter(description = "id пользователя. Число должно быть >0", required = true)
                                                                       @Positive @PathVariable Long id){
        UserDTO userFounded=userService.findByIdService(id);
        if (userFounded==null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        Link allLink = linkTo(methodOn(UserController.class).findAllUsersController())
                .withRel("all-users");
        Link updateLink = linkTo(methodOn(UserController.class).updateUserController(id, null))
                .withRel("update");
        Link deleteLink = linkTo(methodOn(UserController.class).removeUserController(id))
                .withRel("delete");
        return new ResponseEntity((EntityModel.of(userFounded, allLink, updateLink, deleteLink)), HttpStatus.OK);
    }


    @Operation(
            summary = "Поиск всех пользователей",
            description = "Возвращает всех пользователей"
    )
    @ApiResponse(responseCode = "200", description = "Пользователи найдены")
    @ApiResponse(responseCode = "204", description = "Пользователи не найдены")
    @GetMapping("/allUsers")
    public ResponseEntity<CollectionModel<EntityModel<UserDTO>>> findAllUsersController(){
        List<UserDTO> listDTO= userService.allUserService();
        if (listDTO.isEmpty()) return new ResponseEntity(HttpStatus.NO_CONTENT);
        var res = listDTO.stream()
                .map(user -> {
                    var r = EntityModel.of(user);
                    r.add(linkTo(methodOn(UserController.class).findUserByIdController(user.getId()))
                            .withRel("self"));
                    r.add(linkTo(methodOn(UserController.class).updateUserController(user.getId(), null ))
                            .withRel("update"));
                    r.add(linkTo(methodOn(UserController.class).removeUserController(user.getId()))
                            .withRel("delete"));
                    return r;
                }).collect(Collectors.toList());
        var list = CollectionModel.of(res);
        return new ResponseEntity((list), HttpStatus.OK);
    }


    @Operation(
            summary = "Изменение данных пользователя по id",
            description = "Меняет данные пользователя, найденного по id, на новые значения. Возвращает пользователя с новыми данными"
    )
    @ApiResponse(responseCode = "200", description = "Данные пользователя успешно изменены")
    @ApiResponse(responseCode = "404", description = "Пользователь с таким id не найден")
    @PutMapping("/update/{id}")
    public ResponseEntity updateUserController(@Parameter(description = "id пользователя. Число должно быть >0", required = true)
                                               @Positive @PathVariable  Long id,
                                               @Valid @RequestBody UserDTO userDTO){
        UserDTO userDTONew=userService.updateUserService(id, userDTO);
        if (userDTONew==null) return new ResponseEntity(userDTONew, HttpStatus.NOT_FOUND);
        Link selfLink = linkTo(methodOn(UserController.class).findUserByIdController(id))
                .withRel("self");
        Link allLink = linkTo(methodOn(UserController.class).findAllUsersController())
                .withRel("all-users");
        Link deleteLink = linkTo(methodOn(UserController.class).removeUserController(id))
                .withRel("delete");
        return new ResponseEntity((EntityModel.of(userDTONew, selfLink, allLink,  deleteLink)), HttpStatus.OK);

    }


    @Operation(
            summary = "Удаление пользователя по id",
            description = "Удаление пользователя, найденного по id. Возвращает удаленного пользователя"
    )
    @ApiResponse(responseCode = "200", description = "Данные пользователя успешно удалены")
    @ApiResponse(responseCode = "404", description = "Пользователь с таким id не найден")
    @DeleteMapping("/remove/{id}")
    public ResponseEntity removeUserController(@Parameter(description = "id пользователя. Число должно быть >0", required = true)
                                               @Positive @PathVariable Long id){
        UserDTO userDTO=userService.removeUserService(id);
        if (userDTO==null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        Link allLink = linkTo(methodOn(UserController.class).findAllUsersController())
                .withRel("all-users");
        return new ResponseEntity((EntityModel.of(userDTO,  allLink)), HttpStatus.OK);
    }
}
