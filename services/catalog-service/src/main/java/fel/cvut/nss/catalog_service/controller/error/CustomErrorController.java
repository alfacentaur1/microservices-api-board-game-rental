package fel.cvut.nss.catalog_service.controller.error;

import fel.cvut.nss.catalog_service.response.ResponseWrapper;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
/**
 * @author Matěj Kovařík
 */
public class CustomErrorController implements ErrorController {

    /**
     * Handles framework-level errors and maps them to the service response format.
     *
     * @param request current HTTP request
     * @return structured error response with the corresponding HTTP status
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
        } else if (statusCode == HttpStatus.BAD_REQUEST.value()) {
            wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_INVALID_REQUEST_FORMAT);
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.BAD_REQUEST);
        } else {
            wrapper.setResponseInfoMessage(ResponseWrapper.ResponseInfoCode.ERROR_INTERNAL_SERVER_ERROR);
            return new ResponseEntity<>(wrapper.getResponse(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
