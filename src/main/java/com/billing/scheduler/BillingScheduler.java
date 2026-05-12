package com.billing.scheduler;

import com.billing.entity.*;
import com.billing.enums.*;
import com.billing.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class BillingScheduler {
    
    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    @SuppressWarnings("unused")
	private final PaymentRepository paymentRepository;
    
    @Scheduled(cron = "0 0 0 * * *") // Run daily at midnight
    @Transactional
    public void processExpiringSubscriptions() {
        log.info("Processing expiring subscriptions...");
        
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(7);
        
        // Fix: Pass all 3 parameters - start, end, and status
        List<Subscription> expiringSubscriptions = subscriptionRepository
            .findExpiringSubscriptions(start, end, SubscriptionStatus.ACTIVE);
        
        for (Subscription subscription : expiringSubscriptions) {
            log.info("Subscription {} expiring on {}", 
                subscription.getSubscriptionNumber(), subscription.getEndDate());
            
            if (subscription.getAutoRenew()) {
                generateInvoiceForRenewal(subscription);
            }
        }
    }
    
    @Scheduled(cron = "0 0 12 * * *") // Run daily at noon
    @Transactional
    public void processOverdueInvoices() {
        log.info("Processing overdue invoices...");
        
        List<Invoice> overdueInvoices = invoiceRepository
            .findByDueDateBeforeAndStatus(LocalDateTime.now(), InvoiceStatus.UNPAID);
        
        for (Invoice invoice : overdueInvoices) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
            invoiceRepository.save(invoice);
            log.info("Invoice {} marked as overdue", invoice.getInvoiceNumber());
        }
    }
    
    private void generateInvoiceForRenewal(Subscription subscription) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setSubscription(subscription);
        invoice.setAmount(subscription.getPlan().getPrice());
        
        // Calculate tax (e.g., 10% tax)
        BigDecimal taxAmount = subscription.getPlan().getPrice().multiply(new BigDecimal("0.10"));
        invoice.setTaxAmount(taxAmount);
        
        // Calculate discount (e.g., 5% discount for auto-renewal)
        BigDecimal discountAmount = subscription.getPlan().getPrice().multiply(new BigDecimal("0.05"));
        invoice.setDiscountAmount(discountAmount);
        
        BigDecimal totalAmount = subscription.getPlan().getPrice()
            .add(taxAmount)
            .subtract(discountAmount);
        invoice.setTotalAmount(totalAmount);
        
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setDueDate(LocalDateTime.now().plusDays(15));
        
        invoiceRepository.save(invoice);
        log.info("Generated renewal invoice {} for subscription {}", 
            invoice.getInvoiceNumber(), subscription.getSubscriptionNumber());
    }
    
    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4);
    }
}