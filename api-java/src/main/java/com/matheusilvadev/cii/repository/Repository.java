package com.matheusilvadev.cii.repository;

import com.matheusilvadev.cii.domain.Asset;
import com.matheusilvadev.cii.domain.UserRecord;
import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;
import java.util.Optional;

public interface Repository {
    @SqlQuery("""
            SELECT id, name, unit_value
            FROM assets;
            """)
    @RegisterConstructorMapper(Asset.class)
    List<Asset> listAssets();

    @SqlQuery("""
            INSERT INTO assets (name, unit_value)
            VALUES (:name, :unitValue)
            RETURNING id, name, unit_value;
            """)
    @RegisterConstructorMapper(Asset.class)
    Asset createAsset(@Bind("name") String name, @Bind("unitValue") double unitValue);

    @SqlQuery("""
            UPDATE assets
            SET name=COALESCE(:name, name),
                unit_value=COALESCE(:unitValue, unit_value)
            WHERE id=:id
            RETURNING id, name, unit_value;
            """)
    @RegisterConstructorMapper(Asset.class)
    Optional<Asset> updateAsset(
            @Bind("id") long id,
            @Bind("name") String name,
            @Bind("unitValue") Double unitValue
    );

    @SqlQuery("""
            INSERT INTO users (username, password_hash)
            VALUES (:username, :passwordHash)
            RETURNING id, username, password_hash;
            """)
    @RegisterConstructorMapper(UserRecord.class)
    UserRecord addUser(@Bind("username") String username, @Bind("passwordHash") String passwordHash);

    @SqlQuery("""
            SELECT id, username, password_hash
            FROM users
            WHERE username = :username;
            """)
    @RegisterConstructorMapper(UserRecord.class)
    Optional<UserRecord> getUserByName(@Bind("username") String username);
}
