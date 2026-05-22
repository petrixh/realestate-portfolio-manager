package com.example.alerts;

import com.example.dashboard.DashboardView;
import com.example.domain.Alert;
import com.example.domain.AlertService;
import com.example.leases.LeaseDetailView;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Alerts")
@Route(value = "alerts", layout = MainLayout.class)
@AnonymousAllowed
public class AlertsView extends VerticalLayout {

    private final AlertService alertService;
    private final Grid<Alert> grid = new Grid<>(Alert.class, false);

    public AlertsView(AlertService alertService) {
        this.alertService = alertService;
        setSizeFull();
        setPadding(true);

        H3 header = new H3("Alerts");
        header.getStyle().set("margin-top", "0");
        Button mark = new Button("Refresh", e -> refresh());
        HorizontalLayout toolbar = new HorizontalLayout(header, mark);
        toolbar.setWidthFull();
        toolbar.setAlignItems(HorizontalLayout.Alignment.CENTER);
        toolbar.expand(header);

        grid.addComponentColumn(a -> typeBadge(a.getType())).setHeader("Type").setAutoWidth(true);
        grid.addColumn(Alert::getMessage).setHeader("Message").setFlexGrow(1);
        grid.addColumn(Alert::getCreatedDate).setHeader("Created").setAutoWidth(true);
        grid.addComponentColumn(a -> {
            Span s = new Span(a.isRead() ? "read" : "unread");
            s.getStyle().set("color", a.isRead() ? "var(--vaadin-text-color-secondary)" : "var(--aura-red-text)");
            return s;
        }).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(a -> new RouterLink("Open lease", LeaseDetailView.class,
                        new RouteParameters("id", String.valueOf(a.getLeaseId()))))
                .setHeader("").setAutoWidth(true);
        grid.addComponentColumn(a -> {
            if (a.isRead()) return new Span("");
            Button b = new Button("Mark read", e -> {
                alertService.markRead(a.getId());
                refresh();
            });
            b.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            return b;
        }).setHeader("").setAutoWidth(true);
        grid.setSizeFull();

        add(toolbar, grid);
        refresh();
    }

    private void refresh() {
        grid.setItems(alertService.all());
    }

    private Span typeBadge(Alert.Type type) {
        Span s = new Span(DashboardView.prettyType(type));
        s.getStyle().set("padding", "2px 8px");
        s.getStyle().set("border-radius", "var(--vaadin-radius-s)");
        s.getStyle().set("font-size", "var(--aura-font-size-xs)");
        s.getStyle().set("background", switch (type) {
            case LEASE_EXPIRING -> "var(--aura-orange-surface, var(--vaadin-background-container))";
            case RENEWAL_DEADLINE -> "var(--aura-yellow-surface, var(--vaadin-background-container))";
            case RENT_OVERDUE -> "var(--aura-red-surface, var(--vaadin-background-container))";
        });
        return s;
    }
}
