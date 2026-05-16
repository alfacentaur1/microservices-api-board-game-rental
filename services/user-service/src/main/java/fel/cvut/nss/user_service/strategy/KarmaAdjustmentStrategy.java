package fel.cvut.nss.user_service.strategy;

import fel.cvut.nss.user_service.model.User;

/**
 * Strategy for adjusting user karma.
 */
public interface KarmaAdjustmentStrategy {

    /**
     * Applies the karma change to the given user.
     *
     * @param user user whose karma should be updated
     */
    void apply(User user);
}

