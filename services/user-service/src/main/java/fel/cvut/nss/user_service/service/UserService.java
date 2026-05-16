package fel.cvut.nss.user_service.service;

import fel.cvut.nss.user_service.client.LoanServiceClient;
import fel.cvut.nss.user_service.dto.*;
import fel.cvut.nss.user_service.exception.UserAlreadyExistsException;
import fel.cvut.nss.user_service.exception.UserNotFoundException;
import fel.cvut.nss.user_service.exception.UserUsernameNotFoundException;
import fel.cvut.nss.user_service.model.Address;
import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.repository.UserRepository;
import fel.cvut.nss.user_service.strategy.KarmaAdjustmentStrategy;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Matěj Kovařík
 */
@Service
public class UserService implements UserServiceInterface {
    private final UserRepository userRepository;
    private final LoanServiceClient loanServiceClient;
    private final KarmaAdjustmentStrategy decreaseKarmaStrategy;
    private final KarmaAdjustmentStrategy increaseKarmaStrategy;

    /**
     * Creates a new user service.
     *
     * @param userRepository repository used to persist users
     * @param loanServiceClient client used to fetch loan data for user details
     */
    public UserService(UserRepository userRepository,
                       LoanServiceClient loanServiceClient,
                       fel.cvut.nss.user_service.strategy.DecreaseKarmaStrategy decreaseKarmaStrategy,
                       fel.cvut.nss.user_service.strategy.IncreaseKarmaStrategy increaseKarmaStrategy) {
        this.userRepository = userRepository;
        this.loanServiceClient = loanServiceClient;
        this.decreaseKarmaStrategy = decreaseKarmaStrategy;
        this.increaseKarmaStrategy = increaseKarmaStrategy;
    }

    /**
     * Decreases the karma score for a user.
     *
     * @param userId identifier of the user whose karma should be reduced
     * @throws UserNotFoundException when the user does not exist
     */
    @Transactional
    public void decreaseKarma(Long userId) {
        adjustKarma(userId, decreaseKarmaStrategy);
    }

    /**
     * Returns a detailed profile view for a user.
     *
     * @param userId identifier of the requested user
     * @return user detail DTO enriched with loan data
     * @throws UserNotFoundException when the user does not exist
     */
    @Transactional
    public void increaseKarma(Long userId) {
        adjustKarma(userId, increaseKarmaStrategy);
    }

    /**
     * Loads a user, applies the requested karma strategy, and stores the result.
     *
     * @param userId identifier of the user to update
     * @param strategy karma adjustment strategy to apply
     */
    private void adjustKarma(Long userId, KarmaAdjustmentStrategy strategy) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        strategy.apply(user);
        userRepository.save(user);
    }

    @Transactional
    public UserDetailDTO getUserDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        List<LoanDTO> loans = loanServiceClient.getLoansForUser(userId);
        return UserDetailDTO.fromEntity(user, loans);
    }

    /**
     * Updates editable user profile fields.
     *
     * @param userId identifier of the user being updated
     * @param dto update payload
     * @return updated user detail DTO enriched with loan data
     * @throws UserNotFoundException when the user does not exist
     */
    @Transactional
    public UserDetailDTO updateUserDetail(Long userId, UserUpdateDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        user.setPhoneNumber(dto.phoneNumber());

        Address address = user.getAddress();
        if (address == null) {
            address = new Address();
            user.setAddress(address);
        }
        address.setCity(dto.city());
        address.setCountry(dto.country());
        address.setPostalCode(dto.postalCode());
        address.setStreet(dto.street());
        address.setStreetNumber(dto.streetNumber());

        userRepository.save(user);

        List<LoanDTO> loans = loanServiceClient.getLoansForUser(userId);
        return UserDetailDTO.fromEntity(user, loans);
    }

    public UserInternalDTO getInternalUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserUsernameNotFoundException(username));

        return new UserInternalDTO(
                user.getId(),
                user.getUsername(),
                user.getKarma()
        );
    }
}