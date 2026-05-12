package com.billing.repository;

import com.billing.entity.Invoice;
import com.billing.entity.Subscription;
import com.billing.enums.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findBySubscription(Subscription subscription);
    Page<Invoice> findByStatus(InvoiceStatus status, Pageable pageable);
    List<Invoice> findByDueDateBeforeAndStatus(LocalDateTime date, InvoiceStatus status);
    long countByStatus(InvoiceStatus status);
}