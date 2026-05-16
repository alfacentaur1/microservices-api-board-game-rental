package fel.cvut.nss.user_service.strategy;

import fel.cvut.nss.user_service.model.User;
import org.springframework.stereotype.Component;

/**
 * Strategy that decreases user karma.
 */
@Component
public class DecreaseKarmaStrategy implements KarmaAdjustmentStrategy {
    private static final int KARMA_DELTA = 5;

    @Override
    public void apply(User user) {
        int currentKarma = user.getKarma() != null ? user.getKarma() : 0;
        user.setKarma(currentKarma - KARMA_DELTA);
    }
}

