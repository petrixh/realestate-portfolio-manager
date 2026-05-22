package com.example.domain;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LeaseService {
    private final LeaseRepository leases;
    private final RentPaymentRepository rentPayments;

    public LeaseService(LeaseRepository leases, RentPaymentRepository rentPayments) {
        this.leases = leases;
        this.rentPayments = rentPayments;
    }

    public Lease save(Lease lease) {
        if (lease.getPropertyId() == null || lease.getTenantId() == null) {
            throw new IllegalArgumentException("Lease must be linked to both a property and a tenant");
        }
        if (lease.getStartDate() != null && lease.getEndDate() != null
                && !lease.getEndDate().isAfter(lease.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        if (lease.getRenewalDeadlineDate() != null && lease.getEndDate() != null
                && lease.getRenewalDeadlineDate().isAfter(lease.getEndDate())) {
            throw new IllegalArgumentException("Renewal deadline cannot be after the lease end date");
        }
        lease.setStatus(lease.computeStatus(LocalDate.now()));
        boolean isNew = lease.getId() == null;
        Lease saved = leases.save(lease);
        if (isNew) {
            generateRentSchedule(saved);
        }
        return saved;
    }

    /** Generate scheduled rent payments from start to end date based on frequency. */
    public void generateRentSchedule(Lease lease) {
        if (lease.getStartDate() == null || lease.getEndDate() == null) return;
        LocalDate due = lease.getStartDate();
        while (!due.isAfter(lease.getEndDate())) {
            RentPayment payment = new RentPayment(lease.getId(), lease.periodicRentAmount(), due);
            payment.setStatus(payment.computeStatus(LocalDate.now()));
            rentPayments.save(payment);
            due = switch (lease.getRentFrequency()) {
                case MONTHLY -> due.plusMonths(1);
                case QUARTERLY -> due.plusMonths(3);
                case ANNUALLY -> due.plusYears(1);
            };
        }
    }

    public List<Lease> findAll() {
        List<Lease> all = leases.findAll();
        LocalDate today = LocalDate.now();
        all.forEach(l -> l.setStatus(l.computeStatus(today)));
        return all;
    }

    public Lease findById(Long id) {
        Lease l = leases.findById(id).orElseThrow();
        l.setStatus(l.computeStatus(LocalDate.now()));
        return l;
    }

    public void delete(Long id) {
        leases.deleteById(id);
        rentPayments.deleteWhere(p -> id.equals(p.getLeaseId()));
    }
}
