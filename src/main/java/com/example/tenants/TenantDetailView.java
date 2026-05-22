package com.example.tenants;

import com.example.domain.Lease;
import com.example.domain.LeaseRepository;
import com.example.domain.PropertyRepository;
import com.example.domain.Tenant;
import com.example.domain.TenantRepository;
import com.example.leases.LeaseDetailView;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Tenant")
@Route(value = "tenants/:id", layout = MainLayout.class)
@AnonymousAllowed
public class TenantDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final TenantRepository tenants;
    private final LeaseRepository leases;
    private final PropertyRepository properties;

    public TenantDetailView(TenantRepository tenants, LeaseRepository leases,
                            PropertyRepository properties) {
        this.tenants = tenants;
        this.leases = leases;
        this.properties = properties;
        setSizeFull();
        setPadding(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Long id = event.getRouteParameters().getLong("id").orElse(null);
        removeAll();
        if (id == null) { add(new Paragraph("Missing id.")); return; }
        Tenant t = tenants.findById(id).orElse(null);
        if (t == null) {
            add(new Paragraph("Tenant not found."));
            return;
        }

        HorizontalLayout header = new HorizontalLayout(new H3(t.getName()),
                new Button("Back", e -> getUI().ifPresent(ui -> ui.navigate("tenants"))));
        header.setWidthFull();
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.expand(header.getComponentAt(0));
        add(header);

        add(field("Email", t.getEmail()));
        add(field("Phone", t.getPhone()));
        add(field("Business type", t.getBusinessType()));
        add(field("Created", String.valueOf(t.getCreatedDate())));

        add(new H4("Leases"));
        Grid<Lease> grid = new Grid<>(Lease.class, false);
        grid.addColumn(Lease::getLeaseNumber).setHeader("Lease #").setAutoWidth(true);
        grid.addColumn(l -> properties.findById(l.getPropertyId()).map(p -> p.getName()).orElse("—"))
                .setHeader("Property");
        grid.addColumn(Lease::getStartDate).setHeader("Start").setAutoWidth(true);
        grid.addColumn(Lease::getEndDate).setHeader("End").setAutoWidth(true);
        grid.addComponentColumn(l -> new RouterLink("Open", LeaseDetailView.class,
                        new RouteParameters("id", String.valueOf(l.getId()))))
                .setHeader("").setAutoWidth(true);
        grid.setItems(leases.findByTenantId(t.getId()));
        grid.setAllRowsVisible(true);
        add(grid);
    }

    private HorizontalLayout field(String label, String value) {
        Span l = new Span(label + ":");
        l.getStyle().set("color", "var(--vaadin-text-color-secondary)");
        l.getStyle().set("min-width", "160px");
        Span v = new Span(value == null || value.isBlank() ? "—" : value);
        HorizontalLayout row = new HorizontalLayout(l, v);
        row.setSpacing(true);
        return row;
    }
}
