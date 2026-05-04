package fel.cvut.nss.warehouse_service.controller.error;

import fel.cvut.nss.warehouse_service.response.ResponseWrapper;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Converts servlet container errors to the service response format.
 *
 * @author Matěj Kovařík
 */
@RestController
public final class CustomErrorController implements ErrorController {

    /**
     * Handles requests forwarded to the default error path.
     *
     * @param request servlet request containing error status attributes
     * @return structured response matching the detected HTTP error status
     */
    @RequestMapping("/error")
    public ResponseEntity<Map<String, Object>> handleError(HttpServletRequest request) {
        Object statusAttribute = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int statusCode = (statusAttribute != null)
                ? Integer.parseInt(statusAttribute.toString())
                : HttpStatus.INTERNAL_SERVER_ERROR.value();

        ResponseWrapper wrapper = new ResponseWrapper();

        if (statusCode == HttpStatus.NOT_FOUND.value()) {
            wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_ENDPOINT_NOT_FOUND);
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.NOT_FOUND);
        }
        else if (statusCode == HttpStatus.BAD_REQUEST.value() || statusCode == HttpStatus.CONFLICT.value() || statusCode == HttpStatus.FORBIDDEN.value()) {
            wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_INVALID_REQUEST_FORMAT);

            if (statusCode == HttpStatus.BAD_REQUEST.value()) return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.BAD_REQUEST);
            if (statusCode == HttpStatus.CONFLICT.value())  return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.CONFLICT);
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.FORBIDDEN);
        }
        else {
            wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_INTERNAL_SERVER_ERROR);
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
