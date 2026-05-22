package com.example.properties;

import com.example.domain.Lease;
import com.example.domain.LeaseRepository;
import com.example.domain.Property;
import com.example.domain.PropertyRepository;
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

@PageTitle("Property")
@Route(value = "properties/:id", layout = MainLayout.class)
@AnonymousAllowed
public class PropertyDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final PropertyRepository properties;
    private final LeaseRepository leases;
    private final TenantRepository tenants;

    public PropertyDetailView(PropertyRepository properties, LeaseRepository leases,
                              TenantRepository tenants) {
        this.properties = properties;
        this.leases = leases;
        this.tenants = tenants;
        setSizeFull();
        setPadding(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Long id = event.getRouteParameters().getLong("id").orElse(null);
        removeAll();
        if (id == null) { add(new Paragraph("Missing id.")); return; }
        Property p = properties.findById(id).orElse(null);
        if (p == null) {
            add(new Paragraph("Property not found."));
            return;
        }

        HorizontalLayout header = new HorizontalLayout(new H3(p.getName()));
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        Button back = new Button("Back to list", e -> getUI().ifPresent(ui -> ui.navigate("properties")));
        header.add(back);
        header.expand(header.getComponentAt(0));
        header.setWidthFull();
        add(header);

        add(field("Address", p.getFullAddress()));
        add(field("Square footage", p.getSquareFootage() == null ? "—" : p.getSquareFootage() + " sq ft"));
        add(field("Created", String.valueOf(p.getCreatedDate())));

        add(new H4("Associated leases"));
        Grid<Lease> grid = new Grid<>(Lease.class, false);
        grid.addColumn(Lease::getLeaseNumber).setHeader("Lease #").setAutoWidth(true);
        grid.addColumn(l -> tenants.findById(l.getTenantId()).map(t -> t.getName()).orElse("—"))
                .setHeader("Tenant");
        grid.addColumn(Lease::getStartDate).setHeader("Start").setAutoWidth(true);
        grid.addColumn(Lease::getEndDate).setHeader("End").setAutoWidth(true);
        grid.addComponentColumn(l -> new RouterLink("Open", LeaseDetailView.class,
                        new RouteParameters("id", String.valueOf(l.getId()))))
                .setHeader("").setAutoWidth(true);
        grid.setItems(leases.findByPropertyId(p.getId()));
        grid.setAllRowsVisible(true);
        add(grid);
    }

    private HorizontalLayout field(String label, String value) {
        Span l = new Span(label + ":");
        l.getStyle().set("color", "var(--vaadin-text-color-secondary)");
        l.getStyle().set("min-width", "180px");
        Span v = new Span(value == null ? "—" : value);
        HorizontalLayout row = new HorizontalLayout(l, v);
        row.setSpacing(true);
        return row;
    }
}
