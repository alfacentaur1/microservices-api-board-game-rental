package fel.cvut.nss.user_service.controller;

import fel.cvut.nss.user_service.dto.UserDetailDTO;
import fel.cvut.nss.user_service.dto.UserUpdateDTO;
import fel.cvut.nss.user_service.service.UserServiceInterface;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @author Matěj Kovařík
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserServiceInterface userService;

    /**
     * Creates a new user controller.
     *
     * @param userService service used to manage user profile data
     */
    public UserController(UserServiceInterface userService) {
        this.userService = userService;
    }

    /**
     * Decreases the karma score of a user.
     *
     * @param userId identifier of the user whose karma should be decreased
     * @return HTTP 200 when the update succeeds
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/karma/decrease")
    public ResponseEntity<Void> decreaseKarma(@PathVariable Long userId) {
        userService.decreaseKarma(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Returns detailed information about a user.
     *
     * @param userId identifier of the requested user
     * @return HTTP 200 with the user detail payload
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<UserDetailDTO> getUserDetail(@PathVariable Long userId) {
        UserDetailDTO detail = userService.getUserDetail(userId);
        return ResponseEntity.ok(detail);
    }

    /**
     * Updates the current user's profile data.
     *
     * @param userId identifier of the user being updated
     * @param dto update payload
     * @return HTTP 200 with the updated user detail
     */
    @PreAuthorize("hasRole('USER') and #userId == authentication.principal.id")
    @PutMapping("/{userId}")
    public ResponseEntity<UserDetailDTO> updateUserDetail(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateDTO dto) {
        UserDetailDTO detail = userService.updateUserDetail(userId, dto);
        return ResponseEntity.ok(detail);
    }
}