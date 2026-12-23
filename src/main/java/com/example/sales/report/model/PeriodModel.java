package com.example.sales.report.model;


import io.flamingock.api.annotations.NonLockGuarded;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@NonLockGuarded
public class PeriodModel {
    private Integer year;

    private Integer quarter;

    private LocalDate startDate;

    private LocalDate endDate;
}
