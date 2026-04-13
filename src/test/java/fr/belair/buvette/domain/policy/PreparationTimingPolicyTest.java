package fr.belair.buvette.domain.policy;

import fr.belair.buvette.domain.model.ItemCategory;
import fr.belair.buvette.domain.model.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TDD tests for the preparation timing policy.
 * Covers scenarios 1-9 from the "Traiter une commande" feature.
 */
@DisplayName("PreparationTimingPolicy")
class PreparationTimingPolicyTest {

    private PreparationTimingPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new PreparationTimingPolicy();
    }

    // -------------------------------------------------------------------------
    // Scenario 1 – Non-alcoholic beverages only: 1 min per distinct type
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 1: 3 distinct non-alcoholic beverage types → 3 minutes")
    void scenario1_nonAlcoholicBeveragesOnly_oneMinutePerDistinctType() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1),
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "jus-orange", 1),
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "limonade", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(3);
    }

    @Test
    @DisplayName("Scenario 1 – other categories do not influence the result when only non-alcoholic beverages are present")
    void scenario1_onlyNonAlcoholicInfluencesResult() {
        // Only non-alcoholic items: no snacks, no meals, no alcoholic
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 2),
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "coca", 3)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(2); // 2 distinct types × 1 min
    }

    // -------------------------------------------------------------------------
    // Scenario 2 – Normal alcoholic beverages only: 2 min per distinct type
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 2: 2 distinct normal-alcoholic beverage types → 4 minutes")
    void scenario2_normalAlcoholicBeveragesOnly_twoMinutesPerDistinctType() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "vin-rouge", 2)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(4);
    }

    // -------------------------------------------------------------------------
    // Scenario 3 – Premium alcoholic beverages only: 3 min per distinct type
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 3: 2 distinct premium-alcoholic beverage types → 6 minutes")
    void scenario3_premiumAlcoholicBeveragesOnly_threeMinutesPerDistinctType() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.PREMIUM_ALCOHOLIC_BEVERAGE, "whisky", 1),
                new OrderItem(ItemCategory.PREMIUM_ALCOHOLIC_BEVERAGE, "mojito", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(6);
    }

    // -------------------------------------------------------------------------
    // Scenario 4 – Mixed beverages: sum of each category's contribution
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 4: 1 non-alc + 2 normal-alc + 1 premium-alc → 1+4+3 = 8 minutes")
    void scenario4_mixedBeverages_sumOfAllCategoryContributions() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.NON_ALCOHOLIC_BEVERAGE, "eau", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "vin-rouge", 1),
                new OrderItem(ItemCategory.PREMIUM_ALCOHOLIC_BEVERAGE, "mojito", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(8); // 1 + (2×2) + (1×3)
    }

    // -------------------------------------------------------------------------
    // Scenario 5 – Snacks only: 2 min per distinct type
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 5: 3 distinct snack types → 6 minutes")
    void scenario5_snacksOnly_twoMinutesPerDistinctType() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.SNACK, "chips", 1),
                new OrderItem(ItemCategory.SNACK, "cacahuetes", 2),
                new OrderItem(ItemCategory.SNACK, "olives", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(6);
    }

    // -------------------------------------------------------------------------
    // Scenario 6 – Meals only (no beverage): 10 min per distinct type
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 6: 2 distinct meal types, no beverage → 20 minutes")
    void scenario6_mealsOnlyNoBeverage_tenMinutesPerDistinctType() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.MEAL, "sandwich-jambon", 1),
                new OrderItem(ItemCategory.MEAL, "burger", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(20);
    }

    // -------------------------------------------------------------------------
    // Scenario 7 – Meals + normal-alcoholic beverage: parallel preparation
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 7: 1 meal type + 1 normal-alc type → 10 + 2 = 12 minutes (parallel)")
    void scenario7_mealWithNormalAlcoholicBeverage_parallelPreparation() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.MEAL, "burger", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(12); // 10 (meal) + max(2) (beverage, in parallel)
    }

    // -------------------------------------------------------------------------
    // Scenario 8 – Meals + normal + premium alcoholic: only max beverage time added
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 8: 1 meal + 1 normal-alc + 1 premium-alc → 10 + max(2,3) = 13 minutes")
    void scenario8_mealWithNormalAndPremiumAlcoholic_onlyMaxBeverageTimeAdded() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.MEAL, "burger", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1),
                new OrderItem(ItemCategory.PREMIUM_ALCOHOLIC_BEVERAGE, "mojito", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(13); // 10 + max(2, 3) — normal-alc does not add extra time
    }

    // -------------------------------------------------------------------------
    // Scenario 9 – Only distinct types count (invariant)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Scenario 9: 3 items of the same normal-alc type → 2 minutes (1 distinct type)")
    void scenario9_duplicateTypeItems_countedOnlyOnce() {
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(2); // only 1 distinct type × 2 min
    }

    @Test
    @DisplayName("Scenario 9 (variant): duplicate types across multiple quantities → only distinct types counted")
    void scenario9_duplicateTypesWithDifferentQuantities_countedOnlyOnce() {
        // 2 entries for "biere-blonde", 1 entry for "vin-rouge" → 2 distinct types → 4 min
        List<OrderItem> items = List.of(
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 2),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "biere-blonde", 1),
                new OrderItem(ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE, "vin-rouge", 1)
        );

        int result = policy.calculatePreparationTime(items);

        assertThat(result).isEqualTo(4); // 2 distinct types × 2 min
    }
}
