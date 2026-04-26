package fel.cvut.nss.loan_service.dto;

import java.util.List;

public record UserDetailDTO(
        String username,
        String phoneNumber,
        Integer karma,
        List<Object> loans,
        Object address
) {
}
