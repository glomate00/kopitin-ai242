package ua.opnu.labwork2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.request.CustomerCreateRequest;
import ua.opnu.labwork2.dto.request.CustomerUpdateRequest;
import ua.opnu.labwork2.dto.response.CustomerResponse;
import ua.opnu.labwork2.dto.response.DeliveryOrderResponse;
import ua.opnu.labwork2.entity.Customer;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.mapper.EntityMapper;
import ua.opnu.labwork2.repository.CustomerRepository;
import ua.opnu.labwork2.repository.DeliveryOrderRepository;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final DeliveryOrderRepository orderRepository;
    private final EntityMapper mapper;

    public CustomerService(CustomerRepository customerRepository,
                           DeliveryOrderRepository orderRepository,
                           EntityMapper mapper) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.mapper = mapper;
    }

    public CustomerResponse create(CustomerCreateRequest request) {
        // БП-1: унікальність email
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                "Клієнт з email '" + request.getEmail() + "' вже існує");
        }
        Customer customer = new Customer(
            request.getFirstName().strip(),
            request.getLastName().strip(),
            request.getEmail().toLowerCase().strip(),
            request.getPhone()
        );
        return mapper.toCustomerResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream()
            .map(mapper::toCustomerResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return mapper.toCustomerResponse(getCustomerOrThrow(id));
    }

    public CustomerResponse update(Long id, CustomerUpdateRequest request) {
        Customer existing = getCustomerOrThrow(id);

        // БП-1: унікальність email при оновленні (для інших записів)
        if (customerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new DuplicateResourceException(
                "Клієнт з email '" + request.getEmail() + "' вже існує");
        }

        existing.setFirstName(request.getFirstName().strip());
        existing.setLastName(request.getLastName().strip());
        existing.setEmail(request.getEmail().toLowerCase().strip());
        existing.setPhone(request.getPhone());
        return mapper.toCustomerResponse(customerRepository.save(existing));
    }

    public void delete(Long id) {
        Customer customer = getCustomerOrThrow(id);
        // БП-4: не можна видалити клієнта з активними замовленнями
        if (orderRepository.customerHasActiveOrders(id)) {
            throw new ConflictOperationException(
                "Неможливо видалити клієнта id=" + id + ": є активні замовлення");
        }
        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public List<DeliveryOrderResponse> findOrdersByCustomer(Long customerId) {
        getCustomerOrThrow(customerId);
        return orderRepository.findByCustomerId(customerId).stream()
            .map(mapper::toDeliveryOrderResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> search(String query) {
        return customerRepository.searchByQuery(query).stream()
            .map(mapper::toCustomerResponse).toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return customerRepository.countAll();
    }

    // ── Helpers ──────────────────────────────────────────────
    public Customer getCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Клієнт", id));
    }
}
