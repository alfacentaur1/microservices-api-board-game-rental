package fel.cvut.nss.loan_service.controller;

import fel.cvut.nss.loan_service.dto.BoardGameLoanResponseDTO;
import fel.cvut.nss.loan_service.dto.CreateLoanRequestDTO;
import fel.cvut.nss.loan_service.dto.UserInternalDTO;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.response.ResponseWrapper;
import fel.cvut.nss.loan_service.service.BoardGameLoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author Matěj Kovařík
 */
@RestController
@RequestMapping("/api/loans")
public class BoardGameLoanController {
    private final BoardGameLoanService loanService;

    public BoardGameLoanController(BoardGameLoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> createLoanRequest(@RequestBody @Valid CreateLoanRequestDTO dto, @AuthenticationPrincipal Jwt jwt) {
        System.out.println("CREATE LOAN REQUEST CALLED");
        System.out.println("DTO = " + dto);
        System.out.println("JWT = " + jwt);
        System.out.println("USERNAME = " + jwt.getClaimAsString("preferred_username"));

        String username = jwt.getClaimAsString("preferred_username");
        BoardGameLoan savedLoan = loanService.createLoanRequest(username, dto);
        BoardGameLoanResponseDTO responseData = BoardGameLoanResponseDTO.fromEntity(savedLoan);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    @GetMapping("/requests")
    public ResponseEntity<Map<String, Object>> getAllLoanRequests() {
        List<BoardGameLoanResponseDTO> responseData = loanService.getAllLoanRequests();

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    @PutMapping("/requests/{loanId}/reject")
    public ResponseEntity<Map<String, Object>> rejectLoanRequest(@PathVariable Long loanId) {
        BoardGameLoanResponseDTO responseData = loanService.rejectLoanRequest(loanId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    @PutMapping("/requests/{loanId}/approve")
    public ResponseEntity<Map<String, Object>> approveLoanRequest(@PathVariable Long loanId) {
        BoardGameLoanResponseDTO responseData = loanService.approveLoanRequest(loanId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    @PutMapping("/{loanId}/return")
    public ResponseEntity<Map<String, Object>> returnLoan(@PathVariable Long loanId) {
        BoardGameLoanResponseDTO responseData = loanService.returnLoan(loanId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }
}
