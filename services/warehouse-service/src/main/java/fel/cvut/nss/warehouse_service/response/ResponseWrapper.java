package fel.cvut.nss.warehouse_service.response;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class ResponseWrapper {
    private Map<String, Object> response = new HashMap<>();

    public enum ResponseInfoCode {
        ERROR_INVALID_REQUEST_FORMAT,
        ERROR_ENDPOINT_NOT_FOUND,
        ERROR_INTERNAL_SERVER_ERROR,
        OBJECT_NOT_FOUND,
        GENERAL_ERROR,
        WAREHOUSE_ALREADY_EXISTS,
        ITEM_ALREADY_EXISTS_EXCEPTION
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