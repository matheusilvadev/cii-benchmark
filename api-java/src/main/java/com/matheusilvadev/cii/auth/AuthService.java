package com.matheusilvadev.cii.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.matheusilvadev.cii.domain.User;
import com.matheusilvadev.cii.domain.UserRecord;
import com.matheusilvadev.cii.error.AppError;
import com.matheusilvadev.cii.error.AppException;
import com.matheusilvadev.cii.repository.Repository;
import io.javalin.http.Context;
import org.jdbi.v3.core.statement.UnableToExecuteStatementException;

import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

public final class AuthService {
    private static final byte[] SECRET_KEY = "im-so-secret".getBytes(StandardCharsets.UTF_8);
    private static final String ADMIN_SECRET_KEY = "im-the-admin";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TOKEN_TTL_SECONDS = 600;
    private static final int HASH_ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    private AuthService() {
    }

    public static User authenticateOrRegister(String username, String password, Repository repository) {
        Optional<UserRecord> foundUser = repository.getUserByName(username);
        if (foundUser.isPresent()) {
            UserRecord userRecord = foundUser.get();
            if (!verifyPassword(password, userRecord.passwordHash())) {
                throw new AppException(AppError.INVALID_CREDENTIALS);
            }
            return new User(userRecord.id(), userRecord.username());
        }

        try {
            UserRecord userRecord = repository.addUser(username, hashPassword(password));
            return new User(userRecord.id(), userRecord.username());
        } catch (UnableToExecuteStatementException exception) {
            if (isUniqueViolation(exception)) {
                throw new AppException(AppError.USERNAME_TAKEN);
            }
            throw exception;
        }
    }

    public static String generateToken(User user) {
        try {
            String header = encodeJson(Map.of("alg", "HS256", "typ", "JWT"));
            String payload = encodeJson(Map.of(
                    "id", user.id(),
                    "username", user.username(),
                    "exp", Instant.now().getEpochSecond() + TOKEN_TTL_SECONDS
            ));
            String signingInput = header + "." + payload;
            return signingInput + "." + sign(signingInput);
        } catch (Exception exception) {
            throw new AppException(AppError.INTERNAL_SERVER_ERROR);
        }
    }

    public static User fromAuthToken(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid token");
            }

            String signingInput = parts[0] + "." + parts[1];
            if (!MessageDigestSupport.constantTimeEquals(sign(signingInput), parts[2])) {
                throw new IllegalArgumentException("Invalid signature");
            }

            Map<String, Object> claims = MAPPER.readValue(
                    base64UrlDecode(parts[1]),
                    new TypeReference<>() {
                    }
            );
            long expiration = ((Number) claims.get("exp")).longValue();
            if (expiration < Instant.now().getEpochSecond()) {
                throw new IllegalArgumentException("Expired token");
            }
            long id = ((Number) claims.get("id")).longValue();
            String username = (String) claims.get("username");
            return new User(id, username);
        } catch (Exception exception) {
            throw new AppException(AppError.INTERNAL_SERVER_ERROR);
        }
    }

    public static Optional<User> optionalUser(Context ctx) {
        String token = ctx.cookie("token");
        if (token == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(fromAuthToken(token));
        } catch (AppException exception) {
            return Optional.empty();
        }
    }

    public static void requireAdmin(Context ctx) {
        String authorization = ctx.header("Authorization");
        if (authorization == null) {
            throw new AppException(AppError.MISSING_AUTHORIZATION);
        }
        if (!ADMIN_SECRET_KEY.equals(authorization)) {
            throw new AppException(AppError.INVALID_CREDENTIALS);
        }
    }

    private static String hashPassword(String password) {
        try {
            byte[] salt = new byte[SALT_BYTES];
            RANDOM.nextBytes(salt);
            byte[] hash = pbkdf2(password, salt);
            return "pbkdf2$" + HASH_ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception exception) {
            throw new AppException(AppError.INTERNAL_SERVER_ERROR);
        }
    }

    private static boolean verifyPassword(String password, String passwordHash) {
        try {
            String[] parts = passwordHash.split("\\$");
            if (parts.length != 4 || !"pbkdf2".equals(parts[0])) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
            byte[] actualHash = pbkdf2(password, salt);
            return MessageDigestSupport.constantTimeEquals(expectedHash, actualHash);
        } catch (Exception exception) {
            return false;
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt) throws Exception {
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, HASH_ITERATIONS, HASH_BITS);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }

    private static String encodeJson(Map<String, ?> value) throws Exception {
        return base64UrlEncode(MAPPER.writeValueAsBytes(value));
    }

    private static String sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET_KEY, "HmacSHA256"));
        return base64UrlEncode(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }

    private static String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static byte[] base64UrlDecode(String value) {
        return Base64.getUrlDecoder().decode(value);
    }

    public static boolean isUniqueViolation(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof SQLException sqlException && "23505".equals(sqlException.getSQLState())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
