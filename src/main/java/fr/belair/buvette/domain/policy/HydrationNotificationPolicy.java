package fr.belair.buvette.domain.policy;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Encapsulates the business rules for triggering hydration notifications to festivaliers.
 *
 * <p>Rules:
 * <ul>
 *   <li>Regular notification: every 60 minutes for all active festivaliers, but only
 *       between 11:00 and 19:00.</li>
 *   <li>Enhanced notification: every 30 minutes for a festivalier who has consumed more
 *       than 3 alcoholic beverages in the last rolling hour, but only between 11:00 and 19:00.</li>
 *   <li>No notification is emitted outside the 11:00–19:00 window, regardless of elapsed time.</li>
 * </ul>
 */
public class HydrationNotificationPolicy {

    static final LocalTime WINDOW_START = LocalTime.of(11, 0);
    static final LocalTime WINDOW_END = LocalTime.of(19, 0);
    static final int REGULAR_INTERVAL_MINUTES = 60;
    static final int ENHANCED_INTERVAL_MINUTES = 30;
    static final int ENHANCED_ALCOHOL_THRESHOLD = 3;

    /**
     * Returns {@code true} if a regular hydration notification should be sent.
     *
     * @param now              current moment in time
     * @param lastNotification the last time a regular notification was sent
     *                         ({@code null} if never notified)
     * @return whether the regular notification should be triggered
     */
    public boolean shouldSendRegularNotification(LocalDateTime now, LocalDateTime lastNotification) {
        if (!isWithinAllowedWindow(now.toLocalTime())) {
            return false;
        }
        if (lastNotification == null) {
            return true;
        }
        return Duration.between(lastNotification, now).toMinutes() >= REGULAR_INTERVAL_MINUTES;
    }

    /**
     * Returns {@code true} if an enhanced hydration notification should be sent for a specific
     * festivalier who has consumed a high quantity of alcohol.
     *
     * @param now                        current moment in time
     * @param lastNotification           the last time an enhanced notification was sent
     *                                   ({@code null} if never notified)
     * @param alcoholicBeveragesLastHour number of alcoholic beverages consumed in the last
     *                                   rolling hour by this festivalier
     * @return whether the enhanced notification should be triggered
     */
    public boolean shouldSendEnhancedNotification(LocalDateTime now,
                                                   LocalDateTime lastNotification,
                                                   int alcoholicBeveragesLastHour) {
        if (!isWithinAllowedWindow(now.toLocalTime())) {
            return false;
        }
        if (alcoholicBeveragesLastHour <= ENHANCED_ALCOHOL_THRESHOLD) {
            return false;
        }
        if (lastNotification == null) {
            return true;
        }
        return Duration.between(lastNotification, now).toMinutes() >= ENHANCED_INTERVAL_MINUTES;
    }

    private boolean isWithinAllowedWindow(LocalTime time) {
        return !time.isBefore(WINDOW_START) && !time.isAfter(WINDOW_END);
    }
}
