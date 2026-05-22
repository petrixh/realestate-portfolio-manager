package com.example.leases;

import com.example.domain.CAMReconciliation;
import com.example.domain.CAMReconciliationRepository;
import com.example.domain.Document;
import com.example.domain.DocumentRepository;
import com.example.domain.Lease;
import com.example.domain.LeaseService;
import com.example.domain.PropertyRepository;
import com.example.domain.RentPayment;
import com.example.domain.RentPaymentRepository;
import com.example.domain.TenantRepository;
import com.example.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

@PageTitle("Lease")
@Route(value = "leases/:id", layout = MainLayout.class)
@RouteAlias(value = "leases/:id/rent-roll", layout = MainLayout.class)
@RouteAlias(value = "leases/:id/cam", layout = MainLayout.class)
@RouteAlias(value = "leases/:id/documents", layout = MainLayout.class)
@AnonymousAllowed
public class LeaseDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final LeaseService leaseService;
    private final PropertyRepository properties;
    private final TenantRepository tenants;
    private final RentPaymentRepository rentPayments;
    private final CAMReconciliationRepository camRepo;
    private final DocumentRepository documents;

    private Lease lease;
    private final VerticalLayout body = new VerticalLayout();

    public LeaseDetailView(LeaseService leaseService, PropertyRepository properties,
                           TenantRepository tenants, RentPaymentRepository rentPayments,
                           CAMReconciliationRepository camRepo, DocumentRepository documents) {
        this.leaseService = leaseService;
        this.properties = properties;
        this.tenants = tenants;
        this.rentPayments = rentPayments;
        this.camRepo = camRepo;
        this.documents = documents;
        setSizeFull();
        setPadding(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Long id = event.getRouteParameters().getLong("id").orElse(null);
        removeAll();
        if (id == null) { add(new Paragraph("Missing id.")); return; }
        try {
            lease = leaseService.findById(id);
        } catch (Exception e) {
            add(new Paragraph("Lease not found."));
            return;
        }

        HorizontalLayout header = new HorizontalLayout(
                new H3("Lease " + lease.getLeaseNumber()),
                LeaseListView.statusBadge(lease.getStatus()));
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.add(new Button("Edit", e -> new LeaseEditorDialog(lease, leaseService, properties,
                tenants, () -> beforeEnter(event)).open()));
        header.add(new Button("Back", e -> getUI().ifPresent(ui -> ui.navigate("leases"))));
        add(header);

        Tab details = new Tab("Details");
        Tab rentRoll = new Tab("Rent roll");
        Tab cam = new Tab("CAM");
        Tab docs = new Tab("Documents");
        Tabs tabs = new Tabs(details, rentRoll, cam, docs);

        String path = event.getLocation().getPath();
        if (path.endsWith("/rent-roll")) tabs.setSelectedTab(rentRoll);
        else if (path.endsWith("/cam")) tabs.setSelectedTab(cam);
        else if (path.endsWith("/documents")) tabs.setSelectedTab(docs);

        tabs.addSelectedChangeListener(e -> renderTab(tabs.getSelectedTab().getLabel()));
        add(tabs);

        body.setPadding(false);
        add(body);
        renderTab(tabs.getSelectedTab().getLabel());
    }

    private void renderTab(String label) {
        body.removeAll();
        switch (label) {
            case "Details" -> renderDetails();
            case "Rent roll" -> renderRentRoll();
            case "CAM" -> renderCam();
            case "Documents" -> renderDocuments();
        }
    }

    private void renderDetails() {
        body.add(field("Property", properties.findById(lease.getPropertyId()).map(p -> p.getName()).orElse("—")));
        body.add(field("Tenant", tenants.findById(lease.getTenantId()).map(t -> t.getName()).orElse("—")));
        body.add(field("Start date", String.valueOf(lease.getStartDate())));
        body.add(field("End date", String.valueOf(lease.getEndDate())));
        body.add(field("Renewal deadline", String.valueOf(lease.getRenewalDeadlineDate())));
        body.add(field("Annual rent", lease.getAnnualRent() == null ? "—" : "$" + lease.getAnnualRent()));
        body.add(field("Rent frequency", lease.getRentFrequency().name().toLowerCase()));
        body.add(field("Periodic rent", "$" + lease.periodicRentAmount()));
        if (lease.getNotes() != null && !lease.getNotes().isBlank()) {
            body.add(new H4("Notes"));
            body.add(new Paragraph(lease.getNotes()));
        }
    }

    private void renderRentRoll() {
        Grid<RentPayment> grid = new Grid<>(RentPayment.class, false);
        grid.addColumn(RentPayment::getDueDate).setHeader("Due date").setAutoWidth(true);
        grid.addColumn(p -> "$" + p.getRentAmount()).setHeader("Amount").setAutoWidth(true);
        grid.addColumn(RentPayment::getPaidDate).setHeader("Paid date").setAutoWidth(true);
        grid.addComponentColumn(p -> {
            Span badge = new Span(p.getStatus().name().toLowerCase());
            badge.getStyle().set("padding", "2px 8px");
            badge.getStyle().set("border-radius", "var(--vaadin-radius-s)");
            badge.getStyle().set("font-size", "var(--aura-font-size-xs)");
            badge.getStyle().set("background", switch (p.getStatus()) {
                case PAID -> "var(--aura-green-surface, var(--vaadin-background-container))";
                case PENDING -> "var(--vaadin-background-container)";
                case OVERDUE -> "var(--aura-red-surface, var(--vaadin-background-container))";
            });
            return badge;
        }).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(p -> {
            if (p.getPaidDate() != null) return new Span("");
            Button pay = new Button("Record payment", e -> {
                p.setPaidDate(LocalDate.now());
                p.setStatus(RentPayment.Status.PAID);
                rentPayments.save(p);
                renderRentRoll();
            });
            pay.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            return pay;
        }).setHeader("").setAutoWidth(true);
        grid.setItems(rentPayments.findByLeaseId(lease.getId()));
        grid.setAllRowsVisible(true);
        body.add(grid);
    }

    private void renderCam() {
        Button add = new Button("New reconciliation", e -> openCamDialog(new CAMReconciliation()));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        body.add(add);

        Grid<CAMReconciliation> grid = new Grid<>(CAMReconciliation.class, false);
        grid.addColumn(CAMReconciliation::getFiscalYear).setHeader("Year").setAutoWidth(true);
        grid.addColumn(c -> c.getEstimatedCharges() == null ? "—" : "$" + c.getEstimatedCharges())
                .setHeader("Estimated").setAutoWidth(true);
        grid.addColumn(c -> c.getActualCharges() == null ? "—" : "$" + c.getActualCharges())
                .setHeader("Actual").setAutoWidth(true);
        grid.addColumn(c -> c.getBalanceDue() == null ? "—" : "$" + c.getBalanceDue())
                .setHeader("Balance").setAutoWidth(true);
        grid.addColumn(c -> c.getStatus().name().toLowerCase()).setHeader("Status").setAutoWidth(true);
        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) { openCamDialog(e.getValue()); grid.deselectAll(); }
        });
        grid.setItems(camRepo.findByLeaseId(lease.getId()));
        grid.setAllRowsVisible(true);
        body.add(grid);
    }

    private void openCamDialog(CAMReconciliation cam) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(cam.getId() == null ? "New CAM reconciliation" : "Edit reconciliation");
        IntegerField fiscalYear = new IntegerField("Fiscal year");
        fiscalYear.setValue(cam.getFiscalYear() != null ? cam.getFiscalYear() : LocalDate.now().getYear());
        BigDecimalField estimated = new BigDecimalField("Estimated charges");
        estimated.setValue(cam.getEstimatedCharges());
        BigDecimalField actual = new BigDecimalField("Actual charges");
        actual.setValue(cam.getActualCharges());
        ComboBox<CAMReconciliation.Status> status = new ComboBox<>("Status");
        status.setItems(Arrays.asList(CAMReconciliation.Status.values()));
        status.setValue(cam.getStatus());
        FormLayout form = new FormLayout(fiscalYear, estimated, actual, status);
        dialog.add(form);

        Button save = new Button("Save", e -> {
            // BR-02: actual only allowed after estimated
            if (actual.getValue() != null && estimated.getValue() == null) {
                Notification.show("Enter estimated charges before actuals", 3000,
                        Notification.Position.BOTTOM_START)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            // BR-06: no duplicate per (lease, year)
            if (cam.getId() == null) {
                var existing = camRepo.findByLeaseAndYear(lease.getId(), fiscalYear.getValue());
                if (existing.isPresent()) {
                    Notification.show("Reconciliation already exists for that year", 3000,
                            Notification.Position.BOTTOM_START)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return;
                }
            }
            cam.setLeaseId(lease.getId());
            cam.setFiscalYear(fiscalYear.getValue());
            cam.setEstimatedCharges(estimated.getValue());
            cam.setActualCharges(actual.getValue());
            cam.setStatus(status.getValue() != null ? status.getValue() : CAMReconciliation.Status.PENDING);
            cam.recalcBalance();
            if (cam.getStatus() == CAMReconciliation.Status.COMPLETED && cam.getReconciliationDate() == null) {
                cam.setReconciliationDate(LocalDate.now());
            }
            camRepo.save(cam);
            dialog.close();
            renderCam();
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancel = new Button("Cancel", e -> dialog.close());
        dialog.getFooter().add(cancel, save);
        dialog.open();
    }

    private void renderDocuments() {
        body.add(new H4("Upload document"));
        ComboBox<Document.Type> typeBox = new ComboBox<>("Document type");
        typeBox.setItems(Arrays.asList(Document.Type.values()));
        typeBox.setValue(Document.Type.OTHER);
        body.add(typeBox);

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setMaxFileSize(50 * 1024 * 1024); // 50 MB
        upload.setAcceptedFileTypes(".pdf", ".doc", ".docx", ".txt", "image/*");
        upload.addSucceededListener(event -> {
            Document doc = new Document();
            doc.setLeaseId(lease.getId());
            doc.setDocumentType(typeBox.getValue());
            doc.setFileName(event.getFileName());
            doc.setFileSize(event.getContentLength());
            doc.setDocumentPath("inmem://" + event.getFileName()); // in-memory placeholder
            documents.save(doc);
            renderDocuments();
        });
        upload.addFileRejectedListener(e -> Notification.show(e.getErrorMessage(), 3000,
                Notification.Position.BOTTOM_START).addThemeVariants(NotificationVariant.LUMO_ERROR));
        body.add(upload);

        Grid<Document> grid = new Grid<>(Document.class, false);
        grid.addColumn(Document::getFileName).setHeader("File").setFlexGrow(1);
        grid.addColumn(d -> d.getDocumentType().name().toLowerCase().replace('_', ' '))
                .setHeader("Type").setAutoWidth(true);
        grid.addColumn(Document::getUploadDate).setHeader("Uploaded").setAutoWidth(true);
        grid.addColumn(d -> humanSize(d.getFileSize())).setHeader("Size").setAutoWidth(true);
        grid.addComponentColumn(d -> {
            Button del = new Button("Delete", e -> {
                documents.deleteById(d.getId());
                renderDocuments();
            });
            del.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            return del;
        }).setHeader("").setAutoWidth(true);
        grid.setItems(documents.findByLeaseId(lease.getId()));
        grid.setAllRowsVisible(true);
        body.add(grid);
    }

    private static String humanSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return (size / 1024) + " KB";
        return String.format("%.1f MB", size / (1024.0 * 1024.0));
    }

    private HorizontalLayout field(String label, String value) {
        Span l = new Span(label + ":");
        l.getStyle().set("color", "var(--vaadin-text-color-secondary)");
        l.getStyle().set("min-width", "160px");
        Span v = new Span(value == null || "null".equals(value) ? "—" : value);
        HorizontalLayout row = new HorizontalLayout(l, v);
        row.setSpacing(true);
        return row;
    }
}
