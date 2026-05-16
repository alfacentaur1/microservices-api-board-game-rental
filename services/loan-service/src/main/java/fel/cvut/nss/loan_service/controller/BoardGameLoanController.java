package fel.cvut.nss.loan_service.controller;

import fel.cvut.nss.loan_service.dto.BoardGameLoanResponseDTO;
import fel.cvut.nss.loan_service.dto.CreateLoanRequestDTO;
import fel.cvut.nss.loan_service.dto.UserInternalDTO;
import fel.cvut.nss.loan_service.model.BoardGameLoan;
import fel.cvut.nss.loan_service.response.ResponseWrapper;
import fel.cvut.nss.loan_service.service.LoanServiceInterface;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    private final LoanServiceInterface loanService;

    /**
     * Creates a new BoardGameLoanController.
     *
     * @param loanService the service used for loan operations
     */
    public BoardGameLoanController(LoanServiceInterface loanService) {
        this.loanService = loanService;
    }

    /**
     * Creates a new loan request for a board game.
     * Extracts the user's username from the provided JWT token.
     *
     * @param dto the details of the loan request
     * @param jwt the JWT token of the authenticated user
     * @return HTTP 201 with the created loan response data
     */
    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> createLoanRequest(@RequestBody @Valid CreateLoanRequestDTO dto, @AuthenticationPrincipal Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        BoardGameLoan savedLoan = loanService.createLoanRequest(username, dto);
        BoardGameLoanResponseDTO responseData = BoardGameLoanResponseDTO.fromEntity(savedLoan);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CREATED);
    }

    /**
     * Retrieves a list of all pending loan requests.
     *
     * @return HTTP 200 with a list of pending loan requests
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/requests")
    public ResponseEntity<Map<String, Object>> getAllLoanRequests() {
        List<BoardGameLoanResponseDTO> responseData = loanService.getAllLoanRequests();

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    /**
     * Rejects a pending loan request.
     *
     * @param loanId the ID of the loan to reject
     * @return HTTP 200 with the updated loan data
     */
    @PutMapping("/requests/{loanId}/reject")
    public ResponseEntity<Map<String, Object>> rejectLoanRequest(@PathVariable Long loanId) {
        BoardGameLoanResponseDTO responseData = loanService.rejectLoanRequest(loanId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    /**
     * Approves a pending loan request, which initiates the payment saga.
     *
     * @param loanId the ID of the loan to approve
     * @return HTTP 200 with the updated loan data
     */
    @PutMapping("/requests/{loanId}/approve")
    public ResponseEntity<Map<String, Object>> approveLoanRequest(@PathVariable Long loanId) {
        BoardGameLoanResponseDTO responseData = loanService.approveLoanRequest(loanId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }

    /**
     * Returns an active board game loan.
     *
     * @param loanId the ID of the loan to return
     * @return HTTP 200 with the updated loan data
     */
    @PutMapping("/{loanId}/return")
    public ResponseEntity<Map<String, Object>> returnLoan(@PathVariable Long loanId) {
        BoardGameLoanResponseDTO responseData = loanService.returnLoan(loanId);

        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setData(responseData);
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.SUCCESS);

        return ResponseEntity.ok(wrapper.getResponse());
    }
}
