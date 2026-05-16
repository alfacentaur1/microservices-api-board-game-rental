package fel.cvut.nss.loan_service.service;

import fel.cvut.nss.loan_service.client.CatalogServiceClient;
import fel.cvut.nss.loan_service.client.UserServiceClient;
import fel.cvut.nss.loan_service.dto.BoardGameDetailDTO;
import fel.cvut.nss.loan_service.dto.BoardGameLoanResponseDTO;
import fel.cvut.nss.loan_service.dto.CreateLoanRequestDTO;
import fel.cvut.nss.loan_service.dto.UserInternalDTO;
import fel.cvut.nss.loan_service.exception.*;
import fel.cvut.nss.loan_service.kafka.LoanEventProducer;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import fel.cvut.nss.loan_service.repository.BoardGameLoanRepository;
import fel.cvut.nss.loan_service.repository.PaymentMethodRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service responsible for managing board game loans.
 * Handles the business logic for creating, approving, rejecting, and returning loans.
 */
@Service
public class BoardGameLoanService implements LoanServiceInterface {
    private static final int MIN_KARMA_TO_BORROW = 70;

    private final BoardGameLoanRepository boardGameLoanRepository;
    private final UserServiceClient userServiceClient;
    private final CatalogServiceClient catalogServiceClient;
    private final LoanEventProducer loanEventProducer;
    private final PaymentMethodRepository paymentMethodRepository;

