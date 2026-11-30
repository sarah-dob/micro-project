package at.htl.workloads.order;

import at.htl.model.restaurantorder.RestaurantOrderDTO;
import at.htl.model.restaurantorder.RestaurantOrderRequest;
import at.htl.workloads.customer.Customer;
import at.htl.workloads.customer.CustomerRepositoryImpl;
import at.htl.workloads.employee.Employee;
import at.htl.workloads.employee.EmployeeRepositoryImpl;
import at.htl.workloads.restauranttable.RestaurantTable;
import at.htl.workloads.restauranttable.RestaurantTableRepositoryImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
@Transactional
public class RestaurantOrderServiceImpl implements RestaurantOrderService{

    private final RestaurantOrderRepositoryImpl restaurantOrderRepository;
    private final RestaurantTableRepositoryImpl restaurantTableRepository;
    private final EmployeeRepositoryImpl employeeRepository;
    private final CustomerRepositoryImpl customerRepository;
    private final RestaurantOrderMapper restaurantOrderMapper;

    @Inject
    public RestaurantOrderServiceImpl(RestaurantOrderRepositoryImpl restaurantOrderRepository, RestaurantTableRepositoryImpl restaurantTableRepository,
                                         EmployeeRepositoryImpl employeeRepository, CustomerRepositoryImpl customerRepository, RestaurantOrderMapper restaurantOrderMapper) {
        this.restaurantOrderRepository = restaurantOrderRepository;
        this.restaurantTableRepository = restaurantTableRepository;
        this.employeeRepository = employeeRepository;
        this.customerRepository = customerRepository;
        this.restaurantOrderMapper = restaurantOrderMapper;
    }


    @Override
    public RestaurantOrderDTO createOrder(RestaurantOrderRequest request) {
        RestaurantTable table = restaurantTableRepository.findById(request.tableId());
        Employee waiter = employeeRepository.findById(request.waiterId());
        Customer customer = request.customerId() == null
                ? null : customerRepository.findById(request.customerId());

        if (table == null || waiter == null
                || (request.customerId() != null && customer == null)) {
            throw new IllegalArgumentException("Tisch, Kellner oder Kunde nicht gefunden");
        }

        RestaurantOrder order = new RestaurantOrder();
        order.setCreatedAt(request.createdAt() == null
                ? LocalDateTime.now() : request.createdAt());
        order.setStatus(request.status());
        order.setTable(table);
        order.setWaiter(waiter);
        order.setCustomer(customer);

        restaurantOrderRepository.add(order);
        return restaurantOrderMapper.toDto(order);
    }

    @Override
    public List<RestaurantOrderDTO> getAllOrders() {
        return restaurantOrderRepository.findAll()
                .stream().map(restaurantOrderMapper::toDto).toList();
    }

    @Override
    public RestaurantOrderDTO getOrder(Long id) {
        RestaurantOrder order = restaurantOrderRepository.findById(id);
        return order == null ? null : restaurantOrderMapper.toDto(order);
    }

    @Override
    public RestaurantOrderDTO updateOrder(Long id, RestaurantOrderRequest request) {
        RestaurantOrder order = restaurantOrderRepository.findById(id);
        if (order == null) return null;

        RestaurantTable table = restaurantTableRepository.findById(request.tableId());
        Employee waiter = employeeRepository.findById(request.waiterId());
        Customer customer = request.customerId() == null
                ? null : customerRepository.findById(request.customerId());

        if (table == null || waiter == null
                || (request.customerId() != null && customer == null)) {
            throw new IllegalArgumentException("Tisch, Kellner oder Kunde nicht gefunden");
        }

        if (request.createdAt() != null) {
            order.setCreatedAt(request.createdAt());
        }
        order.setStatus(request.status());
        order.setTable(table);
        order.setWaiter(waiter);
        order.setCustomer(customer);

        restaurantOrderRepository.update(order);
        return restaurantOrderMapper.toDto(order);
    }

    @Override
    public void deleteOrder(Long id) {
        restaurantOrderRepository.deleteById(id);
    }

    @Override
    public List<RestaurantOrderDTO> getOrdersByTable(Long tableId) {
        return restaurantOrderRepository.findByTableId(tableId)
                .stream().map(restaurantOrderMapper::toDto).toList();
    }

    @Override
    public List<RestaurantOrderDTO> getOrdersByWaiter(Long waiterId) {
        return restaurantOrderRepository.findByWaiterId(waiterId)
                .stream().map(restaurantOrderMapper::toDto).toList();
    }

    @Override
    public List<RestaurantOrderDTO> getOrdersByCustomer(Long customerId) {
        return restaurantOrderRepository.findByCustomerId(customerId)
                .stream().map(restaurantOrderMapper::toDto).toList();
    }

    @Override
    public List<RestaurantOrderDTO> getOrdersByStatus(OrderStatus status) {
        return restaurantOrderRepository.findByStatus(status)
                .stream().map(restaurantOrderMapper::toDto).toList();
    }

    @Override
    public List<Object[]> getRevenueByWaiter(LocalDateTime from, LocalDateTime to, BigDecimal minimumRevenue) {
        return restaurantOrderRepository.findRevenueByWaiter(from, to, minimumRevenue);
    }
}
