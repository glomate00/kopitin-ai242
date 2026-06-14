package ua.opnu.labwork2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.service.CourierService;
import ua.opnu.labwork2.service.CustomerService;
import ua.opnu.labwork2.service.DeliveryOrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final DeliveryOrderService orderService;
    private final CustomerService customerService;
    private final CourierService courierService;

    public AnalyticsController(DeliveryOrderService orderService,
                               CustomerService customerService,
                               CourierService courierService) {
        this.orderService = orderService;
        this.customerService = customerService;
        this.courierService = courierService;
    }

    @GetMapping("/orders/count")
    public ResponseEntity<Map<String, Long>> getOrdersCount() {
        return ResponseEntity.ok(Map.of("totalOrders", orderService.countAll()));
    }

    @GetMapping("/customers/count")
    public ResponseEntity<Map<String, Long>> getCustomersCount() {
        return ResponseEntity.ok(Map.of("totalCustomers", customerService.count()));
    }

    @GetMapping("/orders/active")
    public ResponseEntity<Map<String, Long>> getActiveOrders() {
        return ResponseEntity.ok(Map.of("activeOrders", orderService.countActive()));
    }

    @GetMapping("/orders/completed")
    public ResponseEntity<Map<String, Long>> getCompletedOrders() {
        return ResponseEntity.ok(Map.of("completedOrders", orderService.countCompleted()));
    }

    @GetMapping("/couriers/workload")
    public ResponseEntity<List<Map<String, Object>>> getCouriersWorkload() {
        return ResponseEntity.ok(orderService.getCouriersWorkload());
    }
}
