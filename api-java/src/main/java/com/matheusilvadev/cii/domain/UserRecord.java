package com.matheusilvadev.cii.domain;

import org.jdbi.v3.core.mapper.reflect.ColumnName;

public record UserRecord(long id, String username, @ColumnName("password_hash") String passwordHash) {
}
