package com.example.leases;

import com.example.domain.Lease;
import com.example.domain.LeaseService;
import com.example.domain.Property;
import com.example.domain.PropertyRepository;
import com.example.domain.Tenant;
import com.example.domain.TenantRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.util.Arrays;

public class LeaseEditorDialog extends Dialog {

    public LeaseEditorDialog(Lease lease, LeaseService leaseService,
                             PropertyRepository properties, TenantRepository tenants,
                             Runnable onChange) {
        setHeaderTitle(lease.getId() == null ? "New lease" : "Edit lease " + lease.getLeaseNumber());
        setWidth("680px");

        TextField leaseNumber = new TextField("Lease #");
        ComboBox<Property> property = new ComboBox<>("Property");
        property.setItems(properties.findAll());
        property.setItemLabelGenerator(Property::getName);

        ComboBox<Tenant> tenant = new ComboBox<>("Tenant");
        tenant.setItems(tenants.findAll());
        tenant.setItemLabelGenerator(Tenant::getName);

        DatePicker startDate = new DatePicker("Start date");
        DatePicker endDate = new DatePicker("End date");
        DatePicker renewalDeadline = new DatePicker("Renewal deadline");
        BigDecimalField annualRent = new BigDecimalField("Annual rent");
        annualRent.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        ComboBox<Lease.RentFrequency> frequency = new ComboBox<>("Rent frequency");
        frequency.setItems(Arrays.asList(Lease.RentFrequency.values()));
        TextArea notes = new TextArea("Notes");

        FormLayout form = new FormLayout(leaseNumber, property, tenant,
                startDate, endDate, renewalDeadline, annualRent, frequency, notes);
        form.setColspan(notes, 2);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("520px", 2));
        add(form);

        Binder<Lease> binder = new Binder<>(Lease.class);
        binder.forField(leaseNumber).asRequired("Lease number required").bind("leaseNumber");
        binder.forField(property)
                .asRequired("Property required")
                .withConverter(p -> p == null ? null : p.getId(),
                        id -> id == null ? null : properties.findById(id).orElse(null))
                .bind("propertyId");
        binder.forField(tenant)
                .asRequired("Tenant required")
                .withConverter(t -> t == null ? null : t.getId(),
                        id -> id == null ? null : tenants.findById(id).orElse(null))
                .bind("tenantId");
        binder.forField(startDate).asRequired("Start date required").bind("startDate");
        binder.forField(endDate).asRequired("End date required")
                .withValidator(d -> startDate.getValue() == null || d == null || d.isAfter(startDate.getValue()),
                        "End date must be after start date")
                .bind("endDate");
        binder.forField(renewalDeadline)
                .withValidator(d -> d == null || endDate.getValue() == null || !d.isAfter(endDate.getValue()),
                        "Renewal deadline cannot be after end date")
                .bind("renewalDeadlineDate");
        binder.forField(annualRent).bind("annualRent");
        binder.forField(frequency).bind("rentFrequency");
        binder.forField(notes).bind("notes");
        binder.readBean(lease);

        Button save = new Button("Save", e -> {
            try {
                binder.writeBean(lease);
                leaseService.save(lease);
                Notification.show("Lease saved", 2000, Notification.Position.BOTTOM_START)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                onChange.run();
                close();
            } catch (ValidationException ex) {
                // inline
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.BOTTOM_START)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Cancel", e -> close());
        getFooter().add(cancel, save);
    }
}
