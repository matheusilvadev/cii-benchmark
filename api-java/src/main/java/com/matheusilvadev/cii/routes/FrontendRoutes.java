package com.matheusilvadev.cii.routes;

import com.matheusilvadev.cii.auth.AuthService;
import com.matheusilvadev.cii.domain.User;
import com.matheusilvadev.cii.repository.Repository;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jdbi.v3.core.Jdbi;

import java.util.Optional;

public class FrontendRoutes {
    private final Jdbi jdbi;

    public FrontendRoutes(Jdbi jdbi) {
        this.jdbi = jdbi;
    }

    public void register(Javalin app) {
        app.get("/", this::index);
        app.get("/login", this::loginPage);
        app.post("/login", this::login);
    }

    private void index(Context ctx) {
        Optional<User> user = AuthService.optionalUser(ctx);
        if (user.isPresent()) {
            ctx.html("Hello, " + user.get().username());
            return;
        }

        redirectSeeOther(ctx, "/login");
    }

    private void loginPage(Context ctx) {
        ctx.html("""
                <!doctype html>
                <html lang="en">
                <body>
                  <form method="post" action="/login">
                    <input name="username" />
                    <input name="password" type="password" />
                    <button type="submit">Login</button>
                  </form>
                </body>
                </html>
                """);
    }

    private void login(Context ctx) {
        String username = ctx.formParam("username");
        String password = ctx.formParam("password");
        User user = jdbi.withExtension(Repository.class,
                repository -> AuthService.authenticateOrRegister(username, password, repository));
        ctx.header("Set-Cookie", "token=" + AuthService.generateToken(user) + "; Path=/; HttpOnly; SameSite=Lax");
        redirectSeeOther(ctx, "/");
    }

    private static void redirectSeeOther(Context ctx, String location) {
        ctx.status(303);
        ctx.header("Location", location);
    }
}
