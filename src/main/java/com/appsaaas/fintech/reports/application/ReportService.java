
package com.appsaaas.fintech.reports.application;

import com.appsaaas.fintech.reports.api.dto.ReportResponse;
import com.appsaaas.fintech.reports.api.dto.ReportCurrencyTotalResponse;
import com.appsaaas.fintech.reports.api.dto.ReportCategoryTotalResponse;
import com.appsaaas.fintech.reports.api.dto.ReportMonthlyTotalResponse;

import com.appsaaas.fintech.reports.infrastructure.ReportRepository;
import com.appsaaas.fintech.accounts.infrastructure.AccountRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final ReportRepository reportRepository;
    private final AccountRepository accountRepository;

    public ReportService(
            ReportRepository reportRepository,
            AccountRepository accountRepository
    ) {
        this.reportRepository = reportRepository;
        this.accountRepository = accountRepository;
    }

    // ========================================
    // GÉNÉRER LE RAPPORT FINANCIER
    // ========================================

    public ReportResponse generateReport(
            UUID tenantId,
            UUID accountId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        validateDates(startDate, endDate);

        // Vérifier que le compte appartient au tenant.
        if (accountId != null) {

            accountRepository.findByIdAndTenant_Id(
                    accountId,
                    tenantId
            ).orElseThrow(() ->
                    new IllegalArgumentException("Account not found")
            );
        }

        // La date de fin est exclusive dans les requêtes JPQL.
        // On ajoute donc un jour pour inclure toute la journée demandée.
        LocalDate exclusiveEndDate = endDate.plusDays(1);

        // ========================================
        // 1. TOTAUX PAR DEVISE ET TYPE
        // ========================================

        List<ReportCurrencyTotalResponse> totals =
                reportRepository.getReportTotalsByCurrency(
                                tenantId,
                                accountId,
                                startDate,
                                exclusiveEndDate
                        )
                        .stream()
                        .map(item -> new ReportCurrencyTotalResponse(
                                item.getCurrency(),
                                item.getType(),
                                item.getTotalAmount()
                        ))
                        .toList();

        // ========================================
        // 2. TOTAUX PAR CATÉGORIE, DEVISE ET TYPE
        // ========================================

        List<ReportCategoryTotalResponse> categories =
                reportRepository.getReportTotalsByCategory(
                                tenantId,
                                accountId,
                                startDate,
                                exclusiveEndDate
                        )
                        .stream()
                        .map(item -> new ReportCategoryTotalResponse(
                                item.getCategoryId(),
                                item.getCategoryName(),
                                item.getType(),
                                item.getCurrency(),
                                item.getTotalAmount()
                        ))
                        .toList();

        // ========================================
        // 3. TOTAUX MENSUELS PAR DEVISE ET TYPE
        // ========================================

        List<ReportMonthlyTotalResponse> monthly =
                reportRepository.getReportMonthlyTotals(
                                tenantId,
                                accountId,
                                startDate,
                                exclusiveEndDate
                        )
                        .stream()
                        .map(item -> new ReportMonthlyTotalResponse(
                                item.getYear(),
                                item.getMonth(),
                                item.getCurrency(),
                                item.getType(),
                                item.getTotalAmount()
                        ))
                        .toList();

        return new ReportResponse(
                totals,
                categories,
                monthly
        );
    }

    // ========================================
    // VALIDATION DES DATES
    // ========================================

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must be on or before end date"
            );
        }
    }
}
