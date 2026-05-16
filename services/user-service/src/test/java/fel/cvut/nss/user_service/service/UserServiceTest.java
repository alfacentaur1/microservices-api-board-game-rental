package fel.cvut.nss.user_service.service;

import fel.cvut.nss.user_service.client.LoanServiceClient;
import fel.cvut.nss.user_service.dto.LoanDTO;
import fel.cvut.nss.user_service.dto.UserDetailDTO;
import fel.cvut.nss.user_service.dto.UserUpdateDTO;
import fel.cvut.nss.user_service.exception.UserNotFoundException;
import fel.cvut.nss.user_service.model.Address;
import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.repository.UserRepository;
import fel.cvut.nss.user_service.strategy.DecreaseKarmaStrategy;
import fel.cvut.nss.user_service.strategy.IncreaseKarmaStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doAnswer;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private LoanServiceClient loanServiceClient;

    @Mock
    private DecreaseKarmaStrategy decreaseKarmaStrategy;

    @Mock
    private IncreaseKarmaStrategy increaseKarmaStrategy;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, loanServiceClient, decreaseKarmaStrategy, increaseKarmaStrategy);
    }

    @Test
    void decreaseKarma_existingUser_decreasesAndSaves() {
        User user = buildUser(1L, "player1", 20);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doAnswer(invocation -> {
            User target = invocation.getArgument(0);
            target.setKarma(target.getKarma() - 5);
            return null;
        }).when(decreaseKarmaStrategy).apply(any(User.class));

        userService.decreaseKarma(1L);

        assertEquals(15, user.getKarma());
        verify(userRepository).save(user);
    }

    @Test
    void decreaseKarma_missingUser_throwsUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.decreaseKarma(99L));
    }

    @Test
    void getUserDetail_existingUser_returnsMappedDto() {
        User user = buildUser(5L, "player5", 12);
        List<LoanDTO> loans = List.of(new LoanDTO(10L, null, null, null, "ACTIVE", "UNPAID"));

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(loanServiceClient.getLoansForUser(5L)).thenReturn(loans);

        UserDetailDTO detail = userService.getUserDetail(5L);

        assertEquals("player5", detail.username());
        assertEquals(12, detail.karma());
        assertEquals(1, detail.loans().size());
        assertNotNull(detail.address());
        assertEquals("Prague", detail.address().city());
    }

    @Test
    void updateUserDetail_withoutAddress_createsAddressAndUpdatesFields() {
        User user = buildUser(7L, "player7", 3);
        user.setAddress(null);

        UserUpdateDTO update = new UserUpdateDTO(
                "+420777888999",
                "Brno",
                "Czechia",
                60200,
                "Ceska",
                "12"
        );

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(loanServiceClient.getLoansForUser(7L)).thenReturn(List.of());

        UserDetailDTO detail = userService.updateUserDetail(7L, update);

        verify(userRepository).save(user);
        assertEquals("+420777888999", detail.phoneNumber());
        assertNotNull(user.getAddress());
        assertEquals("Brno", user.getAddress().getCity());
        assertEquals(60200, user.getAddress().getPostalCode());
    }

    private User buildUser(Long id, String username, int karma) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setEmail(username + "@mail.test");
        user.setKarma(karma);
        user.setPhoneNumber("+420111222333");
        user.setUserRole(USER_ROLE.ROLE_REGISTERED);

        Address address = new Address();
        address.setCity("Prague");
        address.setCountry("Czechia");
        address.setPostalCode(11000);
        address.setStreet("Main");
        address.setStreetNumber("1");
        user.setAddress(address);
        return user;
    }
}

