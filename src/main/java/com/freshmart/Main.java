package com.freshmart;

import com.freshmart.customer.CustomerManager;
import com.freshmart.inventory.InventoryManager;
import com.freshmart.order.OrderManager;
import com.freshmart.ui.LoginFrame;
import com.freshmart.ui.theme.Theme;
import com.freshmart.util.SeedDataLoader;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        Theme.installFonts();
        UIManager.put("ToolTip.font", Theme.regular(12.5f));

        InventoryManager inventoryManager = new InventoryManager();
        SeedDataLoader.load(inventoryManager);
        CustomerManager customerManager = new CustomerManager();
        OrderManager orderManager = new OrderManager();

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(inventoryManager, customerManager, orderManager);
            loginFrame.setVisible(true);
        });
    }
}
