package fel.cvut.nss.user_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fel.cvut.nss.user_service.controller.error.GlobalExceptionHandler;
import fel.cvut.nss.user_service.service.KeycloakUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private KeycloakUserService keycloakUserService;

    @Test
    void login_validCredentials_returnsTokens() throws Exception {
        when(keycloakUserService.login("filip", "secret123")).thenReturn(Map.of(
                "access_token", "access-token",
                "refresh_token", "refresh-token",
                "expires_in", 300
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload("filip", "secret123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").value("access-token"))
                .andExpect(jsonPath("$.expires_in").value(300));
    }

    @Test
    void register_invalidPayload_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_nominalPayload_returnsBadRequestWrapper() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRegisterPayload())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ERROR_INVALID_REQUEST_FORMAT"));

        verifyNoInteractions(keycloakUserService);
    }

    private Map<String, Object> validRegisterPayload() {
        return Map.of(
                "email", "filip@mail.test",
                "username", "filip",
                "phoneNumber", "+420111222333",
                "city", "Prague",
                "country", "Czechia",
                "postalCode", 11000,
                "password", "secret123",
                "street", "Main",
                "streetNumber", "1",
                "userRole", "ROLE_REGISTERED"
        );
    }

    private record LoginPayload(String username, String password) {
    }
}

