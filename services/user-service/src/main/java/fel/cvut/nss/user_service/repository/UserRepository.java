package fel.cvut.nss.user_service.repository;

import fel.cvut.nss.user_service.model.USER_ROLE;
import fel.cvut.nss.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
/**
 * @author Matěj Kovařík
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    List<User> findAllByUserRole(USER_ROLE userRole);
    Optional<User> findByUsername(String username);
}
