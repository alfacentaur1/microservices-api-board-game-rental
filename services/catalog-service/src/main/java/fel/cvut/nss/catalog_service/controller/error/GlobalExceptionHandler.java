package fel.cvut.nss.catalog_service.controller.error;

import fel.cvut.nss.catalog_service.response.ResponseWrapper;
import fel.cvut.nss.catalog_service.exception.CategoryAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CategoryAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryExists(CategoryAlreadyExistsException ex) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.CATEGORY_ALREADY_EXISTS);
        wrapper.getResponse().put("message", ex.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }


}
