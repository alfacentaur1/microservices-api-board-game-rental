package fel.cvut.nss.user_service.service;

import fel.cvut.nss.user_service.dto.UserRequestDTO;
import fel.cvut.nss.user_service.exception.UserNotFoundException;
import fel.cvut.nss.user_service.model.Address;
import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import fel.cvut.nss.user_service.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User registerUser(UserRequestDTO dto) {
        if(userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email already in use");
        }
        if(userRepository.findByUsername(dto.username()).isPresent()) {
            throw new IllegalArgumentException("Username already in use");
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
}
