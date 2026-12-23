package com.example.sales.report.migration.runner;

import com.example.sales.report.Util;
import com.example.sales.report.dto.SalesReportParams;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class MigrationBuilderJSON {

    private final Util util;

    public SalesReportParams validate(String reportResourcePath) {
        return util.parseJsonToType(loadReportJson(reportResourcePath), SalesReportParams.class);
    }

    private String loadReportJson(String resourcePath) {
        ClassPathResource classPathResource = new ClassPathResource(resourcePath);

        try {
            return StreamUtils.copyToString(classPathResource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Error while loading report JSON" + resourcePath, ex);
        }
    }

}
