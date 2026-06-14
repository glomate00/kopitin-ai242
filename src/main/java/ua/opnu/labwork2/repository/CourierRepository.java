package ua.opnu.labwork2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.entity.Courier;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourierRepository extends JpaRepository<Courier, Long> {

    Optional<Courier> findByPhone(String phone);

    @Query("SELECT c FROM Courier c WHERE " +
           "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.lastName)  LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.phone)     LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.vehicleType) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Courier> searchByQuery(@Param("q") String query);

    @Query("SELECT COUNT(c) FROM Courier c")
    long countAll();
}
