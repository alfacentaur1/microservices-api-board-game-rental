package fel.cvut.nss.loan_service.response;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Matěj Kovařík
 */
public class ResponseWrapper {
    private Map<String, Object> response = new HashMap<>();

    /**
     * @author Matěj Kovařík
     */
    public enum ResponseInfoCode {
        ERROR_INVALID_REQUEST_FORMAT,
        ERROR_ENDPOINT_NOT_FOUND,
        ERROR_INTERNAL_SERVER_ERROR,
        SUCCESS,
        ERROR_USER_NOT_FOUND,
        ERROR_INSUFFICENT_KARMA,
        ERROR_BOARDGAME_NOT_FOUND,
        ERROR_BOARDGAME_NOT_AVAILABLE
    }

    public void setResponseInfoMessage(ResponseInfoCode code) {
        response.put("code", code.name());
        response.put("timestamp", LocalDateTime.now());
    }

    public void setData(Object data) {
        response.put("data", data);
    }

    public Map<String, Object> getResponse() {
        return response;
    }
}
