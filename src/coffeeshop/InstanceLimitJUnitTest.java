package coffeeshop;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class InstanceLimitJUnitTest {

    @Test
    @DisplayName("Customer class should allow exactly 100 instances and reject the 101st")
    void testCustomerInstanceLimit() {
        int currentCount = Customer.getInstanceCount();
        int remainingCapacity = Customer.getRemainingCapacity();
        
        Customer[] customers = new Customer[remainingCapacity];
        
        for (int i = 0; i < remainingCapacity; i++) {
            customers[i] = new Customer("TestCustomer" + i, "1234567890");
            assertEquals(currentCount + i + 1, Customer.getInstanceCount(), 
                "Instance count should increment correctly");
        }
        
        assertEquals(Customer.MAX_CUSTOMERS, Customer.getInstanceCount());
        assertEquals(0, Customer.getRemainingCapacity());
        
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            new Customer("ExcessCustomer", "1234567890");
        }, "Should throw IllegalStateException when limit exceeded");
        
        assertTrue(exception.getMessage().contains("Cannot create more than") && 
                  exception.getMessage().contains("persons"),
            "Exception message should indicate limit exceeded");
    }

    @Test
    @DisplayName("Barista class should allow exactly 100 instances and reject the 101st")
    void testBaristaInstanceLimit() {
        int currentCount = Barista.getInstanceCount();
        int remainingCapacity = Barista.getRemainingCapacity();
        
        Barista[] baristas = new Barista[remainingCapacity];
        String[] shifts = {"Morning", "Afternoon", "Evening", "Night"};
        
        for (int i = 0; i < remainingCapacity; i++) {
            String shift = shifts[i % shifts.length];
            String empId = "EMP" + String.format("%03d", currentCount + i);
            baristas[i] = new Barista("TestBarista" + i, "1234567890", empId, shift);
            assertEquals(currentCount + i + 1, Barista.getInstanceCount(), 
                "Instance count should increment correctly");
        }
        
        assertEquals(Barista.MAX_BARISTAS, Barista.getInstanceCount());
        assertEquals(0, Barista.getRemainingCapacity());
        
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            new Barista("ExcessBarista", "1234567890", "EXCESS", "Morning");
        }, "Should throw IllegalStateException when limit exceeded");
        
        assertTrue(exception.getMessage().contains("Cannot create more than " + Barista.MAX_BARISTAS + " baristas"),
            "Exception message should indicate barista limit exceeded");
    }

    @Test
    @DisplayName("MenuItem class should allow exactly 100 instances and reject the 101st")
    void testMenuItemInstanceLimit() {
        MenuItem[] menuItems = new MenuItem[MenuItem.MAX_MENU_ITEMS];
        String[] categories = {"Coffee", "Tea", "Pastry", "Sandwich", "Salad"};
        
        for (int i = 0; i < MenuItem.MAX_MENU_ITEMS; i++) {
            String category = categories[i % categories.length];
            String name = category + "Item" + i;
            String description = "Test " + category.toLowerCase() + " item " + i;
            double price = 1.0 + (i * 0.1);
            menuItems[i] = new MenuItem(name, description, price);
        }
        
        InvalidOrderException exception = assertThrows(InvalidOrderException.class, () -> {
            new MenuItem("ExcessItem", "This should not be allowed", 99.99);
        }, "Should throw InvalidOrderException when limit exceeded");
        
        assertTrue(exception.getMessage().contains("menu capacity reached") && 
                  exception.getMessage().contains("max"),
            "Exception message should indicate menu capacity reached");
    }

    @Test
    @DisplayName("Instance counts should remain consistent after failed creation attempts")
    void testInstanceCountConsistency() {
        int initialCustomerCount = Customer.getInstanceCount();
        int initialBaristaCount = Barista.getInstanceCount();
        
        try {
            new Customer("TestCustomer", "1234567890");
        } catch (IllegalStateException e) {
        }
        
        try {
            new Barista("TestBarista", "1234567890", "TEST", "Morning");
        } catch (IllegalStateException e) {
        }
        
        int finalCustomerCount = Customer.getInstanceCount();
        int finalBaristaCount = Barista.getInstanceCount();
        
        assertTrue(finalCustomerCount >= initialCustomerCount, 
            "Customer count should not decrease");
        assertTrue(finalCustomerCount <= initialCustomerCount + 1, 
            "Customer count should not increase by more than 1");
        assertTrue(finalBaristaCount >= initialBaristaCount, 
            "Barista count should not decrease");
        assertTrue(finalBaristaCount <= initialBaristaCount + 1, 
            "Barista count should not increase by more than 1");
    }
}