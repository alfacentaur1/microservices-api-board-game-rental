package fel.cvut.nss.catalog_service.controller.error;

import fel.cvut.nss.catalog_service.exception.*;
import fel.cvut.nss.catalog_service.response.ResponseWrapper;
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

    @ExceptionHandler(CategoryAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryExists(CategoryAlreadyExistsException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.CATEGORY_ALREADY_EXISTS);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(BoardGameAlreadyInCatalogException.class)
    public ResponseEntity<Map<String, Object>> handleBoardGameAlreadyInCatalog(BoardGameAlreadyInCatalogException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.BOARD_GAME_ALREADY_IN_CATALOG);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryNotFound(CategoryNotFoundException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.CATEGORY_NOT_FOUND);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ReviewNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleReviewNotFound(ReviewNotFoundException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.REVIEW_NOT_FOUND);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BoardGameNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBoardGameNotFound(BoardGameNotFoundException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.BOARD_GAME_NOT_FOUND);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }

}
