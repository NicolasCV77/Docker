package com.restaurant.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests de Restaurant")
public class RestaurantTest {

    private Restaurant restaurant;

    @BeforeEach
    public void setUp() {
        restaurant = new Restaurant("La Pizzeria");
    }

    @Test
    @DisplayName("Crear restaurante con nombre válido")
    public void testCreateRestaurant() {
        assertEquals("La Pizzeria", restaurant.getName());
        assertTrue(restaurant.getMenu().isEmpty());
        assertEquals(0.0, restaurant.getTotalRevenue(), 0.001);
    }

    @Test
    @DisplayName("Agregar item válido al menú")
    public void testAddMenuItem() {
        restaurant.addMenuItem("Pizza Margherita", 12.99);
        assertEquals(1, restaurant.getMenuSize());
        assertTrue(restaurant.getMenu().get(0).contains("Pizza Margherita"));
        assertTrue(restaurant.getMenu().get(0).contains("12.99"));
    }

    @Test
    @DisplayName("Agregar múltiples items al menú")
    public void testAddMultipleMenuItems() {
        restaurant.addMenuItem("Pizza Margherita", 12.99);
        restaurant.addMenuItem("Pasta Carbonara", 10.50);
        restaurant.addMenuItem("Tiramisu", 6.99);
        assertEquals(3, restaurant.getMenuSize());
    }

    @Test
    @DisplayName("Agregar item con nombre vacío lanza excepción")
    public void testAddMenuItemEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.addMenuItem("", 10.0));
        assertThrows(IllegalArgumentException.class, () -> restaurant.addMenuItem(null, 10.0));
    }

    @Test
    @DisplayName("Agregar item con precio negativo lanza excepción")
    public void testAddMenuItemNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.addMenuItem("Pizza", -5.0));
    }

    @Test
    @DisplayName("Remover item existente del menú")
    public void testRemoveMenuItem() {
        restaurant.addMenuItem("Pizza Margherita", 12.99);
        restaurant.addMenuItem("Pasta Carbonara", 10.50);
        boolean removed = restaurant.removeMenuItem("Pizza Margherita");
        assertTrue(removed);
        assertEquals(1, restaurant.getMenuSize());
        assertFalse(restaurant.getMenu().get(0).contains("Pizza"));
    }

    @Test
    @DisplayName("Remover item inexistente retorna false")
    public void testRemoveNonExistentMenuItem() {
        restaurant.addMenuItem("Pizza", 12.99);
        boolean removed = restaurant.removeMenuItem("Pasta");
        assertFalse(removed);
        assertEquals(1, restaurant.getMenuSize());
    }

    @Test
    @DisplayName("Procesar orden actualiza ingresos correctamente")
    public void testProcessOrder() {
        restaurant.processOrder("Pizza Margherita", 12.99);
        assertEquals(12.99, restaurant.getTotalRevenue(), 0.01);
    }

    @Test
    @DisplayName("Procesar múltiples órdenes suma ingresos")
    public void testProcessMultipleOrders() {
        restaurant.processOrder("Pizza", 12.99);
        restaurant.processOrder("Pasta", 10.99);
        restaurant.processOrder("Bebida", 3.50);
        assertEquals(27.48, restaurant.getTotalRevenue(), 0.01);
    }

    @Test
    @DisplayName("Procesar orden con precio cero lanza excepción")
    public void testProcessOrderZeroPrice() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.processOrder("Pizza", 0));
    }

    @Test
    @DisplayName("Procesar orden con precio negativo lanza excepción")
    public void testProcessOrderNegativePrice() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.processOrder("Pizza", -10.0));
    }

    @Test
    @DisplayName("Procesar orden con ítem vacío lanza excepción")
    public void testProcessOrderEmptyItem() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.processOrder("", 10.0));
    }

    @Test
    @DisplayName("Contar órdenes procesadas")
    public void testGetOrderCount() {
        restaurant.processOrder("Orden 1", 10.0);
        restaurant.processOrder("Orden 2", 20.0);
        assertEquals(3, restaurant.getOrderCount());
    }

    @Test
    @DisplayName("Resetear ingresos")
    public void testResetRevenue() {
        restaurant.processOrder("Pizza", 12.99);
        restaurant.resetRevenue();
        assertEquals(0.0, restaurant.getTotalRevenue(), 0.01);
    }

    @Test
    @DisplayName("Crear reserva válida")
    public void testMakeReservation() {
        restaurant.makeReservation("Juan Pérez", 4, "2024-12-25 19:00");
        assertEquals(1, restaurant.getReservationCount());
        assertTrue(restaurant.getReservations().get(0).contains("Juan Pérez"));
        assertTrue(restaurant.getReservations().get(0).contains("4 personas"));
    }

    @Test
    @DisplayName("Crear múltiples reservas")
    public void testMakeMultipleReservations() {
        restaurant.makeReservation("Cliente 1", 2, "2024-12-25 18:00");
        restaurant.makeReservation("Cliente 2", 4, "2024-12-25 19:00");
        restaurant.makeReservation("Cliente 3", 6, "2024-12-25 20:00");
        assertEquals(3, restaurant.getReservationCount());
    }

    @Test
    @DisplayName("Crear reserva con nombre vacío lanza excepción")
    public void testMakeReservationEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.makeReservation("", 4, "2024-12-25 19:00"));
    }

    @Test
    @DisplayName("Crear reserva con tamaño inválido lanza excepción")
    public void testMakeReservationInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.makeReservation("Juan", 0, "2024-12-25 19:00"));
        assertThrows(IllegalArgumentException.class, () -> restaurant.makeReservation("Juan", -2, "2024-12-25 19:00"));
    }

    @Test
    @DisplayName("Crear reserva sin fecha lanza excepción")
    public void testMakeReservationNoDateTime() {
        assertThrows(IllegalArgumentException.class, () -> restaurant.makeReservation("Juan", 4, ""));
    }

    @Test
    @DisplayName("Cancelar reserva existente")
    public void testCancelReservation() {
        restaurant.makeReservation("Juan Pérez", 4, "2024-12-25 19:00");
        restaurant.makeReservation("Mara López", 2, "2024-12-25 20:00");
        boolean cancelled = restaurant.cancelReservation("Juan Pérez");
        assertTrue(cancelled);
        assertEquals(1, restaurant.getReservationCount());
    }

    @Test
    @DisplayName("Cancelar reserva inexistente retorna false")
    public void testCancelNonExistentReservation() {
        restaurant.makeReservation("Juan", 4, "2024-12-25 19:00");
        boolean cancelled = restaurant.cancelReservation("Pedro");
        assertFalse(cancelled);
        assertEquals(1, restaurant.getReservationCount());
    }

    // Tests opcionales para métodos estadísticos etc. podrían agregarse aquí
}
