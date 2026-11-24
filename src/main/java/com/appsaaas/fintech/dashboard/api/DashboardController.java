package com.appsaaas.fintech.dashboard.api;

import com.appsaaas.fintech.dashboard.api.dto.MonthlyCashFlowResponse;
import com.appsaaas.fintech.dashboard.application.DashboardService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public MonthlyCashFlowResponse getMonthlyCashFlow(
            @RequestParam(required = false) LocalDate month,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID tenantId = extractTenantId(jwt);
        LocalDate selectedMonth = month == null
                ? LocalDate.now().withDayOfMonth(1)
                : month;

        return dashboardService.getMonthlyCashFlow(tenantId, selectedMonth);
    }

    private UUID extractTenantId(Jwt jwt) {
        String tenantId = jwt.getClaimAsString("tenantId");
        if (tenantId == null || tenantId.isBlank()) {
            throw new AccessDeniedException("Tenant access required");
        }
        return UUID.fromString(tenantId);
    }
}
