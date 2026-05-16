package fel.cvut.nss.loan_service.repository;

import fel.cvut.nss.loan_service.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for managing payments.
 * Tracks payment transactions associated with specific loans.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Retrieves the payment record associated with a specific loan ID.
     *
     * @param loanId the ID of the related board game loan
     * @return an Optional containing the matching Payment, if found
     */
    Optional<Payment> findByBoardGameLoanId(Long loanId);
}