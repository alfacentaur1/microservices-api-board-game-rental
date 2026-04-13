package fel.cvut.nss.user_service.service;

import fel.cvut.nss.user_service.client.LoanServiceClient;
import fel.cvut.nss.user_service.dto.LoanDTO;
import fel.cvut.nss.user_service.dto.UserDetailDTO;
import fel.cvut.nss.user_service.dto.UserRequestDTO;
import fel.cvut.nss.user_service.dto.UserUpdateDTO;
import fel.cvut.nss.user_service.exception.UserAlreadyExistsException;
import fel.cvut.nss.user_service.exception.UserNotFoundException;
import fel.cvut.nss.user_service.model.Address;
import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final LoanServiceClient loanServiceClient;

    public UserService(UserRepository userRepository, LoanServiceClient loanServiceClient) {
        this.userRepository = userRepository;
        this.loanServiceClient = loanServiceClient;
    }

    @Transactional
    public User registerUser(UserRequestDTO dto) {
        if(userRepository.existsByEmail(dto.email())) {
            throw new UserAlreadyExistsException("Email already in use");
        }
        if(userRepository.existsByUsername(dto.username())) {
            throw new UserAlreadyExistsException("Username already in use");
        }

        User user = new User();
        user.setEmail(dto.email());
        user.setUsername(dto.username());
        user.setPhoneNumber(dto.phoneNumber());
        user.setKarma(0);
        user.setUserRole(USER_ROLE.ROLE_REGISTERED);

        Address address = new Address();
        address.setCity(dto.city());
        address.setCountry(dto.country());
        address.setPostalCode(dto.postalCode());
        address.setStreet(dto.street());
        address.setStreetNumber(dto.streetNumber());

        user.setAddress(address);

        return userRepository.save(user);
    }

    //decrease for deleted review
    //in future for late return of board game or late payment
    @Transactional
    public void decreaseKarma(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        user.setKarma(user.getKarma() - 5);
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

    //TODO - register user
}
