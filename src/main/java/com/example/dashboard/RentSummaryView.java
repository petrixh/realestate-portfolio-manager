package com.example.dashboard;

import com.example.domain.Lease;
import com.example.domain.LeaseRepository;
import com.example.domain.PropertyRepository;
import com.example.domain.RentPayment;
import com.example.domain.RentPaymentRepository;
import com.example.domain.TenantRepository;
import com.example.leases.LeaseDetailView;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@PageTitle("Rent summary")
@Route(value = "dashboard/rent-summary", layout = MainLayout.class)
@AnonymousAllowed
public class RentSummaryView extends VerticalLayout {

    private record Row(Lease lease, String property, String tenant, BigDecimal paid,
                       BigDecimal pending, BigDecimal overdue) {}

    public RentSummaryView(LeaseRepository leases, PropertyRepository properties,
                           TenantRepository tenants, RentPaymentRepository payments) {
        setSizeFull();
        setPadding(true);

        H3 header = new H3("Rent roll summary");
        header.getStyle().set("margin-top", "0");
        add(header);

        LocalDate today = LocalDate.now();
        List<Row> rows = leases.findAll().stream().map(l -> {
            var leasePayments = payments.findByLeaseId(l.getId());
            BigDecimal paid = leasePayments.stream()
                    .filter(p -> p.getPaidDate() != null)
                    .map(RentPayment::getRentAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal pending = leasePayments.stream()
                    .filter(p -> p.getPaidDate() == null
                            && (p.getDueDate() == null || !today.isAfter(p.getDueDate())))
                    .map(RentPayment::getRentAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal overdue = leasePayments.stream()
                    .filter(p -> p.getPaidDate() == null
                            && p.getDueDate() != null && today.isAfter(p.getDueDate()))
                    .map(RentPayment::getRentAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            String prop = properties.findById(l.getPropertyId()).map(p -> p.getName()).orElse("—");
            String tenant = tenants.findById(l.getTenantId()).map(t -> t.getName()).orElse("—");
            return new Row(l, prop, tenant, paid, pending, overdue);
        }).toList();

        Grid<Row> grid = new Grid<>();
        grid.addColumn(Row::property).setHeader("Property").setFlexGrow(1);
        grid.addColumn(Row::tenant).setHeader("Tenant").setFlexGrow(1);
        grid.addColumn(r -> r.lease().getLeaseNumber()).setHeader("Lease #").setAutoWidth(true);
        grid.addColumn(r -> "$" + r.paid()).setHeader("Paid").setAutoWidth(true);
        grid.addColumn(r -> "$" + r.pending()).setHeader("Pending").setAutoWidth(true);
        grid.addComponentColumn(r -> {
            Span s = new Span("$" + r.overdue());
            if (r.overdue().compareTo(BigDecimal.ZERO) > 0) {
                s.getStyle().set("color", "var(--aura-red-text, var(--vaadin-text-color))");
                s.getStyle().set("font-weight", "var(--aura-font-weight-semibold)");
            }
            return s;
        }).setHeader("Overdue").setAutoWidth(true);
        grid.addComponentColumn(r -> new RouterLink("Open", LeaseDetailView.class,
                        new RouteParameters("id", String.valueOf(r.lease().getId()))))
                .setHeader("").setAutoWidth(true);
        grid.setItems(rows);
        grid.setSizeFull();
        add(grid);
    }
}
