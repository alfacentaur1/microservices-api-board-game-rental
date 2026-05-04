package fel.cvut.nss.user_service.controller;

import fel.cvut.nss.user_service.dto.UserDetailDTO;
import fel.cvut.nss.user_service.dto.UserInternalDTO;
import fel.cvut.nss.user_service.dto.UserRequestDTO;
import fel.cvut.nss.user_service.dto.UserUpdateDTO;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.service.KeycloakUserService;
import fel.cvut.nss.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author Matěj Kovařík
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController( UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/{userId}/karma/decrease")
    public ResponseEntity<Void> decreaseKarma(@PathVariable Long userId) {
        userService.decreaseKarma(userId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{userId}/karma/increase")
    public ResponseEntity<Void> increaseKarma(@PathVariable Long userId) {
        userService.increaseKarma(userId);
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

    @GetMapping("/internal/{username}")
    public ResponseEntity<UserInternalDTO> getInternalUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userService.getInternalUserByUsername(username));
    }
}