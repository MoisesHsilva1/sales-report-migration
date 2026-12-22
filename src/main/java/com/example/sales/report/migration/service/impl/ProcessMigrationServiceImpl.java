package com.example.sales.report.migration.service.impl;

import com.example.sales.report.dto.SalesReportParams;
import com.example.sales.report.migration.service.ProcessMigrationService;
import com.example.sales.report.model.SalesReportModel;
import com.example.sales.report.repository.SalesReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Objects;

@RequiredArgsConstructor
@Service
public class ProcessMigrationServiceImpl implements ProcessMigrationService {

    private final SalesReportRepository salesReportRepository;

    @Override
    public SalesReportModel insertReport(SalesReportParams params) {
        Objects.requireNonNull(params, "Report parameters must not be null");

        if (!StringUtils.hasText(params.getName())) {
            throw new IllegalArgumentException("Report name must not be blank");
        }

        return salesReportRepository.findReportByName(params.getName())
                .orElseGet(() -> saveReport(params));
    }

    @Override
    public void rollbackReport(String reportName) {
        if (!StringUtils.hasText(reportName)) {
            throw new IllegalArgumentException("Report name must not be blank");
        }

        salesReportRepository.deleteByName(reportName);
    }

    private SalesReportModel saveReport(SalesReportParams params) {
        SalesReportModel report = new SalesReportModel();
        report.setName(params.getName());
        report.setStatus(params.getStatus());
        report.setGranularity(params.getGranularity());
        report.setPeriod(params.getPeriod());
        report.setCriteria(params.getCriteria());
        report.setBranches(params.getBranches() == null
                ? new ArrayList<>()
                : new ArrayList<>(params.getBranches()));

        return salesReportRepository.save(report);
    }
}

