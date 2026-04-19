package fel.cvut.nss.loan_service.service;

import fel.cvut.nss.loan_service.repository.BoardGameLoanRepository;
import org.springframework.stereotype.Service;

@Service
public class BoardGameLoanService {
    private final BoardGameLoanRepository boardGameLoanRepository;

    public BoardGameLoanService(BoardGameLoanRepository boardGameLoanRepository) {
        this.boardGameLoanRepository = boardGameLoanRepository;
    }
}
