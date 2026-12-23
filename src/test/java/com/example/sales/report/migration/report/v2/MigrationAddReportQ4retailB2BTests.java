package com.example.sales.report.migration.report.v2;

import com.example.sales.report.Util;
import com.example.sales.report.dto.SalesReportParams;
import com.example.sales.report.migration.runner.MigrationBuilderJSON;
import com.example.sales.report.migration.service.impl.ProcessMigrationServiceImpl;
import com.example.sales.report.model.enums.ReportGranularity;
import com.example.sales.report.model.enums.ReportStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MigrationAddReportQ4retailB2BTests {

    private final MigrationBuilderJSON migrationBuilderJSON =
            new MigrationBuilderJSON(new Util(new ObjectMapper().findAndRegisterModules()));
    private final ProcessMigrationServiceImpl processMigrationService = mock(ProcessMigrationServiceImpl.class);
    private final _0002__MigrationAddReportQ4retailB2B migration = new _0002__MigrationAddReportQ4retailB2B();

    @Test
    void parsesVersionedJsonAndInsertsReportDuringApply() {
        migration.apply(migrationBuilderJSON, processMigrationService);

        ArgumentCaptor<SalesReportParams> captor = ArgumentCaptor.forClass(SalesReportParams.class);
        verify(processMigrationService).insertReport(captor.capture());

        SalesReportParams params = captor.getValue();
        assertThat(params.getName()).isEqualTo("REPORT_Q4_RETAIL_B2B");
        assertThat(params.getStatus()).isEqualTo(ReportStatus.OPEN);
        assertThat(params.getGranularity()).isEqualTo(ReportGranularity.YEAR);
        assertThat(params.getPeriod().getQuarter()).isEqualTo(4);
        assertThat(params.getCriteria().getSellingProgram()).isEqualTo("RETAIL");
        assertThat(params.getBranches()).isEmpty();
    }

    @Test
    void rollsBackReportThroughMigrationService() {
        migration.rollback(processMigrationService);

        verify(processMigrationService).rollbackReport("REPORT_Q4_RETAIL_B2B");
    }
}
