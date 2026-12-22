package com.example.sales.report.migration.service;

import com.example.sales.report.dto.SalesReportParams;
import com.example.sales.report.model.SalesReportModel;

public interface ProcessMigrationService {
    SalesReportModel insertReport(SalesReportParams params);
    void rollbackReport(String reportName);
}
