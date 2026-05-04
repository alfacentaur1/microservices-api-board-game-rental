package fel.cvut.nss.user_service.response;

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
        ERROR_USER_NOT_FOUND,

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