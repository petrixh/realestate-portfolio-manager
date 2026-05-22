package com.example.tenants;

import com.example.domain.LeaseRepository;
import com.example.domain.Tenant;
import com.example.domain.TenantRepository;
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

@PageTitle("Tenants")
@Route(value = "tenants", layout = MainLayout.class)
@AnonymousAllowed
public class TenantListView extends VerticalLayout {

    private final TenantRepository tenants;
    private final LeaseRepository leases;
    private final Grid<Tenant> grid = new Grid<>(Tenant.class, false);

    public TenantListView(TenantRepository tenants, LeaseRepository leases) {
        this.tenants = tenants;
        this.leases = leases;
        setSizeFull();
        setPadding(true);

        H3 header = new H3("Tenants");
        header.getStyle().set("margin-top", "0");
        Button add = new Button("Add Tenant", e -> openEditor(new Tenant()));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout toolbar = new HorizontalLayout(header, add);
        toolbar.setWidthFull();
        toolbar.setAlignItems(HorizontalLayout.Alignment.CENTER);
        toolbar.expand(header);

        grid.addColumn(Tenant::getName).setHeader("Name").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(Tenant::getEmail).setHeader("Email").setAutoWidth(true);
        grid.addColumn(Tenant::getPhone).setHeader("Phone").setAutoWidth(true);
        grid.addColumn(Tenant::getBusinessType).setHeader("Business").setAutoWidth(true);
        grid.addColumn(t -> leases.findByTenantId(t.getId()).size()).setHeader("Leases").setAutoWidth(true);
        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) openEditor(e.getValue());
        });
        grid.setItems(tenants.findAll());
        grid.setSizeFull();

        add(toolbar, grid);
    }

    private void openEditor(Tenant t) {
        TenantEditorDialog dialog = new TenantEditorDialog(t, tenants, leases,
                () -> { grid.setItems(tenants.findAll()); grid.deselectAll(); });
        dialog.open();
    }
}
