package fel.cvut.nss.loan_service.controller;

import fel.cvut.nss.loan_service.dto.BoardGameLoanResponseDTO;
import fel.cvut.nss.loan_service.dto.CreateLoanRequestDTO;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.response.ResponseWrapper;
import fel.cvut.nss.loan_service.service.BoardGameLoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class BoardGameLoanController {
    private final BoardGameLoanService loanService;

    public BoardGameLoanController(BoardGameLoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> createLoanRequest(@RequestBody @Valid CreateLoanRequestDTO dto) {
        BoardGameLoan savedLoan = loanService.createLoanRequest(dto);
        BoardGameLoanResponseDTO responseData = BoardGameLoanResponseDTO.fromEntity(savedLoan);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @PostMapping("/active")
    public ResponseEntity<Map<String, Object>> getActiveLoans() {
        List<BoardGameLoanResponseDTO> responseData = loanService.getActiveLoans()
                .stream()
                .map(BoardGameLoanResponseDTO::fromEntity)
                .toList();

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }
}
