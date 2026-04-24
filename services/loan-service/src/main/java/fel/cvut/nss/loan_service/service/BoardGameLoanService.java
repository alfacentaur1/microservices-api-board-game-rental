package fel.cvut.nss.loan_service.service;

import fel.cvut.nss.loan_service.client.CatalogServiceClient;
import fel.cvut.nss.loan_service.client.UserServiceClient;
import fel.cvut.nss.loan_service.dto.BoardGameLoanResponseDTO;
import fel.cvut.nss.loan_service.dto.CreateLoanRequestDTO;
import fel.cvut.nss.loan_service.dto.UserDetailDTO;
import fel.cvut.nss.loan_service.exception.BoardGameNotFoundException;
import fel.cvut.nss.loan_service.exception.BoardGameUnavailableException;
import fel.cvut.nss.loan_service.exception.UserKarmaTooLowException;
import fel.cvut.nss.loan_service.exception.UserNotFoundException;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.model.LOAN_STATUS;
import fel.cvut.nss.loan_service.repository.BoardGameLoanRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDate;
import java.util.List;

@Service
public class BoardGameLoanService {
    private static final int MIN_KARMA_TO_BORROW = 70;

    private final BoardGameLoanRepository boardGameLoanRepository;
    private final UserServiceClient userServiceClient;
    private final CatalogServiceClient catalogServiceClient;

    public BoardGameLoanService(BoardGameLoanRepository boardGameLoanRepository,
                                UserServiceClient userServiceClient,
                                CatalogServiceClient catalogServiceClient) {
        this.boardGameLoanRepository = boardGameLoanRepository;
        this.userServiceClient = userServiceClient;
        this.catalogServiceClient = catalogServiceClient;
    }

    // TODO later: for now, userId is provided in the request body; later it should be derived from the authenticated user :)
    @Transactional
    public BoardGameLoan createLoanRequest(CreateLoanRequestDTO dto) {
        UserDetailDTO user = getValidatedUser(dto.userId());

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
        loan.setUserId(dto.userId());
        loan.setBoardGameId(dto.boardGameId());
        loan.setRequestedAt(LocalDate.now());
        loan.setDueDate(dto.dueDate());
        loan.setNote(dto.note());
        loan.setStatus(LOAN_STATUS.PENDING);

        return boardGameLoanRepository.save(loan);
    }

    private UserDetailDTO getValidatedUser(Long userId) {
        try {
            UserDetailDTO user = userServiceClient.getUserDetail(userId);
            if (user == null) {
                throw new UserNotFoundException(userId);
            }
            return user;

        } catch (HttpClientErrorException.NotFound ex) {
            throw new UserNotFoundException(userId);
        }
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
}
