package com.example.maintenance;

import com.example.domain.MaintenanceRequest;
import com.example.domain.MaintenanceRequestRepository;
import com.example.domain.Property;
import com.example.domain.PropertyRepository;
import com.example.domain.Tenant;
import com.example.domain.TenantRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.util.Arrays;

public class MaintenanceEditorDialog extends Dialog {

    public MaintenanceEditorDialog(MaintenanceRequest req, MaintenanceRequestRepository repo,
                                   PropertyRepository properties, TenantRepository tenants,
                                   Runnable onChange) {
        setHeaderTitle(req.getId() == null ? "New request" : "Edit request");
        setWidth("600px");

        ComboBox<Property> property = new ComboBox<>("Property");
        property.setItems(properties.findAll());
        property.setItemLabelGenerator(Property::getName);
        ComboBox<Tenant> tenant = new ComboBox<>("Tenant (optional)");
        tenant.setItems(tenants.findAll());
        tenant.setItemLabelGenerator(Tenant::getName);
        tenant.setClearButtonVisible(true);

        TextArea description = new TextArea("Description");
        ComboBox<MaintenanceRequest.Priority> priority = new ComboBox<>("Priority");
        priority.setItems(Arrays.asList(MaintenanceRequest.Priority.values()));
        ComboBox<MaintenanceRequest.Status> status = new ComboBox<>("Status");
        status.setItems(Arrays.asList(MaintenanceRequest.Status.values()));
        TextArea notes = new TextArea("Notes");

        FormLayout form = new FormLayout(property, tenant, priority, status, description, notes);
        form.setColspan(description, 2);
        form.setColspan(notes, 2);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("480px", 2));
        add(form);

        Binder<MaintenanceRequest> binder = new Binder<>(MaintenanceRequest.class);
        binder.forField(property)
                .asRequired("Property is required")
                .withConverter(p -> p == null ? null : p.getId(),
                        id -> id == null ? null : properties.findById(id).orElse(null))
                .bind("propertyId");
        binder.forField(tenant)
                .withConverter(t -> t == null ? null : t.getId(),
                        id -> id == null ? null : tenants.findById(id).orElse(null))
                .bind("tenantId");
        binder.forField(description).asRequired("Description required").bind("description");
        binder.forField(priority).bind("priority");
        binder.forField(status).bind("status");
        binder.forField(notes).bind("notes");
        binder.readBean(req);

        Button save = new Button("Save", e -> {
            try {
                binder.writeBean(req);
                repo.save(req);
                Notification.show("Request saved", 2000, Notification.Position.BOTTOM_START)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                onChange.run();
                close();
            } catch (ValidationException ex) { /* inline */ }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Cancel", e -> close());
        getFooter().add(cancel, save);
    }
}
