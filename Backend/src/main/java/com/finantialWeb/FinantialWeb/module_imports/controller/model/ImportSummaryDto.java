package com.finantialWeb.FinantialWeb.module_imports.controller.model;

import java.time.OffsetDateTime;

import com.finantialWeb.FinantialWeb.module_imports.data.model.Import;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportSummaryDto {

    private Long id;
    private String filename;
    private String bank;
    private OffsetDateTime importedAt;

    public static ImportSummaryDto from(Import importFile) {

        return ImportSummaryDto.builder()
                                    .id(importFile.getId())
                                    .filename(importFile.getFilename())
                                    .bank(importFile.getBank())
                                    .importedAt(importFile.getImportedAt())
                                    .build();
    }
}