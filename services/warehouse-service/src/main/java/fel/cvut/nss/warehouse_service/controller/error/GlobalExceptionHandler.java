package fel.cvut.nss.warehouse_service.controller.error;

import fel.cvut.nss.warehouse_service.exception.ItemAlreadyExistsException;
import fel.cvut.nss.warehouse_service.exception.ObjectNotFoundException;
import fel.cvut.nss.warehouse_service.exception.WarehouseAlreadyExistsException;
import fel.cvut.nss.warehouse_service.response.ResponseWrapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleObjectNotFoundException(ObjectNotFoundException e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.OBJECT_NOT_FOUND);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.GENERAL_ERROR);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(WarehouseAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleWarehouseAlreadyExistsException(WarehouseAlreadyExistsException e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.WAREHOUSE_ALREADY_EXISTS);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }


    @ExceptionHandler(ItemAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleItemAlreadyExistsException(ItemAlreadyExistsException e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ITEM_ALREADY_EXISTS_EXCEPTION);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }
}
