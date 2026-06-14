package ua.opnu.labwork2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.entity.DeliveryOrder;
import ua.opnu.labwork2.enums.DeliveryStatus;

import java.util.List;

@Repository
public interface DeliveryOrderRepository extends JpaRepository<DeliveryOrder, Long> {

    List<DeliveryOrder> findByStatus(DeliveryStatus status);

    List<DeliveryOrder> findByCustomerId(Long customerId);

    @Query("SELECT o FROM DeliveryOrder o JOIN o.couriers c WHERE c.id = :courierId")
    List<DeliveryOrder> findByCourierId(@Param("courierId") Long courierId);

    @Query("SELECT COUNT(o) > 0 FROM DeliveryOrder o WHERE o.customer.id = :customerId " +
           "AND o.status IN ('PENDING','CONFIRMED','IN_PROGRESS')")
    boolean customerHasActiveOrders(@Param("customerId") Long customerId);

    @Query("SELECT COUNT(o) > 0 FROM DeliveryOrder o JOIN o.couriers c WHERE c.id = :courierId " +
           "AND o.status IN ('PENDING','CONFIRMED','IN_PROGRESS')")
    boolean courierHasActiveOrders(@Param("courierId") Long courierId);

    @Query("SELECT o FROM DeliveryOrder o WHERE " +
           "LOWER(o.deliveryAddress) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(CAST(o.status AS string)) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<DeliveryOrder> searchByQuery(@Param("q") String query);

    @Query("SELECT COUNT(o) FROM DeliveryOrder o")
    long countAll();

    @Query("SELECT COUNT(o) FROM DeliveryOrder o WHERE o.status IN ('PENDING','CONFIRMED','IN_PROGRESS')")
    long countActive();

    @Query("SELECT COUNT(o) FROM DeliveryOrder o WHERE o.status = 'DELIVERED'")
    long countCompleted();
}