    /**
     * Creates a new BoardGameLoanService.
     *
     * @param boardGameLoanRepository repository for loan entities
     * @param userServiceClient       client to communicate with user service
     * @param catalogServiceClient    client to communicate with catalog service
     * @param loanEventProducer       producer to send loan events to Kafka
     * @param paymentMethodRepository repository for payment method entities
     */
    public BoardGameLoanService(BoardGameLoanRepository boardGameLoanRepository,
                                UserServiceClient userServiceClient,
                                CatalogServiceClient catalogServiceClient,
                                LoanEventProducer loanEventProducer,
                                PaymentMethodRepository paymentMethodRepository) {
        this.boardGameLoanRepository = boardGameLoanRepository;
        this.userServiceClient = userServiceClient;
        this.catalogServiceClient = catalogServiceClient;
        this.loanEventProducer = loanEventProducer;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    /**
     * Creates a new loan request.
     * Validates user existence, karma, board game availability, and payment method.
     *
     * @param username the username of the user requesting the loan
     * @param dto      the loan request data
     * @return the created board game loan entity
     * @throws UserNotFoundException          if the user does not exist
     * @throws UserKarmaTooLowException       if the user's karma is below the required minimum
     * @throws BoardGameNotFoundException     if the board game does not exist in the catalog
     * @throws PaymentMethodNotFoundException if the payment method does not exist
     * @throws BoardGameUnavailableException  if the board game is currently active in another loan
     */
    @Transactional
    public BoardGameLoan createLoanRequest(String username, CreateLoanRequestDTO dto) {
        UserInternalDTO user = userServiceClient.getInternalUserByUsername(username);

        if (user == null) {
            throw new UserNotFoundException(username);
        }

        if (user.karma() == null || user.karma() < MIN_KARMA_TO_BORROW) {
            throw new UserKarmaTooLowException(user.karma());
        }

        validateBoardGameExists(dto.boardGameId());
        validatePaymentMethodExists(dto.paymentMethodId());

        if (boardGameHasActiveLoan(dto.boardGameId())) {
            throw new BoardGameUnavailableException(dto.boardGameId());
        }

        BoardGameLoan loan = new BoardGameLoan();
        loan.setUserId(user.id());
        loan.setBoardGameId(dto.boardGameId());
        loan.setRequestedAt(LocalDate.now());
        loan.setDueDate(dto.dueDate());
        loan.setPaymentMethodId(dto.paymentMethodId());
        loan.setNote(dto.note());
        loan.setStatus(LOAN_STATUS.PENDING);

        BoardGameLoan savedLoan = boardGameLoanRepository.save(loan);
        loanEventProducer.publishAfterCommit(LOAN_EVENT_TYPE.LOAN_REQUEST_CREATED, savedLoan, null);
        return savedLoan;
    }

    /**
     * Validates that a board game exists by calling the Catalog Service.
     *
     * @param boardGameId the ID of the board game to validate
     * @throws BoardGameNotFoundException if the catalog service returns a 404 error
     */
    private void validateBoardGameExists(Long boardGameId) {
        try {
            catalogServiceClient.validateBoardGameExists(boardGameId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new BoardGameNotFoundException(boardGameId);
        }
    }

    /**
     * Validates that a payment method exists in the local database.
     *
     * @param paymentMethodId the ID of the payment method to validate
     * @throws PaymentMethodNotFoundException if the payment method does not exist
     */
    private void validatePaymentMethodExists(Long paymentMethodId) {
        if (!paymentMethodRepository.existsById(paymentMethodId)) {
            throw new PaymentMethodNotFoundException(paymentMethodId);
        }
    }

    /**
     * Checks if a board game is currently involved in an active loan.
     *
     * @param boardGameId the ID of the board game to check
     * @return true if a loan exists with status PENDING, APPROVED, or IN_BORROW
     */
    private boolean boardGameHasActiveLoan(Long boardGameId) {
        return boardGameLoanRepository.existsByBoardGameIdAndStatusIn(
                boardGameId,
                List.of(LOAN_STATUS.PENDING, LOAN_STATUS.APPROVED, LOAN_STATUS.IN_BORROW)
        );
    }

    /**
     * Retrieves all loan requests currently in PENDING status.
     *
     * @return a list of DTOs representing pending loan requests
     */
    public List<BoardGameLoanResponseDTO> getAllLoanRequests() {
        return boardGameLoanRepository.findByStatus(LOAN_STATUS.PENDING)
                .stream()
                .map(BoardGameLoanResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Rejects a pending loan request.
     *
     * @param loanId the ID of the loan to reject
     * @return a DTO containing the updated loan details
     * @throws LoanNotFoundException   if the loan is not found
     * @throws LoanNotPendingException if the loan is not in PENDING status
     */
    @Transactional
    public BoardGameLoanResponseDTO rejectLoanRequest(Long loanId) {
        BoardGameLoan loan = boardGameLoanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getStatus() != LOAN_STATUS.PENDING) {
            throw new LoanNotPendingException(loanId);
        }

        loan.setStatus(LOAN_STATUS.REJECTED);

        BoardGameLoan savedLoan = boardGameLoanRepository.save(loan);
        loanEventProducer.publishAfterCommit(LOAN_EVENT_TYPE.LOAN_REQUEST_REJECTED, savedLoan, null);
        return BoardGameLoanResponseDTO.fromEntity(savedLoan);
    }

    /**
     * Approves a pending loan request.
     * Initiates the payment process by publishing an APPROVED event containing the daily price.
     *
     * @param loanId the ID of the loan to approve
     * @return a DTO containing the updated loan details
     * @throws LoanNotFoundException   if the loan is not found
     * @throws LoanNotPendingException if the loan is not in PENDING status
     */
    @Transactional
    public BoardGameLoanResponseDTO approveLoanRequest(Long loanId) {
        BoardGameLoan loan = boardGameLoanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getStatus() != LOAN_STATUS.PENDING) {
            throw new LoanNotPendingException(loanId);
        }

        BoardGameDetailDTO boardGame = catalogServiceClient.getBoardGameDetail(loan.getBoardGameId());
        BigDecimal dailyPrice = boardGame.price();

        loan.setStatus(LOAN_STATUS.APPROVED);

        BoardGameLoan savedLoan = boardGameLoanRepository.save(loan);
        loanEventProducer.publishAfterCommit(LOAN_EVENT_TYPE.LOAN_REQUEST_APPROVED, savedLoan, dailyPrice);

        return BoardGameLoanResponseDTO.fromEntity(savedLoan);
    }

    /**
     * Marks an active loan as returned.
     *
     * @param loanId the ID of the loan to return
     * @return a DTO containing the updated loan details
     * @throws LoanNotFoundException    if the loan is not found
     * @throws LoanNotBorrowedException if the loan is not in IN_BORROW status
     */
    @Transactional
    public BoardGameLoanResponseDTO returnLoan(Long loanId) {
        BoardGameLoan loan = boardGameLoanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getStatus() != LOAN_STATUS.IN_BORROW) {
            throw new LoanNotBorrowedException(loanId);
        }

        loan.setStatus(LOAN_STATUS.RETURNED);
        loan.setReturnedAt(LocalDate.now());

        BoardGameLoan savedLoan = boardGameLoanRepository.save(loan);
        loanEventProducer.publishAfterCommit(LOAN_EVENT_TYPE.LOAN_RETURNED, savedLoan, null);

        return BoardGameLoanResponseDTO.fromEntity(savedLoan);
    }

}