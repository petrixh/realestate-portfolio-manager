package com.example.domain;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AlertService {
    private final AlertRepository alerts;
    private final LeaseRepository leases;
    private final RentPaymentRepository rentPayments;
    private final TenantRepository tenants;

    public AlertService(AlertRepository alerts, LeaseRepository leases,
                        RentPaymentRepository rentPayments, TenantRepository tenants) {
        this.alerts = alerts;
        this.leases = leases;
        this.rentPayments = rentPayments;
        this.tenants = tenants;
    }

    /** Recompute alerts: avoids duplicates for the same (type, leaseId). */
    public void regenerate() {
        LocalDate today = LocalDate.now();
        Set<String> existing = alerts.findAll().stream()
                .map(a -> a.getType() + ":" + a.getLeaseId())
                .collect(Collectors.toSet());

        for (Lease lease : leases.findAll()) {
            if (lease.getEndDate() != null
                    && !today.isAfter(lease.getEndDate())
                    && ChronoUnit.DAYS.between(today, lease.getEndDate()) <= 30) {
                add(Alert.Type.LEASE_EXPIRING, lease, existing,
                        "Lease " + safeNum(lease) + " expires on " + lease.getEndDate());
            }
            if (lease.getRenewalDeadlineDate() != null
                    && !today.isAfter(lease.getRenewalDeadlineDate())
                    && ChronoUnit.DAYS.between(today, lease.getRenewalDeadlineDate()) <= 90) {
                add(Alert.Type.RENEWAL_DEADLINE, lease, existing,
                        "Renewal deadline for lease " + safeNum(lease)
                                + " is on " + lease.getRenewalDeadlineDate());
            }
        }

        for (RentPayment payment : rentPayments.findAll()) {
            if (payment.getPaidDate() == null
                    && payment.getDueDate() != null
                    && today.isAfter(payment.getDueDate())) {
                if (existing.contains(Alert.Type.RENT_OVERDUE + ":" + payment.getLeaseId())) continue;
                Alert alert = new Alert(Alert.Type.RENT_OVERDUE, payment.getLeaseId(),
                        "Overdue rent payment of $" + payment.getRentAmount()
                                + " (due " + payment.getDueDate() + ")");
                alerts.save(alert);
                existing.add(Alert.Type.RENT_OVERDUE + ":" + payment.getLeaseId());
            }
        }
    }

    private void add(Alert.Type type, Lease lease, Set<String> existing, String message) {
        String key = type + ":" + lease.getId();
        if (existing.contains(key)) return;
        alerts.save(new Alert(type, lease.getId(), message));
        existing.add(key);
    }

    private String safeNum(Lease lease) {
        return lease.getLeaseNumber() != null ? lease.getLeaseNumber() : "#" + lease.getId();
    }

    public List<Alert> unread() {
        regenerate();
        return alerts.findUnread();
    }

    public List<Alert> all() {
        regenerate();
        return alerts.findAllOrdered();
    }

    public void markRead(Long id) {
        alerts.findById(id).ifPresent(a -> { a.setRead(true); alerts.save(a); });
    }
}
