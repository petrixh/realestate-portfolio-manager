package com.example.maintenance;

import com.example.domain.MaintenanceRequest;
import com.example.domain.MaintenanceRequestRepository;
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
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.Arrays;
import java.util.List;

@PageTitle("Maintenance")
@Route(value = "maintenance", layout = MainLayout.class)
@AnonymousAllowed
public class MaintenanceListView extends VerticalLayout {

    private final MaintenanceRequestRepository requests;
    private final PropertyRepository properties;
    private final TenantRepository tenants;
    private final Grid<MaintenanceRequest> grid = new Grid<>(MaintenanceRequest.class, false);
    private final ComboBox<MaintenanceRequest.Status> statusFilter = new ComboBox<>("Status");
    private final ComboBox<MaintenanceRequest.Priority> priorityFilter = new ComboBox<>("Priority");

    public MaintenanceListView(MaintenanceRequestRepository requests, PropertyRepository properties,
                               TenantRepository tenants) {
        this.requests = requests;
        this.properties = properties;
        this.tenants = tenants;

        setSizeFull();
        setPadding(true);

        H3 header = new H3("Maintenance requests");
        header.getStyle().set("margin-top", "0");
        Button add = new Button("New request", e -> openEditor(new MaintenanceRequest()));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        statusFilter.setItems(Arrays.asList(MaintenanceRequest.Status.values()));
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> refresh());
        priorityFilter.setItems(Arrays.asList(MaintenanceRequest.Priority.values()));
        priorityFilter.setClearButtonVisible(true);
        priorityFilter.addValueChangeListener(e -> refresh());

        HorizontalLayout toolbar = new HorizontalLayout(header, statusFilter, priorityFilter, add);
        toolbar.setWidthFull();
        toolbar.setAlignItems(HorizontalLayout.Alignment.END);
        toolbar.expand(header);

        grid.addColumn(r -> properties.findById(r.getPropertyId()).map(p -> p.getName()).orElse("—"))
                .setHeader("Property").setFlexGrow(1);
        grid.addColumn(r -> r.getTenantId() == null ? "—"
                        : tenants.findById(r.getTenantId()).map(t -> t.getName()).orElse("—"))
                .setHeader("Tenant").setFlexGrow(1);
        grid.addColumn(MaintenanceRequest::getDescription).setHeader("Description").setFlexGrow(2);
        grid.addComponentColumn(this::priorityBadge).setHeader("Priority").setAutoWidth(true);
        grid.addComponentColumn(this::statusBadge).setHeader("Status").setAutoWidth(true);
        grid.addColumn(MaintenanceRequest::getRequestDate).setHeader("Opened").setAutoWidth(true);
        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) openEditor(e.getValue());
        });
        grid.setSizeFull();

        add(toolbar, grid);
        refresh();
    }

    private void refresh() {
        List<MaintenanceRequest> items = requests.findAll();
        MaintenanceRequest.Status s = statusFilter.getValue();
        MaintenanceRequest.Priority p = priorityFilter.getValue();
        if (s != null) items = items.stream().filter(r -> r.getStatus() == s).toList();
        if (p != null) items = items.stream().filter(r -> r.getPriority() == p).toList();
        grid.setItems(items);
        grid.deselectAll();
    }

    private void openEditor(MaintenanceRequest r) {
        new MaintenanceEditorDialog(r, requests, properties, tenants, this::refresh).open();
    }

    private Span priorityBadge(MaintenanceRequest r) {
        Span s = new Span(r.getPriority().name().toLowerCase());
        s.getStyle().set("padding", "2px 8px");
        s.getStyle().set("border-radius", "var(--vaadin-radius-s)");
        s.getStyle().set("font-size", "var(--aura-font-size-xs)");
        s.getStyle().set("background", switch (r.getPriority()) {
            case LOW -> "var(--vaadin-background-container)";
            case MEDIUM -> "var(--aura-blue-surface, var(--vaadin-background-container))";
            case HIGH -> "var(--aura-orange-surface, var(--vaadin-background-container))";
            case URGENT -> "var(--aura-red-surface, var(--vaadin-background-container))";
        });
        return s;
    }

    private Span statusBadge(MaintenanceRequest r) {
        Span s = new Span(r.getStatus().name().toLowerCase().replace('_', ' '));
        s.getStyle().set("padding", "2px 8px");
        s.getStyle().set("border-radius", "var(--vaadin-radius-s)");
        s.getStyle().set("font-size", "var(--aura-font-size-xs)");
        s.getStyle().set("background", switch (r.getStatus()) {
            case OPEN -> "var(--vaadin-background-container)";
            case IN_PROGRESS -> "var(--aura-yellow-surface, var(--vaadin-background-container))";
            case COMPLETED -> "var(--aura-green-surface, var(--vaadin-background-container))";
        });
        return s;
    }
}
