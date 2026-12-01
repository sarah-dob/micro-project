package at.htl.api;

import at.htl.workloads.area.Area;
import at.htl.workloads.customer.Customer;
import at.htl.workloads.employee.Employee;
import at.htl.workloads.menucategory.MenuCategory;
import at.htl.workloads.menuitem.MenuItem;
import at.htl.workloads.order.OrderStatus;
import at.htl.workloads.order.RestaurantOrder;
import at.htl.workloads.orderitem.OrderItem;
import at.htl.workloads.reservation.Reservation;
import at.htl.workloads.reservation.ReservationStatus;
import at.htl.workloads.restauranttable.RestaurantTable;
import at.htl.workloads.employee.EmployeeRole;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
class PersistenceTest {

    @Inject
    EntityManager em;

    @Test
    @Transactional
    void reservationIsStoredAndLoaded() {
        Area area = createArea();
        RestaurantTable table = createTable(907, 4, area);
        Customer customer = createCustomer();

        Reservation reservation = new Reservation();
        reservation.setCustomer(customer);
        reservation.setTable(table);
        reservation.setReservedFrom(LocalDateTime.of(2026, 12, 1, 19, 0));
        reservation.setReservedTo(LocalDateTime.of(2026, 12, 1, 21, 0));
        reservation.setPartySize(3);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        em.persist(reservation);

        em.flush();
        em.clear();

        Reservation loaded = em.find(Reservation.class, reservation.getId());
        assertEquals(ReservationStatus.CONFIRMED, loaded.getStatus());
        assertEquals("Anna", loaded.getCustomer().getFirstName());
        assertEquals(907, loaded.getTable().getTableNumber());
    }

    @Test
    @Transactional
    void orderItemIsStoredWithCompositeKey() {
        Area area = createArea();
        RestaurantTable table = createTable(908, 2, area);
        Employee waiter = createWaiter();

        MenuCategory category = new MenuCategory();
        category.setName("Test-Kategorie " + System.nanoTime());
        em.persist(category);

        MenuItem item = new MenuItem();
        item.setName("Tafelspitz");
        item.setPrice(new BigDecimal("18.50"));
        item.setAvailable(true);
        item.setCategory(category);
        em.persist(item);

        RestaurantOrder order = new RestaurantOrder();
        order.setTable(table);
        order.setWaiter(waiter);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.OPEN);
        em.persist(order);

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setMenuItem(item);
        orderItem.setQuantity(2);
        orderItem.setUnitPrice(new BigDecimal("18.50"));
        em.persist(orderItem);

        em.flush();
        em.clear();

        OrderItem loaded = em.find(OrderItem.class, orderItem.getId());
        assertEquals(2, loaded.getQuantity());
        assertEquals("Tafelspitz", loaded.getMenuItem().getName());
    }

    private Area createArea() {
        Area area = new Area();
        area.setName("Test-Bereich " + System.nanoTime());
        area.setSmokingAllowed(false);
        em.persist(area);
        return area;
    }

    private RestaurantTable createTable(int number, int seats, Area area) {
        RestaurantTable t = new RestaurantTable();
        t.setTableNumber(number);
        t.setSeats(seats);
        t.setArea(area);
        em.persist(t);
        return t;
    }

    private Customer createCustomer() {
        Customer c = new Customer();
        c.setFirstName("Anna");
        c.setLastName("Huber");
        c.setEmail("anna." + System.nanoTime() + "@example.com");
        c.setLoyaltyPoints(0);
        c.setRegisteredSince(LocalDate.now());
        em.persist(c);
        return c;
    }

    private Employee createWaiter() {
        Employee e = new Employee();
        e.setFirstName("Max");
        e.setLastName("Mustermann");
        e.setEmail("max." + System.nanoTime() + "@example.com");
        e.setRole(EmployeeRole.WAITER);
        e.setHireDate(LocalDate.of(2024, 1, 15));
        e.setHourlyWage(new BigDecimal("15.00"));
        em.persist(e);
        return e;
    }
}