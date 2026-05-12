package com.billing.service;

import com.billing.entity.AuditLog;
import com.billing.entity.User;
import com.billing.repository.AuditLogRepository;
import com.billing.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Service
public class AuditService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Method with 5 parameters (used in your code)
    public void log(String action, String entityType, Long entityId, String oldValue, String newValue) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setOldValue(oldValue);
        auditLog.setNewValue(newValue);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        // Get current user from security context (you can implement this)
        // For now, set a default user or implement authentication
        setCurrentUser(auditLog);
        
        // Get IP address and user agent
        setRequestDetails(auditLog);
        
        auditLogRepository.save(auditLog);
    }
    
    // Overloaded method with different parameters
    public void log(String action, String entityType, Long entityId, String newValue) {
        log(action, entityType, entityId, null, newValue);
    }
    
    // Method with user parameter
    public void log(String action, String entityType, Long entityId, User user, String oldValue, String newValue) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setUser(user);
        auditLog.setOldValue(oldValue);
        auditLog.setNewValue(newValue);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        setRequestDetails(auditLog);
        auditLogRepository.save(auditLog);
    }
    
    // Method for logging with just action and details
    public void log(String action, String details) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setNewValue(details);
        auditLog.setCreatedAt(LocalDateTime.now());
        
        setCurrentUser(auditLog);
        setRequestDetails(auditLog);
        auditLogRepository.save(auditLog);
    }
    
    private void setCurrentUser(AuditLog auditLog) {
        // TODO: Implement this based on your security context
        // For now, get a default admin user or implement Spring Security
        try {
            // If you have Spring Security, you can get current user like this:
            // Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            // String email = auth.getName();
            // User user = userRepository.findByEmail(email).orElse(null);
            // auditLog.setUser(user);
            
            // Temporary: Set a default user (remove this in production)
            userRepository.findById(1L).ifPresent(auditLog::setUser);
        } catch (Exception e) {
            // Log error but don't fail the audit
            System.err.println("Could not set current user for audit: " + e.getMessage());
        }
    }
    
    private void setRequestDetails(AuditLog auditLog) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                auditLog.setIpAddress(getClientIp(request));
                auditLog.setUserAgent(request.getHeader("User-Agent"));
            }
        } catch (Exception e) {
            // Ignore if not in web context
        }
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        return ipAddress;
    }
}