package com.matheusilvadev.cii.routes;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.matheusilvadev.cii.auth.AuthService;
import com.matheusilvadev.cii.domain.Asset;
import com.matheusilvadev.cii.error.AppError;
import com.matheusilvadev.cii.error.AppException;
import com.matheusilvadev.cii.repository.Repository;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;

public class ApiRoutes {
    private final Jdbi jdbi;

    public ApiRoutes(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    public void register(Javalin app) {
        app.get("/api/assets", this::listAssets);
        app.post("/api/assets", this::createAsset);
        app.patch("/api/assets", this::updateAsset);
    }

    private void listAssets(Context ctx) {
        ctx.json(jdbi.withExtension(Repository.class, Repository::listAssets));
    }

    private void createAsset(Context ctx) {
        AuthService.requireAdmin(ctx);
        CreateAssetRequest request = ctx.bodyAsClass(CreateAssetRequest.class);
        Asset asset;
        try {
            asset = jdbi.withExtension(Repository.class,
                    repository -> repository.createAsset(request.name(), request.unitValue()));
        } catch (UnableToExecuteStatementException exception) {
            if (AuthService.isUniqueViolation(exception)) {
                throw new AppException(AppError.ASSET_NAME_TAKEN);
            }
            throw exception;
        }
        ctx.json(asset);
    }

    private void updateAsset(Context ctx) {
        AuthService.requireAdmin(ctx);
        UpdateAssetRequest request = ctx.bodyAsClass(UpdateAssetRequest.class);
        Asset asset = jdbi.withExtension(Repository.class,
                        repository -> repository.updateAsset(request.id(), request.name(), request.unitValue()))
                .orElseThrow(() -> new AppException(AppError.ASSET_DOES_NOT_EXIST));
        ctx.json(asset);
    }

    public record CreateAssetRequest(String name, @JsonProperty("unit_value") double unitValue) {
    }

    public record UpdateAssetRequest(long id, String name, @JsonProperty("unit_value") Double unitValue) {
    }
}
