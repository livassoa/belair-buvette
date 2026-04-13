package fr.belair.buvette.domain.policy;

import fr.belair.buvette.domain.model.ItemCategory;
import fr.belair.buvette.domain.model.OrderItem;

import java.util.List;

/**
 * Encapsulates the business rules for calculating the estimated preparation time
 * of an order based on its items.
 *
 * <p>Preparation time matrix (per distinct item type):
 * <ul>
 *   <li>Non-alcoholic beverage: 1 minute per distinct type</li>
 *   <li>Normal alcoholic beverage: 2 minutes per distinct type</li>
 *   <li>Premium alcoholic beverage: 3 minutes per distinct type</li>
 *   <li>Snack: 2 minutes per distinct type</li>
 *   <li>Meal: 10 minutes per distinct type</li>
 * </ul>
 *
 * <p>Parallel preparation rule for meals: when meals are present, beverages are prepared
 * in parallel with meals. Only the contribution of the longest beverage category is added
 * to the total (i.e. max of each beverage category's time, not their sum).
 *
 * <p>Only distinct item types count: ordering multiple units of the same type does not
 * increase the preparation time.
 */
public class PreparationTimingPolicy {

    private static final int NON_ALCOHOLIC_MINUTES_PER_TYPE = 1;
    private static final int NORMAL_ALCOHOLIC_MINUTES_PER_TYPE = 2;
    private static final int PREMIUM_ALCOHOLIC_MINUTES_PER_TYPE = 3;
    private static final int SNACK_MINUTES_PER_TYPE = 2;
    private static final int MEAL_MINUTES_PER_TYPE = 10;

    /**
     * Calculates the estimated preparation time in minutes for the given list of order items.
     *
     * @param items the items in the order (may be empty)
     * @return the estimated preparation time in minutes (≥ 0)
     */
    public int calculatePreparationTime(List<OrderItem> items) {
        int nonAlcTime = distinctTypesOf(items, ItemCategory.NON_ALCOHOLIC_BEVERAGE)
                * NON_ALCOHOLIC_MINUTES_PER_TYPE;
        int normalAlcTime = distinctTypesOf(items, ItemCategory.NORMAL_ALCOHOLIC_BEVERAGE)
                * NORMAL_ALCOHOLIC_MINUTES_PER_TYPE;
        int premiumAlcTime = distinctTypesOf(items, ItemCategory.PREMIUM_ALCOHOLIC_BEVERAGE)
                * PREMIUM_ALCOHOLIC_MINUTES_PER_TYPE;
        int snackTime = distinctTypesOf(items, ItemCategory.SNACK)
                * SNACK_MINUTES_PER_TYPE;
        int mealTime = distinctTypesOf(items, ItemCategory.MEAL)
                * MEAL_MINUTES_PER_TYPE;

        if (mealTime > 0) {
            // Beverages are prepared in parallel with meals:
            // add only the contribution of the beverage category that takes longest.
            int maxBeverageTime = Math.max(Math.max(nonAlcTime, normalAlcTime), premiumAlcTime);
            return mealTime + maxBeverageTime + snackTime;
        }

        return nonAlcTime + normalAlcTime + premiumAlcTime + snackTime;
    }

    private int distinctTypesOf(List<OrderItem> items, ItemCategory category) {
        return (int) items.stream()
                .filter(item -> item.getCategory() == category)
                .map(OrderItem::getType)
                .distinct()
                .count();
    }
}
