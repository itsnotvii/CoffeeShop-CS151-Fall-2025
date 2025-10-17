import menu.MenuItem;
import people.Barista;
import people.Customer;
import exceptions.InvalidOrderException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InstanceLimitTest {

    @Test
    void testCustomerInstanceLimit() {
        for (int i = 0; i < Customer.MAX_CUSTOMERS; i++) {
            new Customer(String.format("Customer %s", i), "1234567890");
        }

        Exception e = assertThrows(IllegalStateException.class,
                () -> new Customer("Customer 101", "1234567890"));
        assertTrue(e.getMessage().contains("Cannot create more than"));
    }

    @Test
    void testBaristaInstanceLimit() {
        for (int i = 0; i < Barista.MAX_BARISTAS; i++) {
            new Barista(String.format("Barista %s", i), "1234567890", "EMP" + i, "Morning");
        }

        Exception e = assertThrows(IllegalStateException.class,
                () -> new Barista("Barista 101", "1234567890", "EMP101", "Morning"));
        assertTrue(e.getMessage().contains("Cannot create more than"));
    }

    @Test
    void testMenuItemInstanceLimit() {
        for (int i = 0; i < MenuItem.MAX_MENU_ITEMS; i++) {
            new MenuItem(String.format("Item %s | Description %s", i, i), 1.0 + i);
        }

        Exception e = assertThrows(InvalidOrderException.class,
                () -> new MenuItem("ExtraItem 101", "This should not be allowed", 101.0));
        assertTrue(e.getMessage().contains("menu capacity reached"));
    }
}
