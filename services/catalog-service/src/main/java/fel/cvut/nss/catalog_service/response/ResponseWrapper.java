package fel.cvut.nss.catalog_service.response;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Wraps catalog API responses in a standard envelope.
 */
public class ResponseWrapper {
    private Map<String, Object> response = new HashMap<>();

    /**
     * Response codes used by the catalog service.
     */
    public enum ResponseInfoCode {
        ERROR_INVALID_REQUEST_FORMAT,
        ERROR_ENDPOINT_NOT_FOUND,
        CATEGORY_ALREADY_EXISTS, ERROR_INTERNAL_SERVER_ERROR,
        BOARD_GAME_ALREADY_IN_CATALOG,
        CATEGORY_NOT_FOUND,
        SUCCESS,
        REVIEW_NOT_FOUND,
        BOARD_GAME_NOT_FOUND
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