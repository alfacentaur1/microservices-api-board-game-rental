package fel.cvut.nss.user_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fel.cvut.nss.user_service.controller.error.GlobalExceptionHandler;
import fel.cvut.nss.user_service.dto.AddressDTO;
import fel.cvut.nss.user_service.dto.LoanDTO;
import fel.cvut.nss.user_service.dto.UserDetailDTO;
import fel.cvut.nss.user_service.exception.UserNotFoundException;
import fel.cvut.nss.user_service.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void getUserDetail_existingUser_returnsOk() throws Exception {
        UserDetailDTO detail = new UserDetailDTO(
                "filip",
                "+420111222333",
                10,
                List.of(new LoanDTO(1L, null, null, null, "ACTIVE", "UNPAID")),
                new AddressDTO("Prague", "Czechia", 11000, "Main", "1")
        );

        when(userService.getUserDetail(1L)).thenReturn(detail);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("filip"))
                .andExpect(jsonPath("$.karma").value(10));
    }

    @Test
    void decreaseKarma_returnsOk() throws Exception {
        doNothing().when(userService).decreaseKarma(2L);

        mockMvc.perform(put("/api/users/2/karma/decrease"))
                .andExpect(status().isOk());
    }

    @Test
    void getUserDetail_missingUser_returnsNotFoundWrapper() throws Exception {
        doThrow(new UserNotFoundException(99L)).when(userService).getUserDetail(99L);

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ERROR_USER_NOT_FOUND"));
    }

    @Test
    void updateUserDetail_invalidPayload_returnsBadRequest() throws Exception {
        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUserDetail_validPayload_returnsUpdatedDetail() throws Exception {
        UserDetailDTO updated = new UserDetailDTO(
                "filip",
                "+420777888999",
                10,
                List.of(),
                new AddressDTO("Brno", "Czechia", 60200, "Ceska", "12")
        );

        when(userService.updateUserDetail(any(Long.class), any())).thenReturn(updated);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdatePayload(
                                "+420777888999",
                                "Brno",
                                "Czechia",
                                60200,
                                "Ceska",
                                "12"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phoneNumber").value("+420777888999"))
                .andExpect(jsonPath("$.address.city").value("Brno"));
    }

    private record UpdatePayload(
            String phoneNumber,
            String city,
            String country,
            Integer postalCode,
            String street,
            String streetNumber
    ) {
    }
}

