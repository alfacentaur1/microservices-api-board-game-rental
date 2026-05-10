package fel.cvut.nss.user_service.controller.error;

import fel.cvut.nss.user_service.exception.UserAlreadyExistsException;
import fel.cvut.nss.user_service.exception.UserNotFoundException;
import fel.cvut.nss.user_service.exception.UserUsernameNotFoundException;
import fel.cvut.nss.user_service.response.ResponseWrapper;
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
     * Translates a missing user error into a structured HTTP response.
     *
     * @param ex thrown exception
     * @return HTTP 404 response body
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFoundException(UserNotFoundException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_USER_NOT_FOUND);
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }

    /**
     * Translates a duplicate user error into a structured HTTP response.
     *
     * @param ex thrown exception
     * @return HTTP 400 response body
     */
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleUserAlreadyExistsException(UserAlreadyExistsException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_INVALID_REQUEST_FORMAT);
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.BAD_REQUEST);
    }

    /**
     * Fallback handler for unexpected errors.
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
     * Translates a missing user error into a structured HTTP response.
     *
     * @param ex thrown exception
     * @return HTTP 404 response body
     */
    @ExceptionHandler(UserUsernameNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserUsernameNotFoundException(UserUsernameNotFoundException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_USER_NOT_FOUND);
        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }


}
