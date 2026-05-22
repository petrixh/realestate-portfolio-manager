package com.example.ui;

import com.example.dashboard.DashboardView;
import com.example.dashboard.RentSummaryView;
import com.example.alerts.AlertsView;
import com.example.leases.LeaseListView;
import com.example.maintenance.MaintenanceListView;
import com.example.properties.PropertyListView;
import com.example.tenants.TenantListView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Lease Portfolio Manager")
@AnonymousAllowed
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addHeaderContent();
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");
        H2 title = new H2("Lease Portfolio Manager");
        title.getStyle().set("font-size", "var(--aura-font-size-l)");
        title.getStyle().set("margin", "0");
        HorizontalLayout header = new HorizontalLayout(toggle, title);
        header.setAlignItems(HorizontalLayout.Alignment.CENTER);
        header.setSpacing(true);
        header.getStyle().set("padding-inline", "var(--vaadin-padding)");
        addToNavbar(header);
    }

    private void addDrawerContent() {
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Dashboard", DashboardView.class, VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem("Properties", PropertyListView.class, VaadinIcon.BUILDING.create()));
        nav.addItem(new SideNavItem("Tenants", TenantListView.class, VaadinIcon.USERS.create()));
        nav.addItem(new SideNavItem("Leases", LeaseListView.class, VaadinIcon.FILE_TEXT.create()));
        nav.addItem(new SideNavItem("Rent Summary", RentSummaryView.class, VaadinIcon.MONEY.create()));
        nav.addItem(new SideNavItem("Maintenance", MaintenanceListView.class, VaadinIcon.TOOLS.create()));
        nav.addItem(new SideNavItem("Alerts", AlertsView.class, VaadinIcon.BELL.create()));
        addToDrawer(nav);
    }
}
