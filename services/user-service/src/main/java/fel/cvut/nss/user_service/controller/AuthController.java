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

    public AuthController(KeycloakUserService keycloakUserService) {
        this.keycloakUserService = keycloakUserService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequestDTO dto) {
        Map<String, Object> tokens = keycloakUserService.login(dto.username(), dto.password());
        return ResponseEntity.ok(tokens);
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody UserRequestDTO dto) {
        User user = keycloakUserService.registerUser(dto);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }
}