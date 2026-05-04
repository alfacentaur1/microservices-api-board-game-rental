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

/**
 * Handles application exceptions and converts them to structured API responses.
 *
 * @author Matěj Kovařík
 */
@RestControllerAdvice
public final class GlobalExceptionHandler {

    /**
     * Handles missing domain objects.
     *
     * @param e thrown object-not-found exception
     * @return structured not-found response
     */
    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleObjectNotFoundException(ObjectNotFoundException e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.OBJECT_NOT_FOUND);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
    }


    /**
     * Handles generic exceptions not covered by more specific handlers.
     *
     * @param e thrown exception
     * @return structured bad-request response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.GENERAL_ERROR);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.BAD_REQUEST);
    }


    /**
     * Handles attempts to create a duplicate warehouse.
     *
     * @param e thrown duplicate warehouse exception
     * @return structured conflict response
     */
    @ExceptionHandler(WarehouseAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleWarehouseAlreadyExistsException(WarehouseAlreadyExistsException e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.WAREHOUSE_ALREADY_EXISTS);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }


    /**
     * Handles attempts to create a duplicate board game item.
     *
     * @param e thrown duplicate item exception
     * @return structured conflict response
     */
    @ExceptionHandler(ItemAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleItemAlreadyExistsException(ItemAlreadyExistsException e) {
        ResponseWrapper wrapper = new ResponseWrapper();
        wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ITEM_ALREADY_EXISTS_EXCEPTION);
        wrapper.getResponse().put("message", e.getMessage());

        return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
    }
}
