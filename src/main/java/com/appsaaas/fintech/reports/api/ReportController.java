
package com.appsaaas.fintech.reports.api;

import com.appsaaas.fintech.reports.api.dto.CashFlowReportResponse;
import com.appsaaas.fintech.reports.api.dto.ReportResponse;
import com.appsaaas.fintech.reports.application.CashFlowReportService;
import com.appsaaas.fintech.reports.application.ReportService;

import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/api/reports")
public class ReportController {

    private final CashFlowReportService cashFlowReportService;
    private final ReportService reportService;

    public ReportController(
            CashFlowReportService cashFlowReportService,
            ReportService reportService
    ) {
        this.cashFlowReportService = cashFlowReportService;
        this.reportService = reportService;
    }

    // ========================================
    // RAPPORT CASH FLOW
    // ========================================

    @GetMapping("/cash-flow")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public CashFlowReportResponse getCashFlowReport(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @AuthenticationPrincipal Jwt jwt
    ) {
        return cashFlowReportService.getCashFlowReport(
                extractTenantId(jwt),
                startDate,
                endDate
        );
    }

    // ========================================
    // RAPPORT FINANCIER GÉNÉRAL
    // ========================================

    @GetMapping("/financial")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'USER')")
    public ReportResponse getFinancialReport(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @RequestParam(required = false)
            UUID accountId,

            @AuthenticationPrincipal Jwt jwt
    ) {
        return reportService.generateReport(
                extractTenantId(jwt),
                accountId,
                startDate,
                endDate
        );
    }

    // ========================================
    // EXTRACTION DU TENANT
    // ========================================

    private UUID extractTenantId(Jwt jwt) {

        String tenantId = jwt.getClaimAsString("tenantId");

        if (tenantId == null || tenantId.isBlank()) {
            throw new AccessDeniedException("Tenant access required");
        }

        return UUID.fromString(tenantId);
    }
}
