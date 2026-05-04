package fel.cvut.nss.warehouse_service.response;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Helper for building consistent API response bodies.
 *
 * @author Matěj Kovařík
 */
public final class ResponseWrapper {
    private final Map<String, Object> response = new HashMap<>();

    /**
     * Application-level response codes used in error responses.
     *
     * @author Matěj Kovařík
     */
    public enum ResponseInfoCode {
        ERROR_INVALID_REQUEST_FORMAT,
        ERROR_ENDPOINT_NOT_FOUND,
        ERROR_INTERNAL_SERVER_ERROR,
        OBJECT_NOT_FOUND,
        GENERAL_ERROR,
        WAREHOUSE_ALREADY_EXISTS,
        ITEM_ALREADY_EXISTS_EXCEPTION
    }

    /**
     * Adds response code and timestamp metadata to the response body.
     *
     * @param code response code to add
     */
    public void setResponseInfoMessage(ResponseInfoCode code) {
        response.put("code", code.name());
        response.put("timestamp", LocalDateTime.now());
    }

    /**
     * Adds response payload data to the response body.
     *
     * @param data payload to add
     */
    public void setData(Object data) {
        response.put("data", data);
    }

    /**
     * Returns the current response body map.
     *
     * @return response body
     */
    public Map<String, Object> getResponse() {
        return response;
    }
}
