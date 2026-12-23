package com.example.sales.report.model;


import io.flamingock.api.annotations.NonLockGuarded;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@NonLockGuarded
public class CriteriaModel {
    private String sellingProgram;

    private String customerRelationship;
}
