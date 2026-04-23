package fel.cvut.nss.user_service.controller;

import fel.cvut.nss.user_service.dto.UserDetailDTO;
import fel.cvut.nss.user_service.dto.UserRequestDTO;
import fel.cvut.nss.user_service.dto.UserUpdateDTO;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.service.KeycloakUserService;
import fel.cvut.nss.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final KeycloakUserService keycloakUserService;
    private final UserService userService;

    public UserController(KeycloakUserService keycloakUserService, UserService userService) {
        this.keycloakUserService = keycloakUserService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@Valid @RequestBody UserRequestDTO dto) {
        User user = keycloakUserService.registerUser(dto);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    @PostMapping("/login")


    @PutMapping("/{userId}/karma/decrease")
    public ResponseEntity<Void> decreaseKarma(@PathVariable Long userId) {
        userService.decreaseKarma(userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDetailDTO> getUserDetail(@PathVariable Long userId) {
        UserDetailDTO detail = userService.getUserDetail(userId);
        return ResponseEntity.ok(detail);
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserDetailDTO> updateUserDetail(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateDTO dto) {
        UserDetailDTO detail = userService.updateUserDetail(userId, dto);
        return ResponseEntity.ok(detail);
    }
}