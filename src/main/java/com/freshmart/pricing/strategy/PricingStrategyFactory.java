package com.freshmart.pricing.strategy;

import com.freshmart.model.Category;

import java.util.EnumMap;
import java.util.Map;

/**
 * Resolves the correct {@link PricingStrategy} for a category. Adding a new
 * category or pricing rule only requires a new strategy class and one more
 * entry here - no billing code changes.
 */
public final class PricingStrategyFactory {

    private static final Map<Category, PricingStrategy> STRATEGIES = new EnumMap<>(Category.class);

    static {
        STRATEGIES.put(Category.VEGETABLES, new VegetablePricingStrategy());
        STRATEGIES.put(Category.FRUITS, new FruitPricingStrategy());
        STRATEGIES.put(Category.DAIRY, new DairyPricingStrategy());
        STRATEGIES.put(Category.HOUSEHOLD_ESSENTIALS, new HouseholdEssentialsPricingStrategy());
    }

    private PricingStrategyFactory() {
    }

    public static PricingStrategy forCategory(Category category) {
        PricingStrategy strategy = STRATEGIES.get(category);
        if (strategy == null) {
            throw new IllegalArgumentException("No pricing strategy registered for category: " + category);
        }
        return strategy;
    }
}
