package com.example.sales.report.migration.report.v2;


import com.example.sales.report.migration.runner.MigrationBuilderJSON;
import com.example.sales.report.migration.service.impl.ProcessMigrationServiceImpl;
import io.flamingock.api.annotations.Apply;
import io.flamingock.api.annotations.Change;
import io.flamingock.api.annotations.Rollback;
import io.flamingock.api.annotations.TargetSystem;

@TargetSystem(id = "mongodb")
@Change(id = "add-report-q4-retail-b2b-20261223", author = "Moises Henrique", transactional = false)
public class _0002__MigrationAddReportQ4retailB2B {

    private static final String REPORT_RESOURCE_PATH = "migration/report/v2/add-report-q4-retail-b2b-20261222.json";
    private static final String REPORT_NAME = "REPORT_Q4_RETAIL_B2B";

    @Apply
    public void apply(MigrationBuilderJSON migrationBuilderJSON, ProcessMigrationServiceImpl processMigrationService) {
        processMigrationService.insertReport(migrationBuilderJSON.validate(REPORT_RESOURCE_PATH));
    }

    @Rollback
    public void rollback(ProcessMigrationServiceImpl processMigrationService) {
        processMigrationService.rollbackReport(REPORT_NAME);
    }
}
