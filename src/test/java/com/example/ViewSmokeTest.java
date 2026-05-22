package com.example;

import com.example.alerts.AlertsView;
import com.example.dashboard.DashboardView;
import com.example.dashboard.RentSummaryView;
import com.example.leases.LeaseDetailView;
import com.example.leases.LeaseListView;
import com.example.maintenance.MaintenanceDetailView;
import com.example.maintenance.MaintenanceListView;
import com.example.properties.PropertyDetailView;
import com.example.properties.PropertyListView;
import com.example.tenants.TenantDetailView;
import com.example.tenants.TenantListView;
import com.vaadin.browserless.SpringBrowserlessTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Boots the full application context for each test and verifies every route
 * can be navigated to without throwing during view construction / beforeEnter.
 * If a view throws, navigate() rethrows — so the test fails loudly.
 */
@SpringBootTest
class ViewSmokeTest extends SpringBrowserlessTest {

    @Test
    void dashboard() { assertNotNull(navigate(DashboardView.class)); }

    @Test
    void rentSummary() { assertNotNull(navigate(RentSummaryView.class)); }

    @Test
    void alerts() { assertNotNull(navigate(AlertsView.class)); }

    @Test
    void propertyList() { assertNotNull(navigate(PropertyListView.class)); }

    @Test
    void propertyDetail() {
        assertNotNull(navigate(PropertyDetailView.class, Map.of("id", "1")));
    }

    @Test
    void tenantList() { assertNotNull(navigate(TenantListView.class)); }

    @Test
    void tenantDetail() {
        assertNotNull(navigate(TenantDetailView.class, Map.of("id", "1")));
    }

    @Test
    void leaseList() { assertNotNull(navigate(LeaseListView.class)); }

    @Test
    void leaseDetail() {
        assertNotNull(navigate(LeaseDetailView.class, Map.of("id", "1")));
    }

    @Test
    void leaseRentRoll() {
        assertNotNull(navigate("leases/1/rent-roll", LeaseDetailView.class));
    }

    @Test
    void leaseCam() {
        assertNotNull(navigate("leases/1/cam", LeaseDetailView.class));
    }

    @Test
    void leaseDocuments() {
        assertNotNull(navigate("leases/1/documents", LeaseDetailView.class));
    }

    @Test
    void maintenanceList() { assertNotNull(navigate(MaintenanceListView.class)); }

    @Test
    void maintenanceDetail() {
        assertNotNull(navigate(MaintenanceDetailView.class, Map.of("id", "1")));
    }
}
