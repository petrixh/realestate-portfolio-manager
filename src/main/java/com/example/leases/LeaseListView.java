package com.example.leases;

import com.example.domain.Lease;
import com.example.domain.LeaseService;
import com.example.domain.PropertyRepository;
import com.example.domain.TenantRepository;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.Arrays;
import java.util.List;

@PageTitle("Leases")
@Route(value = "leases", layout = MainLayout.class)
@AnonymousAllowed
public class LeaseListView extends VerticalLayout {

    private final LeaseService leaseService;
    private final PropertyRepository properties;
    private final TenantRepository tenants;
    private final Grid<Lease> grid = new Grid<>(Lease.class, false);
    private final ComboBox<Lease.Status> statusFilter = new ComboBox<>("Status");

    public LeaseListView(LeaseService leaseService, PropertyRepository properties,
                         TenantRepository tenants) {
        this.leaseService = leaseService;
        this.properties = properties;
        this.tenants = tenants;

        setSizeFull();
        setPadding(true);

        H3 header = new H3("Leases");
        header.getStyle().set("margin-top", "0");
        Button add = new Button("Add Lease", e -> openEditor(new Lease()));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        statusFilter.setItems(Arrays.asList(Lease.Status.values()));
        statusFilter.setClearButtonVisible(true);
        statusFilter.setPlaceholder("All");
        statusFilter.addValueChangeListener(e -> refresh());

        HorizontalLayout toolbar = new HorizontalLayout(header, statusFilter, add);
        toolbar.setWidthFull();
        toolbar.setAlignItems(HorizontalLayout.Alignment.END);
        toolbar.expand(header);

        grid.addColumn(Lease::getLeaseNumber).setHeader("Lease #").setAutoWidth(true);
        grid.addColumn(l -> properties.findById(l.getPropertyId()).map(p -> p.getName()).orElse("—"))
                .setHeader("Property").setFlexGrow(1);
        grid.addColumn(l -> tenants.findById(l.getTenantId()).map(t -> t.getName()).orElse("—"))
                .setHeader("Tenant").setFlexGrow(1);
        grid.addColumn(Lease::getStartDate).setHeader("Start").setAutoWidth(true);
        grid.addColumn(Lease::getEndDate).setHeader("End").setAutoWidth(true);
        grid.addColumn(l -> l.getAnnualRent() == null ? "—" : "$" + l.getAnnualRent())
                .setHeader("Annual rent").setAutoWidth(true);
        grid.addComponentColumn(l -> statusBadge(l.getStatus())).setHeader("Status").setAutoWidth(true);

        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) {
                getUI().ifPresent(ui -> ui.navigate(LeaseDetailView.class,
                        new RouteParameters("id", String.valueOf(e.getValue().getId()))));
            }
        });
        grid.setSizeFull();

        add(toolbar, grid);
        refresh();
    }

    private void refresh() {
        List<Lease> items = leaseService.findAll();
        Lease.Status f = statusFilter.getValue();
        if (f != null) items = items.stream().filter(l -> l.getStatus() == f).toList();
        grid.setItems(items);
    }

    private void openEditor(Lease lease) {
        new LeaseEditorDialog(lease, leaseService, properties, tenants, this::refresh).open();
    }

    static Span statusBadge(Lease.Status status) {
        Span s = new Span(status.name().replace('_', ' ').toLowerCase());
        s.getStyle().set("padding", "2px 8px");
        s.getStyle().set("border-radius", "var(--vaadin-radius-s)");
        s.getStyle().set("font-size", "var(--aura-font-size-xs)");
        switch (status) {
            case ACTIVE -> s.getStyle().set("background", "var(--aura-green-surface, var(--vaadin-background-container))");
            case EXPIRING_SOON -> s.getStyle().set("background", "var(--aura-orange-surface, var(--vaadin-background-container))");
            case EXPIRED -> s.getStyle().set("background", "var(--aura-red-surface, var(--vaadin-background-container))");
            case RENEWED -> s.getStyle().set("background", "var(--aura-blue-surface, var(--vaadin-background-container))");
        }
        return s;
    }
}
