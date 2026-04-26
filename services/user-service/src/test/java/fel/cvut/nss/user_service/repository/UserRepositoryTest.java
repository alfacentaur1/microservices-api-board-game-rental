package fel.cvut.nss.user_service.repository;

import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void existsByEmailAndUsername_returnsExpectedValues() {
        userRepository.save(buildUser("alice", "alice@mail.test", USER_ROLE.ROLE_REGISTERED));

        assertTrue(userRepository.existsByEmail("alice@mail.test"));
        assertTrue(userRepository.existsByUsername("alice"));
        assertFalse(userRepository.existsByEmail("missing@mail.test"));
    }

    @Test
    void findByUsername_returnsUserWhenPresent() {
        userRepository.save(buildUser("bob", "bob@mail.test", USER_ROLE.ROLE_ADMIN));

        assertTrue(userRepository.findByUsername("bob").isPresent());
        assertEquals("bob@mail.test", userRepository.findByUsername("bob").orElseThrow().getEmail());
    }

    @Test
    void findAllByUserRole_returnsOnlyMatchingUsers() {
        userRepository.save(buildUser("admin", "admin@mail.test", USER_ROLE.ROLE_ADMIN));
        userRepository.save(buildUser("user", "user@mail.test", USER_ROLE.ROLE_REGISTERED));

        List<User> admins = userRepository.findAllByUserRole(USER_ROLE.ROLE_ADMIN);

        assertEquals(1, admins.size());
        assertEquals("admin", admins.getFirst().getUsername());
    }

    private User buildUser(String username, String email, USER_ROLE role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setKarma(0);
        user.setPhoneNumber("+420111222333");
        user.setUserRole(role);
        return user;
    }
}

