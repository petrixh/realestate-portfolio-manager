package com.example.domain;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {
    private final PropertyRepository properties;
    private final TenantRepository tenants;
    private final LeaseService leaseService;
    private final RentPaymentRepository rentPayments;
    private final CAMReconciliationRepository camRepo;
    private final MaintenanceRequestRepository maintenance;
    private final DocumentRepository documents;
    private final AlertService alerts;

    public DataSeeder(PropertyRepository properties, TenantRepository tenants,
                      LeaseService leaseService, RentPaymentRepository rentPayments,
                      CAMReconciliationRepository camRepo,
                      MaintenanceRequestRepository maintenance,
                      DocumentRepository documents, AlertService alerts) {
        this.properties = properties;
        this.tenants = tenants;
        this.leaseService = leaseService;
        this.rentPayments = rentPayments;
        this.camRepo = camRepo;
        this.maintenance = maintenance;
        this.documents = documents;
        this.alerts = alerts;
    }

    @Override
    public void run(String... args) {
        if (properties.count() > 0) return;

        Property p1 = properties.save(new Property("Harbor Point Plaza",
                "1200 Harbor Blvd", "Stamford", "CT", "06902", 24000));
        Property p2 = properties.save(new Property("Innovation Square",
                "455 Tech Drive", "Cambridge", "MA", "02142", 18500));
        Property p3 = properties.save(new Property("Riverfront Commons",
                "78 Riverside Rd", "Portland", "OR", "97204", 32000));

        Tenant t1 = tenants.save(new Tenant("Acme Logistics LLC",
                "ops@acmelogistics.com", "+1-203-555-0140", "Logistics"));
        Tenant t2 = tenants.save(new Tenant("Bluepine Software",
                "hello@bluepine.io", "+1-617-555-0188", "Software"));
        Tenant t3 = tenants.save(new Tenant("Northwest Coffee Roasters",
                "office@nwcoffee.co", "+1-503-555-0117", "Food & Beverage"));
        Tenant t4 = tenants.save(new Tenant("Vector Biolabs",
                "admin@vectorbio.com", "+1-617-555-0124", "Biotech"));

        LocalDate today = LocalDate.now();

        Lease l1 = new Lease();
        l1.setLeaseNumber("LSE-1001");
        l1.setPropertyId(p1.getId());
        l1.setTenantId(t1.getId());
        l1.setStartDate(today.minusYears(2));
        l1.setEndDate(today.plusYears(1).minusMonths(2));
        l1.setRenewalDeadlineDate(today.plusMonths(8));
        l1.setAnnualRent(new BigDecimal("84000"));
        l1.setRentFrequency(Lease.RentFrequency.MONTHLY);
        l1.setNotes("Anchor tenant, ground floor warehouse space.");
        leaseService.save(l1);

        Lease l2 = new Lease();
        l2.setLeaseNumber("LSE-1002");
        l2.setPropertyId(p2.getId());
        l2.setTenantId(t2.getId());
        l2.setStartDate(today.minusYears(1));
        l2.setEndDate(today.plusDays(20)); // expiring soon -> alert
        l2.setRenewalDeadlineDate(today.plusDays(10));
        l2.setAnnualRent(new BigDecimal("120000"));
        l2.setRentFrequency(Lease.RentFrequency.MONTHLY);
        l2.setNotes("Open-plan office, 4th floor.");
        leaseService.save(l2);

        Lease l3 = new Lease();
        l3.setLeaseNumber("LSE-1003");
        l3.setPropertyId(p3.getId());
        l3.setTenantId(t3.getId());
        l3.setStartDate(today.minusMonths(6));
        l3.setEndDate(today.plusYears(3));
        l3.setRenewalDeadlineDate(today.plusYears(2).plusMonths(9));
        l3.setAnnualRent(new BigDecimal("48000"));
        l3.setRentFrequency(Lease.RentFrequency.MONTHLY);
        leaseService.save(l3);

        Lease l4 = new Lease();
        l4.setLeaseNumber("LSE-1004");
        l4.setPropertyId(p2.getId());
        l4.setTenantId(t4.getId());
        l4.setStartDate(today.minusMonths(8));
        l4.setEndDate(today.plusYears(2));
        l4.setRenewalDeadlineDate(today.plusYears(1).plusMonths(9));
        l4.setAnnualRent(new BigDecimal("156000"));
        l4.setRentFrequency(Lease.RentFrequency.QUARTERLY);
        leaseService.save(l4);

        // Mark some payments as paid, leave one as overdue to drive alerts.
        var paymentsForL1 = rentPayments.findWhere(p -> p.getLeaseId().equals(l1.getId()));
        int paid = 0;
        for (RentPayment payment : paymentsForL1) {
            if (payment.getDueDate().isBefore(today.minusDays(45)) && paid < 20) {
                payment.setPaidDate(payment.getDueDate().plusDays(2));
                payment.setStatus(RentPayment.Status.PAID);
                rentPayments.save(payment);
                paid++;
            } else if (payment.getDueDate().isBefore(today)) {
                payment.setStatus(RentPayment.Status.OVERDUE);
                rentPayments.save(payment);
                break;
            }
        }

        // CAM reconciliations.
        CAMReconciliation cam = new CAMReconciliation();
        cam.setLeaseId(l1.getId());
        cam.setFiscalYear(today.getYear() - 1);
        cam.setEstimatedCharges(new BigDecimal("12000"));
        cam.setActualCharges(new BigDecimal("13450"));
        cam.recalcBalance();
        cam.setStatus(CAMReconciliation.Status.COMPLETED);
        cam.setReconciliationDate(today.minusMonths(2));
        camRepo.save(cam);

        CAMReconciliation cam2 = new CAMReconciliation();
        cam2.setLeaseId(l1.getId());
        cam2.setFiscalYear(today.getYear());
        cam2.setEstimatedCharges(new BigDecimal("13000"));
        camRepo.save(cam2);

        // Maintenance.
        MaintenanceRequest m1 = new MaintenanceRequest();
        m1.setPropertyId(p1.getId());
        m1.setTenantId(t1.getId());
        m1.setDescription("Loading dock door requires re-balancing; sticking on the right rail.");
        m1.setPriority(MaintenanceRequest.Priority.HIGH);
        m1.setRequestDate(today.minusDays(4));
        maintenance.save(m1);

        MaintenanceRequest m2 = new MaintenanceRequest();
        m2.setPropertyId(p2.getId());
        m2.setTenantId(t2.getId());
        m2.setDescription("HVAC making intermittent rattling noise on the 4th floor.");
        m2.setPriority(MaintenanceRequest.Priority.MEDIUM);
        m2.setRequestDate(today.minusDays(12));
        m2.setStatus(MaintenanceRequest.Status.IN_PROGRESS);
        maintenance.save(m2);

        MaintenanceRequest m3 = new MaintenanceRequest();
        m3.setPropertyId(p3.getId());
        m3.setDescription("Replace burned-out parking-lot lighting fixtures (3 units).");
        m3.setPriority(MaintenanceRequest.Priority.LOW);
        m3.setRequestDate(today.minusDays(40));
        m3.setStatus(MaintenanceRequest.Status.COMPLETED);
        maintenance.save(m3);

        // Sample document records.
        Document d1 = new Document();
        d1.setLeaseId(l1.getId());
        d1.setDocumentType(Document.Type.SIGNED_COPY);
        d1.setFileName("LSE-1001-signed.pdf");
        d1.setFileSize(420_000);
        d1.setDocumentPath("seed://LSE-1001-signed.pdf");
        documents.save(d1);

        alerts.regenerate();
    }
}
