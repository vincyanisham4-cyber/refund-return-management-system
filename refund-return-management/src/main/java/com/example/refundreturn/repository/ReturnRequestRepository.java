package com.example.refundreturn.repository;

import com.example.refundreturn.entity.ReturnItem;
import com.example.refundreturn.entity.ReturnRequest;
import com.example.refundreturn.enums.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    @Query("""
           select r from ReturnRequest r
           where (:customerId is null or r.order.customerId = :customerId)
             and (:status is null or r.status = :status)
           """)
    List<ReturnRequest> search(@Param("customerId") Long customerId, @Param("status") ReturnStatus status);

    /**
     * Used to prevent duplicate active return requests for the same order
     * item — "active" meaning not REJECTED/CLOSED.
     */
    @Query("""
           select ri from ReturnItem ri
           where ri.orderItem.id = :orderItemId
             and ri.returnRequest.status not in (com.example.refundreturn.enums.ReturnStatus.REJECTED,
                                                  com.example.refundreturn.enums.ReturnStatus.CLOSED)
           """)
    List<ReturnItem> findActiveReturnItemsForOrderItem(@Param("orderItemId") Long orderItemId);

    Optional<ReturnRequest> findById(Long id);
}
