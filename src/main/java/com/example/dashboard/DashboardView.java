package com.example.dashboard;

import com.example.domain.Alert;
import com.example.domain.AlertService;
import com.example.domain.Lease;
import com.example.domain.LeaseRepository;
import com.example.domain.PropertyRepository;
import com.example.domain.RentPayment;
import com.example.domain.RentPaymentRepository;
import com.example.domain.TenantRepository;
import com.example.leases.LeaseDetailView;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@PageTitle("Dashboard")
@Route(value = "dashboard", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@AnonymousAllowed
public class DashboardView extends VerticalLayout {

    private final PropertyRepository properties;
    private final TenantRepository tenants;
    private final LeaseRepository leases;
    private final RentPaymentRepository rentPayments;
    private final AlertService alertService;

    public DashboardView(PropertyRepository properties, TenantRepository tenants,
                         LeaseRepository leases, RentPaymentRepository rentPayments,
                         AlertService alertService) {
        this.properties = properties;
        this.tenants = tenants;
        this.leases = leases;
        this.rentPayments = rentPayments;
        this.alertService = alertService;

        setSizeFull();
        setPadding(true);
        getStyle().set("background", "var(--vaadin-background-color)");

        H3 heading = new H3("Portfolio overview");
        heading.getStyle().set("margin-top", "0");
        add(heading);
        add(buildMetricsRow());
        add(buildLowerRow());
    }

    private HorizontalLayout buildMetricsRow() {
        LocalDate today = LocalDate.now();
        long activeLeases = leases.countWhere(l -> {
            Lease.Status s = l.computeStatus(today);
            return s == Lease.Status.ACTIVE || s == Lease.Status.EXPIRING_SOON;
        });

        BigDecimal totalAnnualRent = leases.findAll().stream()
                .filter(l -> l.getAnnualRent() != null)
                .map(Lease::getAnnualRent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long currentPayments = rentPayments.countWhere(p -> p.computeStatus(today) == RentPayment.Status.PAID);
        long overduePayments = rentPayments.countWhere(p -> p.computeStatus(today) == RentPayment.Status.OVERDUE);

        HorizontalLayout row = new HorizontalLayout(
                metricCard("Properties", String.valueOf(properties.count())),
                metricCard("Tenants", String.valueOf(tenants.count())),
                metricCard("Active leases", String.valueOf(activeLeases)),
                metricCard("Annual rent", "$" + totalAnnualRent),
                metricCard("Paid payments", String.valueOf(currentPayments)),
                metricCard("Overdue payments", String.valueOf(overduePayments))
        );
        row.setWidthFull();
        row.getStyle().set("flex-wrap", "wrap");
        return row;
    }

    private Div metricCard(String label, String value) {
        Div card = new Div();
        card.getStyle().set("background", "var(--vaadin-background-container)");
        card.getStyle().set("border", "1px solid var(--vaadin-border-color-secondary)");
        card.getStyle().set("border-radius", "var(--vaadin-radius-l)");
        card.getStyle().set("padding", "var(--vaadin-padding)");
        card.getStyle().set("min-width", "180px");
        card.getStyle().set("flex", "1 1 180px");

        Span valueSpan = new Span(value);
        valueSpan.getStyle().set("font-size", "var(--aura-font-size-xl)");
        valueSpan.getStyle().set("font-weight", "var(--aura-font-weight-semibold)");
        valueSpan.getStyle().set("display", "block");

        Span labelSpan = new Span(label);
        labelSpan.getStyle().set("color", "var(--vaadin-text-color-secondary)");
        labelSpan.getStyle().set("font-size", "var(--aura-font-size-s)");

        card.add(valueSpan, labelSpan);
        return card;
    }

    private HorizontalLayout buildLowerRow() {
        HorizontalLayout row = new HorizontalLayout(buildAlertsPanel(), buildUpcomingPanel());
        row.setWidthFull();
        row.getStyle().set("flex-wrap", "wrap");
        row.getStyle().set("align-items", "stretch");
        return row;
    }

    private Div buildAlertsPanel() {
        Div panel = panel();
        panel.add(panelHeader("Active alerts"));

        List<Alert> unread = alertService.unread();
        if (unread.isEmpty()) {
            panel.add(new Paragraph("No active alerts."));
        } else {
            unread.stream().limit(8).forEach(a -> {
                Div row = new Div();
                row.getStyle().set("padding", "calc(var(--vaadin-padding) / 2) 0");
                row.getStyle().set("border-bottom", "1px solid var(--vaadin-border-color-secondary)");

                Span badge = new Span(prettyType(a.getType()));
                badge.getStyle().set("padding", "2px 8px");
                badge.getStyle().set("margin-right", "var(--vaadin-gap)");
                badge.getStyle().set("border-radius", "var(--vaadin-radius-s)");
                badge.getStyle().set("font-size", "var(--aura-font-size-xs)");
                badge.getStyle().set("background", switch (a.getType()) {
                    case LEASE_EXPIRING -> "var(--aura-orange-surface, var(--vaadin-background-container))";
                    case RENEWAL_DEADLINE -> "var(--aura-yellow-surface, var(--vaadin-background-container))";
                    case RENT_OVERDUE -> "var(--aura-red-surface, var(--vaadin-background-container))";
                });

                Span msg = new Span(a.getMessage());
                RouterLink link = new RouterLink("Open", LeaseDetailView.class,
                        new RouteParameters("id", String.valueOf(a.getLeaseId())));
                link.getStyle().set("margin-left", "var(--vaadin-gap)");

                row.add(badge, msg, link);
                panel.add(row);
            });
        }
        return panel;
    }

    private Div buildUpcomingPanel() {
        Div panel = panel();
        panel.add(panelHeader("Upcoming in next 30 days"));
        LocalDate today = LocalDate.now();
        List<Lease> upcoming = leases.findWhere(l ->
                (l.getEndDate() != null && !l.getEndDate().isBefore(today)
                        && ChronoUnit.DAYS.between(today, l.getEndDate()) <= 30)
                || (l.getRenewalDeadlineDate() != null && !l.getRenewalDeadlineDate().isBefore(today)
                        && ChronoUnit.DAYS.between(today, l.getRenewalDeadlineDate()) <= 30)
        ).stream().sorted(Comparator.comparing(Lease::getEndDate, Comparator.nullsLast(Comparator.naturalOrder()))).toList();

        if (upcoming.isEmpty()) {
            panel.add(new Paragraph("Nothing upcoming in the next 30 days."));
        } else {
            for (Lease l : upcoming) {
                Div row = new Div();
                row.getStyle().set("padding", "calc(var(--vaadin-padding) / 2) 0");
                row.getStyle().set("border-bottom", "1px solid var(--vaadin-border-color-secondary)");
                row.add(new Span(l.getLeaseNumber() != null ? l.getLeaseNumber() : "#" + l.getId()));
                row.add(new Span(" — ends " + l.getEndDate()));
                RouterLink link = new RouterLink("View", LeaseDetailView.class,
                        new RouteParameters("id", String.valueOf(l.getId())));
                link.getStyle().set("margin-left", "var(--vaadin-gap)");
                row.add(link);
                panel.add(row);
            }
        }

        Button view = new Button("View all leases");
        view.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        view.getStyle().set("margin-top", "var(--vaadin-gap)");
        view.addClickListener(e -> view.getUI().ifPresent(ui -> ui.navigate("leases")));
        panel.add(view);
        return panel;
    }

    private Div panel() {
        Div panel = new Div();
        panel.getStyle().set("background", "var(--vaadin-background-color)");
        panel.getStyle().set("border", "1px solid var(--vaadin-border-color-secondary)");
        panel.getStyle().set("border-radius", "var(--vaadin-radius-l)");
        panel.getStyle().set("padding", "var(--vaadin-padding)");
        panel.getStyle().set("flex", "1 1 360px");
        panel.getStyle().set("min-width", "320px");
        return panel;
    }

    private H4 panelHeader(String label) {
        H4 h = new H4(label);
        h.getStyle().set("margin-top", "0");
        return h;
    }

    public static String prettyType(Alert.Type type) {
        return switch (type) {
            case LEASE_EXPIRING -> "Expiring";
            case RENEWAL_DEADLINE -> "Renewal";
            case RENT_OVERDUE -> "Overdue";
        };
    }
}
