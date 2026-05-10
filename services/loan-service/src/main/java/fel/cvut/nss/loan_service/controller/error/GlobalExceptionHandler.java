package fel.cvut.nss.loan_service.controller.error;

import fel.cvut.nss.loan_service.exception.BoardGameNotFoundException;
import fel.cvut.nss.loan_service.exception.BoardGameUnavailableException;
import fel.cvut.nss.loan_service.exception.UserKarmaTooLowException;
import fel.cvut.nss.loan_service.exception.UserNotFoundException;
import fel.cvut.nss.loan_service.response.ResponseWrapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
/**
 * @author Matěj Kovařík
 */
public class GlobalExceptionHandler {

    /**
     * Handles generic unexpected exceptions.
     *
     * @param ex thrown exception
     * @return HTTP 400 response body
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_INVALID_REQUEST_FORMAT);
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles cases where a requested user is not found.
     *
     * @param ex thrown exception
     * @return HTTP 404 response body
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFoundException(UserNotFoundException ex){
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_USER_NOT_FOUND);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }

    /**
     * Handles cases where a user attempts to borrow a game but lacks sufficient karma.
     *
     * @param ex thrown exception
     * @return HTTP 400 response body
     */
    @ExceptionHandler(UserKarmaTooLowException.class)
    public ResponseEntity<Map<String, Object>> handleUserKarmaTooLowException(UserKarmaTooLowException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_INSUFFICENT_KARMA);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles cases where a requested board game does not exist in the catalog.
     *
     * @param ex thrown exception
     * @return HTTP 404 response body
     */
    @ExceptionHandler(BoardGameNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBoardGameNotFoundException(BoardGameNotFoundException ex){
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_BOARDGAME_NOT_FOUND);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }

    /**
     * Handles cases where a requested board game is currently unavailable (e.g., already pending/borrowed).
     *
     * @param ex thrown exception
     * @return HTTP 409 response body
     */
    @ExceptionHandler(BoardGameUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleBoardGameUnavailableException(BoardGameUnavailableException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_BOARDGAME_NOT_AVAILABLE);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }
}