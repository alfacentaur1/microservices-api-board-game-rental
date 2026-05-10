package fel.cvut.nss.catalog_service.repository;

import fel.cvut.nss.catalog_service.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
/**
 * Repository for catalog reviews.
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {
}
