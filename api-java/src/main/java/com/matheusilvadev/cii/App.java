package com.matheusilvadev.cii;

import com.matheusilvadev.cii.config.DatabaseConfig;
import com.matheusilvadev.cii.config.MetricsConfig;
import com.matheusilvadev.cii.error.AppException;
import com.matheusilvadev.cii.error.ErrorResponse;
import com.matheusilvadev.cii.routes.ApiRoutes;
import com.matheusilvadev.cii.routes.FrontendRoutes;
import io.javalin.Javalin;
import io.javalin.micrometer.MicrometerPlugin;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.jdbi.v3.core.Jdbi;

public class App {
    public static void main(String[] args) {
        PrometheusMeterRegistry metricsRegistry = MetricsConfig.createRegistry();
        Jdbi jdbi = DatabaseConfig.initializeJdbi();

        Javalin app = Javalin.create(config -> {
            config.useVirtualThreads = true;
            config.registerPlugin(new MicrometerPlugin(micrometerConfig -> {
                micrometerConfig.registry = metricsRegistry;
            }));
        });

        app.exception(AppException.class, (exception, ctx) ->
                ctx.status(exception.error().status()).json(new ErrorResponse(exception.getMessage())));
        app.exception(Exception.class, (exception, ctx) ->
                ctx.status(500).json(new ErrorResponse("Internal Server Error")));

        app.get("/health", ctx -> ctx.result("API Java Ativa - Virtual Threads Habilitadas"));
        app.get("/metrics", ctx -> ctx.contentType("text/plain; version=0.0.4").result(metricsRegistry.scrape()));

        new ApiRoutes(jdbi).register(app);
        new FrontendRoutes(jdbi).register(app);

        app.start(8080);
    }
}