package com.example.properties;

import com.example.domain.LeaseRepository;
import com.example.domain.Property;
import com.example.domain.PropertyRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

public class PropertyEditorDialog extends Dialog {
    public PropertyEditorDialog(Property property, PropertyRepository repo,
                                LeaseRepository leases, Runnable onChange) {
        setHeaderTitle(property.getId() == null ? "New property" : "Edit property");
        setWidth("560px");

        TextField name = new TextField("Name");
        TextField address = new TextField("Address");
        TextField city = new TextField("City");
        TextField state = new TextField("State");
        TextField zip = new TextField("ZIP code");
        IntegerField sqft = new IntegerField("Square footage");
        sqft.setMin(1);

        FormLayout form = new FormLayout();
        form.add(name, address, city, state, zip, sqft);
        form.setColspan(name, 2);
        form.setColspan(address, 2);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("480px", 2));
        add(form);

        Binder<Property> binder = new Binder<>(Property.class);
        binder.forField(name).asRequired("Name is required").bind("name");
        binder.forField(address).asRequired("Address is required").bind("address");
        binder.forField(city).bind("city");
        binder.forField(state).bind("state");
        binder.forField(zip).bind("zipCode");
        binder.forField(sqft)
                .withValidator(v -> v == null || v > 0, "Square footage must be positive")
                .bind("squareFootage");
        binder.readBean(property);

        Button save = new Button("Save", e -> {
            try {
                binder.writeBean(property);
                repo.save(property);
                Notification.show("Property saved", 2000, Notification.Position.BOTTOM_START)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                onChange.run();
                close();
            } catch (ValidationException ex) {
                // binder already shows field errors
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancel = new Button("Cancel", e -> close());

        if (property.getId() != null) {
            Button delete = new Button("Delete", e -> {
                if (!leases.findByPropertyId(property.getId()).isEmpty()) {
                    Notification.show("Cannot delete: property has active leases", 3000,
                            Notification.Position.BOTTOM_START)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return;
                }
                repo.deleteById(property.getId());
                onChange.run();
                close();
            });
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            getFooter().add(delete);
        }
        getFooter().add(cancel, save);
    }
}
