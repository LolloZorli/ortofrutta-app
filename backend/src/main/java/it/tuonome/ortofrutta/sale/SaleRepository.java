package it.tuonome.ortofrutta.sale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    /** Locks a sale while it is being voided, preventing concurrent duplicate stock restoration. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Sale s where s.id = :id")
    Optional<Sale> findByIdForUpdate(@Param("id") Long id);

    Page<Sale> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    Page<Sale> findByCreatedByOrderByCreatedAtDescIdDesc(String createdBy, Pageable pageable);
    List<Sale> findAllByCustomerIdAndStatusOrderByCreatedAtDesc(Long customerId, SaleStatus status);
}
