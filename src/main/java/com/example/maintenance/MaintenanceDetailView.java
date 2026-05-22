package com.example.maintenance;

import com.example.domain.MaintenanceRequest;
import com.example.domain.MaintenanceRequestRepository;
import com.example.domain.PropertyRepository;
import com.example.domain.TenantRepository;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Maintenance request")
@Route(value = "maintenance/:id", layout = MainLayout.class)
@AnonymousAllowed
public class MaintenanceDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final MaintenanceRequestRepository requests;
    private final PropertyRepository properties;
    private final TenantRepository tenants;

    public MaintenanceDetailView(MaintenanceRequestRepository requests, PropertyRepository properties,
                                 TenantRepository tenants) {
        this.requests = requests;
        this.properties = properties;
        this.tenants = tenants;
        setSizeFull();
        setPadding(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Long id = event.getRouteParameters().getLong("id").orElse(null);
        removeAll();
        if (id == null) { add(new Paragraph("Missing id.")); return; }
        MaintenanceRequest r = requests.findById(id).orElse(null);
        if (r == null) {
            add(new Paragraph("Request not found."));
            return;
        }
        HorizontalLayout header = new HorizontalLayout(
                new H3("Request #" + r.getId()),
                new Button("Edit", e -> new MaintenanceEditorDialog(r, requests, properties, tenants,
                        () -> beforeEnter(event)).open()),
                new Button("Back", e -> getUI().ifPresent(ui -> ui.navigate("maintenance"))));
        header.setWidthFull();
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.expand(header.getComponentAt(0));
        add(header);

        add(field("Property", properties.findById(r.getPropertyId()).map(p -> p.getName()).orElse("—")));
        add(field("Tenant", r.getTenantId() == null ? "—"
                : tenants.findById(r.getTenantId()).map(t -> t.getName()).orElse("—")));
        add(field("Priority", r.getPriority().name().toLowerCase()));
        add(field("Status", r.getStatus().name().toLowerCase().replace('_', ' ')));
        add(field("Opened", String.valueOf(r.getRequestDate())));
        if (r.getCompletionDate() != null) {
            add(field("Completed", String.valueOf(r.getCompletionDate())));
        }
        add(new Paragraph(r.getDescription() == null ? "" : r.getDescription()));
        if (r.getNotes() != null && !r.getNotes().isBlank()) {
            add(new Paragraph("Notes: " + r.getNotes()));
        }
    }

    private HorizontalLayout field(String label, String value) {
        Span l = new Span(label + ":");
        l.getStyle().set("color", "var(--vaadin-text-color-secondary)");
        l.getStyle().set("min-width", "160px");
        Span v = new Span(value == null ? "—" : value);
        HorizontalLayout row = new HorizontalLayout(l, v);
        row.setSpacing(true);
        return row;
    }
}
