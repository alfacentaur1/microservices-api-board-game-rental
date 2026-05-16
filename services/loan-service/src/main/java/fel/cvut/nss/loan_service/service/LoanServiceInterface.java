package fel.cvut.nss.loan_service.service;

import fel.cvut.nss.loan_service.dto.BoardGameLoanResponseDTO;
import fel.cvut.nss.loan_service.dto.CreateLoanRequestDTO;
import fel.cvut.nss.loan_service.model.BoardGameLoan;

import java.util.List;

/**
 * Service interface for managing board game loans.
 * Defines contract for loan request, approval, rejection, and return operations.
 */
public interface LoanServiceInterface {

    /**
     * Creates a new loan request.
     * Validates user existence, karma, board game availability, and payment method.
     *
     * @param username the username of the user requesting the loan
     * @param dto      the loan request data
     * @return the created board game loan entity
     */
    BoardGameLoan createLoanRequest(String username, CreateLoanRequestDTO dto);

    /**
     * Retrieves all loan requests currently in PENDING status.
     *
     * @return a list of DTOs representing pending loan requests
     */
    List<BoardGameLoanResponseDTO> getAllLoanRequests();

    /**
     * Rejects a pending loan request.
     *
     * @param loanId the ID of the loan to reject
     * @return a DTO containing the updated loan details
     */
    BoardGameLoanResponseDTO rejectLoanRequest(Long loanId);

    /**
     * Approves a pending loan request.
     * Initiates the payment process by publishing an APPROVED event containing the daily price.
     *
     * @param loanId the ID of the loan to approve
     * @return a DTO containing the updated loan details
     */
    BoardGameLoanResponseDTO approveLoanRequest(Long loanId);

    /**
     * Marks an active loan as returned.
     *
     * @param loanId the ID of the loan to return
     * @return a DTO containing the updated loan details
     */
    BoardGameLoanResponseDTO returnLoan(Long loanId);
}

