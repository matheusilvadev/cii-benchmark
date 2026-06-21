package com.matheusilvadev.cii.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jdbi.v3.core.mapper.reflect.ColumnName;

public record Asset(
        long id,
        String name,
        @ColumnName("unit_value") @JsonProperty("unit_value") double unitValue
) {
}
