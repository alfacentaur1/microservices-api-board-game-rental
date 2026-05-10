package fel.cvut.nss.user_service.controller;

import fel.cvut.nss.user_service.dto.LoginRequestDTO;
import fel.cvut.nss.user_service.dto.UserRequestDTO;
import fel.cvut.nss.user_service.exception.UserAlreadyExistsException;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.service.KeycloakUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
/**
 * @author Matěj Kovařík
 */
public class AuthController {

    private final KeycloakUserService keycloakUserService;

    /**
     * Creates a new auth controller.
     *
     * @param keycloakUserService service used for login and registration operations
     */
    public AuthController(KeycloakUserService keycloakUserService) {
        this.keycloakUserService = keycloakUserService;
    }

    /**
     * Authenticates a user and returns access tokens.
     *
     * @param dto login credentials
     * @return HTTP 200 with token payload
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequestDTO dto) {
        Map<String, Object> tokens = keycloakUserService.login(dto.username(), dto.password());
        return ResponseEntity.ok(tokens);
    }

    /**
     * Registers a new user account in Keycloak.
     *
     * @param dto registration data
     * @return HTTP 201 with created user, or HTTP 409 when the user already exists
     */
    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody UserRequestDTO dto) {
        User user;
        try {
            user = keycloakUserService.registerUser(dto);
        }
        catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }
}