package com.example.tenants;

import com.example.domain.LeaseRepository;
import com.example.domain.Tenant;
import com.example.domain.TenantRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.data.validator.EmailValidator;

public class TenantEditorDialog extends Dialog {
    public TenantEditorDialog(Tenant tenant, TenantRepository repo,
                              LeaseRepository leases, Runnable onChange) {
        setHeaderTitle(tenant.getId() == null ? "New tenant" : "Edit tenant");
        setWidth("520px");

        TextField name = new TextField("Name");
        EmailField email = new EmailField("Email");
        TextField phone = new TextField("Phone");
        TextField businessType = new TextField("Business type");

        FormLayout form = new FormLayout(name, email, phone, businessType);
        form.setColspan(name, 2);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("420px", 2));
        add(form);

        Binder<Tenant> binder = new Binder<>(Tenant.class);
        binder.forField(name).asRequired("Name is required").bind("name");
        binder.forField(email)
                .withValidator(new EmailValidator("Invalid email format", true))
                .bind("email");
        binder.forField(phone).bind("phone");
        binder.forField(businessType).bind("businessType");
        binder.readBean(tenant);

        Button save = new Button("Save", e -> {
            try {
                binder.writeBean(tenant);
                repo.save(tenant);
                Notification.show("Tenant saved", 2000, Notification.Position.BOTTOM_START)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                onChange.run();
                close();
            } catch (ValidationException ex) { /* handled inline */ }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancel = new Button("Cancel", e -> close());

        if (tenant.getId() != null) {
            Button delete = new Button("Delete", e -> {
                if (!leases.findByTenantId(tenant.getId()).isEmpty()) {
                    Notification.show("Cannot delete: tenant has active leases", 3000,
                            Notification.Position.BOTTOM_START)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return;
                }
                repo.deleteById(tenant.getId());
                onChange.run();
                close();
            });
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            getFooter().add(delete);
        }
        getFooter().add(cancel, save);
    }
}
