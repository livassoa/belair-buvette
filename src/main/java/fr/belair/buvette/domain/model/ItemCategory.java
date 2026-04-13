package fr.belair.buvette.domain.model;

/**
 * Category of an item that can be ordered at the buvette.
 * Each category has a distinct preparation time contribution per distinct type.
 */
public enum ItemCategory {
    /** Non-alcoholic beverage: 1 min per distinct type */
    NON_ALCOHOLIC_BEVERAGE,
    /** Normal alcoholic beverage (e.g. beer, wine): 2 min per distinct type */
    NORMAL_ALCOHOLIC_BEVERAGE,
    /** Premium alcoholic beverage (e.g. cocktail, whisky): 3 min per distinct type */
    PREMIUM_ALCOHOLIC_BEVERAGE,
    /** Snack (e.g. chips, nuts): 2 min per distinct type */
    SNACK,
    /** Meal (e.g. sandwich, burger): 10 min per distinct type */
    MEAL
}
