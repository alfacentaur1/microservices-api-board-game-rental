package fel.cvut.nss.user_service.service;

import fel.cvut.nss.user_service.dto.UserDetailDTO;
import fel.cvut.nss.user_service.dto.UserUpdateDTO;

/**
 * Contract for user profile operations exposed to web controllers.
 */
public interface UserServiceInterface {

    /**
     * Decreases karma points for one user.
     *
     * @param userId user identifier
     */
    void decreaseKarma(Long userId);

    /**
     * Returns detailed data for one user.
     *
     * @param userId user identifier
     * @return detailed user profile payload
     */
    UserDetailDTO getUserDetail(Long userId);

    /**
     * Updates editable profile fields for one user.
     *
     * @param userId user identifier
     * @param dto requested profile changes
     * @return updated user profile payload
     */
    UserDetailDTO updateUserDetail(Long userId, UserUpdateDTO dto);
}

