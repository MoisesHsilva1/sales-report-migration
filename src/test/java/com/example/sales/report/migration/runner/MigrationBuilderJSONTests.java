package com.example.sales.report.migration.runner;

import com.example.sales.report.Util;
import com.example.sales.report.dto.SalesReportParams;
import com.example.sales.report.model.enums.ReportGranularity;
import com.example.sales.report.model.enums.ReportStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MigrationBuilderJSONTests {

    private static final String V1_RESOURCE_PATH = "migration/report/v1/add-report-q3-retail-b2b-20261101.json";
    private static final String V2_RESOURCE_PATH = "migration/report/v2/add-report-q4-retail-b2b-20261222.json";

    private final MigrationBuilderJSON builder =
            new MigrationBuilderJSON(new Util(new ObjectMapper().findAndRegisterModules()));

    @Test
    void parsesVersionedReportJsonFromClasspath() {
        SalesReportParams params = builder.validate(V1_RESOURCE_PATH);

        assertThat(params).isNotNull();
        assertThat(params.getName()).isEqualTo("REPORT_Q3_RETAIL_B2B");
        assertThat(params.getStatus()).isEqualTo(ReportStatus.OPEN);
        assertThat(params.getGranularity()).isEqualTo(ReportGranularity.WEEK);
        assertThat(params.getPeriod().getQuarter()).isEqualTo(3);
        assertThat(params.getCriteria().getSellingProgram()).isEqualTo("RETAIL");
        assertThat(params.getBranches()).isEmpty();
    }

    @Test
    void parsesLatestReportJsonFromClasspath() {
        SalesReportParams params = builder.validate(V2_RESOURCE_PATH);

        assertThat(params).isNotNull();
        assertThat(params.getName()).isEqualTo("REPORT_Q4_RETAIL_B2B");
        assertThat(params.getStatus()).isEqualTo(ReportStatus.OPEN);
        assertThat(params.getGranularity()).isEqualTo(ReportGranularity.YEAR);
        assertThat(params.getPeriod().getQuarter()).isEqualTo(4);
        assertThat(params.getCriteria().getSellingProgram()).isEqualTo("RETAIL");
        assertThat(params.getBranches()).isEmpty();
    }

    @Test
    void failsWithHelpfulExceptionWhenResourceDoesNotExist() {
        assertThatThrownBy(() -> builder.validate("migration/report/missing.json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("migration/report/missing.json");
    }
}
