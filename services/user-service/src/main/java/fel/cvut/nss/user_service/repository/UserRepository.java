package fel.cvut.nss.user_service.repository;

import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
/**
 * Repository for persistent user accounts and profile lookups.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Checks whether a user with the given email already exists.
     *
     * @param email email address to look up
     * @return true when a matching user exists
     */
    Boolean existsByEmail(String email);

    /**
     * Checks whether a user with the given username already exists.
     *
     * @param username username to look up
     * @return true when a matching user exists
     */
    boolean existsByUsername(String username);

    /**
     * Returns all users assigned to the given role.
     *
     * @param userRole role to filter by
     * @return matching users
     */
    List<User> findAllByUserRole(USER_ROLE userRole);

    /**
     * Finds a user by username.
     *
     * @param username username to search for
     * @return matching user when present
     */
    Optional<User> findByUsername(String username);
}
