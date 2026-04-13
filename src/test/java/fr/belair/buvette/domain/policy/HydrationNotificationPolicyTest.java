package fr.belair.buvette.domain.policy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD tests for the hydration notification policy.
 * Covers scenarios 15-17 from the "Traiter une commande" feature.
 */
@DisplayName("HydrationNotificationPolicy")
class HydrationNotificationPolicyTest {

    private HydrationNotificationPolicy policy;

    /** A moment well within the allowed 11:00–19:00 window. */
    private static final LocalDateTime WITHIN_WINDOW = LocalDateTime.of(2024, 7, 15, 14, 0);
    /** A moment before 11:00. */
    private static final LocalDateTime BEFORE_WINDOW = LocalDateTime.of(2024, 7, 15, 10, 59);
    /** A moment after 19:00. */
    private static final LocalDateTime AFTER_WINDOW = LocalDateTime.of(2024, 7, 15, 19, 1);

    @BeforeEach
    void setUp() {
        policy = new HydrationNotificationPolicy();
    }

    // -------------------------------------------------------------------------
    // Scenario 15 – Regular hourly notification within 11:00–19:00
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 15: regular notification triggered after 60 minutes within allowed window")
    void scenario15_regularNotificationTriggered_whenOneHourElapsedAndWithinWindow() {
        LocalDateTime lastNotification = WITHIN_WINDOW.minusMinutes(60);

        boolean result = policy.shouldSendRegularNotification(WITHIN_WINDOW, lastNotification);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Scenario 15: regular notification NOT triggered if only 59 minutes have elapsed")
    void scenario15_regularNotificationNotTriggered_whenLessThanOneHourElapsed() {
        LocalDateTime lastNotification = WITHIN_WINDOW.minusMinutes(59);

        boolean result = policy.shouldSendRegularNotification(WITHIN_WINDOW, lastNotification);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Scenario 15: first regular notification triggered when festivalier has never been notified")
    void scenario15_firstRegularNotificationTriggered_whenNeverNotifiedBefore() {
        boolean result = policy.shouldSendRegularNotification(WITHIN_WINDOW, null);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Scenario 15: regular notification triggered exactly at window start (11:00)")
    void scenario15_regularNotificationTriggered_atWindowStart() {
        LocalDateTime atWindowStart = LocalDateTime.of(2024, 7, 15, 11, 0);
        LocalDateTime lastNotification = atWindowStart.minusHours(1);

        boolean result = policy.shouldSendRegularNotification(atWindowStart, lastNotification);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Scenario 15: regular notification triggered exactly at window end (19:00)")
    void scenario15_regularNotificationTriggered_atWindowEnd() {
        LocalDateTime atWindowEnd = LocalDateTime.of(2024, 7, 15, 19, 0);
        LocalDateTime lastNotification = atWindowEnd.minusHours(1);

        boolean result = policy.shouldSendRegularNotification(atWindowEnd, lastNotification);

        assertThat(result).isTrue();
    }

    // -------------------------------------------------------------------------
    // Scenario 16 – Enhanced 30-minute notification for high alcohol consumption
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 16: enhanced notification triggered after 30 min when >3 alcoholic beverages consumed")
    void scenario16_enhancedNotificationTriggered_whenThresholdExceededAndIntervalElapsed() {
        LocalDateTime lastNotification = WITHIN_WINDOW.minusMinutes(30);
        int alcoholicBeveragesLastHour = 4; // > 3 threshold

        boolean result = policy.shouldSendEnhancedNotification(
                WITHIN_WINDOW, lastNotification, alcoholicBeveragesLastHour);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Scenario 16: enhanced notification NOT triggered when only 29 minutes have elapsed")
    void scenario16_enhancedNotificationNotTriggered_whenLessThan30MinElapsed() {
        LocalDateTime lastNotification = WITHIN_WINDOW.minusMinutes(29);
        int alcoholicBeveragesLastHour = 5;

        boolean result = policy.shouldSendEnhancedNotification(
                WITHIN_WINDOW, lastNotification, alcoholicBeveragesLastHour);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Scenario 16: enhanced notification NOT triggered when alcohol count is exactly at threshold (3)")
    void scenario16_enhancedNotificationNotTriggered_whenAlcoholCountAtThreshold() {
        LocalDateTime lastNotification = WITHIN_WINDOW.minusMinutes(30);
        int alcoholicBeveragesLastHour = 3; // exactly at threshold, must be ABOVE it

        boolean result = policy.shouldSendEnhancedNotification(
                WITHIN_WINDOW, lastNotification, alcoholicBeveragesLastHour);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Scenario 16: first enhanced notification when never notified and threshold exceeded")
    void scenario16_firstEnhancedNotificationTriggered_whenNeverNotifiedAndThresholdExceeded() {
        boolean result = policy.shouldSendEnhancedNotification(WITHIN_WINDOW, null, 4);

        assertThat(result).isTrue();
    }

    // -------------------------------------------------------------------------
    // Scenario 17 – No notification outside 11:00–19:00
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 17: regular notification NOT triggered before 11:00")
    void scenario17_regularNotificationNotTriggered_before11h() {
        LocalDateTime lastNotification = BEFORE_WINDOW.minusHours(1);

        boolean result = policy.shouldSendRegularNotification(BEFORE_WINDOW, lastNotification);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Scenario 17: regular notification NOT triggered after 19:00")
    void scenario17_regularNotificationNotTriggered_after19h() {
        LocalDateTime lastNotification = AFTER_WINDOW.minusHours(1);

        boolean result = policy.shouldSendRegularNotification(AFTER_WINDOW, lastNotification);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Scenario 17: enhanced notification NOT triggered before 11:00 even with high alcohol consumption")
    void scenario17_enhancedNotificationNotTriggered_before11hEvenWithHighAlcohol() {
        LocalDateTime lastNotification = BEFORE_WINDOW.minusMinutes(30);

        boolean result = policy.shouldSendEnhancedNotification(BEFORE_WINDOW, lastNotification, 10);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Scenario 17: enhanced notification NOT triggered after 19:00 even with high alcohol consumption")
    void scenario17_enhancedNotificationNotTriggered_after19hEvenWithHighAlcohol() {
        LocalDateTime lastNotification = AFTER_WINDOW.minusMinutes(30);

        boolean result = policy.shouldSendEnhancedNotification(AFTER_WINDOW, lastNotification, 10);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Scenario 17: neither regular nor enhanced notification triggered at exactly 10:59")
    void scenario17_noNotificationAt1059() {
        LocalDateTime at1059 = LocalDateTime.of(2024, 7, 15, 10, 59);
        LocalDateTime lastNotification = at1059.minusHours(1);

        assertThat(policy.shouldSendRegularNotification(at1059, lastNotification)).isFalse();
        assertThat(policy.shouldSendEnhancedNotification(at1059, lastNotification, 10)).isFalse();
    }

    @Test
    @DisplayName("Scenario 17: neither regular nor enhanced notification triggered at exactly 19:01")
    void scenario17_noNotificationAt1901() {
        LocalDateTime at1901 = LocalDateTime.of(2024, 7, 15, 19, 1);
        LocalDateTime lastNotification = at1901.minusHours(1);

        assertThat(policy.shouldSendRegularNotification(at1901, lastNotification)).isFalse();
        assertThat(policy.shouldSendEnhancedNotification(at1901, lastNotification, 10)).isFalse();
    }
}
