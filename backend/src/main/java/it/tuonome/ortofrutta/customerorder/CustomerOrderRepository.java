package it.tuonome.ortofrutta.customerorder;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    /** Locks the order row while changing its state so two operators cannot complete it twice. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CustomerOrder o where o.id = :id")
    Optional<CustomerOrder> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer"})
    List<CustomerOrder> findByStatusInOrderByPickupDateAscIdAsc(Collection<CustomerOrderStatus> statuses);

    /** Storico: solo le più recenti (pagina richiesta), non tutta la tabella. */
    @EntityGraph(attributePaths = {"customer"})
    List<CustomerOrder> findAllByOrderByPickupDateDescIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "lines", "lines.product"})
    List<CustomerOrder> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
