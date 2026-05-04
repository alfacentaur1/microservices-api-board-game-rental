package fel.cvut.nss.user_service.service;

import fel.cvut.nss.user_service.client.LoanServiceClient;
import fel.cvut.nss.user_service.dto.*;
import fel.cvut.nss.user_service.exception.UserAlreadyExistsException;
import fel.cvut.nss.user_service.exception.UserNotFoundException;
import fel.cvut.nss.user_service.model.Address;
import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Matěj Kovařík
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final LoanServiceClient loanServiceClient;

    public UserService(UserRepository userRepository, LoanServiceClient loanServiceClient) {
        this.userRepository = userRepository;
        this.loanServiceClient = loanServiceClient;
    }

    @Transactional
    public void decreaseKarma(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.setKarma(user.getKarma() - 5);
        userRepository.save(user);
    }

    @Transactional
    public void increaseKarma(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.setKarma(user.getKarma() + 5);
        userRepository.save(user);
    }

    @Transactional
    public UserDetailDTO getUserDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        List<LoanDTO> loans = loanServiceClient.getLoansForUser(userId);
        return UserDetailDTO.fromEntity(user, loans);
    }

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
                .orElseThrow(() -> new UserNotFoundException(username));

        return new UserInternalDTO(
                user.getId(),
                user.getUsername(),
                user.getKarma()
        );
    }
}