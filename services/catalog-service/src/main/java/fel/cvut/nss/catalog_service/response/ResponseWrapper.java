package fel.cvut.nss.catalog_service.response;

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
        CATEGORY_ALREADY_EXISTS, ERROR_INTERNAL_SERVER_ERROR,
        BOARD_GAME_ALREADY_IN_CATALOG,
        CATEGORY_NOT_FOUND,
        SUCCESS,
        REVIEW_NOT_FOUND,
        BOARD_GAME_NOT_FOUND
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