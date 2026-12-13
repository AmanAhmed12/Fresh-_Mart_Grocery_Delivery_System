package com.freshmart.util;

import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Category;

/** Pre-populates the inventory with demo data so the app is usable immediately on launch. */
public final class SeedDataLoader {

    private SeedDataLoader() {
    }

    public static void load(InventoryManager inventoryManager) {
        inventoryManager.addProduct("Carrot (1kg)", Category.VEGETABLES, 120, 50);
        inventoryManager.addProduct("Cabbage (1kg)", Category.VEGETABLES, 150, 8);
        inventoryManager.addProduct("Pumpkin (1kg)", Category.VEGETABLES, 100, 0);
        inventoryManager.addProduct("Beetroot (1kg)", Category.VEGETABLES, 130, 25);

        inventoryManager.addProduct("Banana (1kg)", Category.FRUITS, 180, 40);
        inventoryManager.addProduct("Apple (1kg)", Category.FRUITS, 450, 5);
        inventoryManager.addProduct("Papaya (1 unit)", Category.FRUITS, 220, 0);
        inventoryManager.addProduct("Orange (1kg)", Category.FRUITS, 320, 30);

        inventoryManager.addProduct("Fresh Milk (1L)", Category.DAIRY, 420, 60);
        inventoryManager.addProduct("Cheddar Cheese (200g)", Category.DAIRY, 950, 6);
        inventoryManager.addProduct("Butter (200g)", Category.DAIRY, 680, 0);
        inventoryManager.addProduct("Yogurt (400g)", Category.DAIRY, 260, 45);

        inventoryManager.addProduct("Dish Washing Liquid (500ml)", Category.HOUSEHOLD_ESSENTIALS, 390, 35);
        inventoryManager.addProduct("Laundry Detergent (1kg)", Category.HOUSEHOLD_ESSENTIALS, 780, 9);
        inventoryManager.addProduct("Toilet Tissue (6 pack)", Category.HOUSEHOLD_ESSENTIALS, 540, 0);
        inventoryManager.addProduct("Garbage Bags (30 pcs)", Category.HOUSEHOLD_ESSENTIALS, 410, 50);
    }
}
