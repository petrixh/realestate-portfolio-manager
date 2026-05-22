package com.example.properties;

import com.example.domain.LeaseRepository;
import com.example.domain.Property;
import com.example.domain.PropertyRepository;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Properties")
@Route(value = "properties", layout = MainLayout.class)
@AnonymousAllowed
public class PropertyListView extends VerticalLayout {

    private final PropertyRepository properties;
    private final LeaseRepository leases;
    private final Grid<Property> grid = new Grid<>(Property.class, false);

    public PropertyListView(PropertyRepository properties, LeaseRepository leases) {
        this.properties = properties;
        this.leases = leases;

        setSizeFull();
        setPadding(true);

        H3 header = new H3("Properties");
        header.getStyle().set("margin-top", "0");

        Button add = new Button("Add Property", e -> openEditor(new Property()));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(header, add);
        toolbar.setWidthFull();
        toolbar.setAlignItems(HorizontalLayout.Alignment.CENTER);
        toolbar.expand(header);

        grid.addColumn(Property::getName).setHeader("Name").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(Property::getFullAddress).setHeader("Address").setFlexGrow(2);
        grid.addColumn(p -> p.getSquareFootage() == null ? "" : p.getSquareFootage() + " sq ft")
                .setHeader("Size").setAutoWidth(true);
        grid.addColumn(p -> leases.findByPropertyId(p.getId()).size()).setHeader("Leases").setAutoWidth(true);
        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) openEditor(e.getValue());
        });
        grid.setItems(properties.findAll());
        grid.setSizeFull();

        add(toolbar, grid);
    }

    private void openEditor(Property property) {
        PropertyEditorDialog dialog = new PropertyEditorDialog(property, properties, leases,
                () -> { grid.setItems(properties.findAll()); grid.deselectAll(); });
        dialog.open();
    }
}
