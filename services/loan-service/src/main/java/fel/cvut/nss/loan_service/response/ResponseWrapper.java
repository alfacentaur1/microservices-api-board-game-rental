package fel.cvut.nss.loan_service.response;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Wraps loan API responses in a standard envelope.
 */
public class ResponseWrapper {
    private Map<String, Object> response = new HashMap<>();

    /**
     * Response codes used by the loan service.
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

    /**
     * Stores a response code and timestamp in the envelope.
     *
     * @param code response information code
     */
    public void setResponseInfoMessage(ResponseInfoCode code) {
        response.put("code", code.name());
        response.put("timestamp", LocalDateTime.now());
    }

    /**
     * Stores the payload in the response envelope.
     *
     * @param data payload to include in the response
     */
    public void setData(Object data) {
        response.put("data", data);
    }

    /**
     * Returns the underlying response map.
     *
     * @return response body map
     */
    public Map<String, Object> getResponse() {
        return response;
    }
}