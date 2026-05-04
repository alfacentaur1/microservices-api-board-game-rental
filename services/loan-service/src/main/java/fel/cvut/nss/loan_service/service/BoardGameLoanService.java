package fel.cvut.nss.loan_service.service;

import fel.cvut.nss.loan_service.client.CatalogServiceClient;
import fel.cvut.nss.loan_service.client.UserServiceClient;
import fel.cvut.nss.loan_service.dto.BoardGameLoanResponseDTO;
import fel.cvut.nss.loan_service.dto.CreateLoanRequestDTO;
import fel.cvut.nss.loan_service.dto.UserInternalDTO;
import fel.cvut.nss.loan_service.exception.*;
import fel.cvut.nss.loan_service.kafka.LoanEventProducer;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_EVENT_TYPE;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import fel.cvut.nss.loan_service.repository.BoardGameLoanRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDate;
import java.util.List;

/**
 * @author Matěj Kovařík
 */
@Service
public class BoardGameLoanService {
    private static final int MIN_KARMA_TO_BORROW = 70;

    private final BoardGameLoanRepository boardGameLoanRepository;
    private final UserServiceClient userServiceClient;
    private final CatalogServiceClient catalogServiceClient;

    private final LoanEventProducer loanEventProducer;

    public BoardGameLoanService(BoardGameLoanRepository boardGameLoanRepository,
                                UserServiceClient userServiceClient,
                                CatalogServiceClient catalogServiceClient,
                                LoanEventProducer loanEventProducer) {
        this.boardGameLoanRepository = boardGameLoanRepository;
        this.userServiceClient = userServiceClient;
        this.catalogServiceClient = catalogServiceClient;
        this.loanEventProducer = loanEventProducer;
    }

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

        // current temporary availability check = board game exists in catalog and has no active request/loan in loan service
        // TODO later: replace this with warehouse-based availability check using physical BoardGameItem copies (proper availability should be based on warehouse stock and BoardGameItem copy availability)
        if (boardGameHasActiveLoan(dto.boardGameId())) {
            throw new BoardGameUnavailableException(dto.boardGameId());
        }

        // TODO later: on loan approval -> assign a specific BoardGameItem copy from warehouse
        BoardGameLoan loan = new BoardGameLoan();
        loan.setUserId(user.id());
        loan.setBoardGameId(dto.boardGameId());
        loan.setRequestedAt(LocalDate.now());
        loan.setDueDate(dto.dueDate());
        loan.setNote(dto.note());
        loan.setStatus(LOAN_STATUS.PENDING);

        BoardGameLoan savedLoan = boardGameLoanRepository.save(loan);
        loanEventProducer.publish(LOAN_EVENT_TYPE.LOAN_REQUEST_CREATED, savedLoan);

        return savedLoan;
    }

    private void validateBoardGameExists(Long boardGameId) {
        try {
            catalogServiceClient.validateBoardGameExists(boardGameId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new BoardGameNotFoundException(boardGameId);
        }
    }

    private boolean boardGameHasActiveLoan(Long boardGameId) {
        return boardGameLoanRepository.existsByBoardGameIdAndStatusIn(
                boardGameId,
                List.of(LOAN_STATUS.PENDING, LOAN_STATUS.IN_BORROW)
        );
    }

    public List<BoardGameLoanResponseDTO> getAllLoanRequests() {
        return boardGameLoanRepository.findByStatus(LOAN_STATUS.PENDING)
                .stream()
                .map(BoardGameLoanResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public BoardGameLoanResponseDTO rejectLoanRequest(Long loanId) {
        BoardGameLoan loan = boardGameLoanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getStatus() != LOAN_STATUS.PENDING) {
            throw new LoanNotPendingException(loanId);
        }

        loan.setStatus(LOAN_STATUS.REJECTED);

        BoardGameLoan savedLoan = boardGameLoanRepository.save(loan);
        loanEventProducer.publish(LOAN_EVENT_TYPE.LOAN_REQUEST_REJECTED, savedLoan);

        return BoardGameLoanResponseDTO.fromEntity(savedLoan);
    }

    @Transactional
    public BoardGameLoanResponseDTO approveLoanRequest(Long loanId) {
        BoardGameLoan loan = boardGameLoanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        if (loan.getStatus() != LOAN_STATUS.PENDING) {
            throw new LoanNotPendingException(loanId);
        }

        loan.setStatus(LOAN_STATUS.IN_BORROW);
        loan.setBorrowedAt(LocalDate.now());

        BoardGameLoan savedLoan = boardGameLoanRepository.save(loan);
        loanEventProducer.publish(LOAN_EVENT_TYPE.LOAN_REQUEST_APPROVED, savedLoan);

        return BoardGameLoanResponseDTO.fromEntity(savedLoan);
    }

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
        publishAfterCommit(LOAN_EVENT_TYPE.LOAN_RETURNED, savedLoan);

        return BoardGameLoanResponseDTO.fromEntity(savedLoan);
    }

    // now publishes event only after transaction commit (avoiding data inconsistency)
    private void publishAfterCommit(LOAN_EVENT_TYPE eventType, BoardGameLoan loan) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                loanEventProducer.publish(eventType, loan);
            }
        });
    }
}
