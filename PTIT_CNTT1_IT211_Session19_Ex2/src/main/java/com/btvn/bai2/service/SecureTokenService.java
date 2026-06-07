package com.btvn.bai2.service;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

public class SecureTokenService {
    private static final String JWT_SECRET_ENV = System.getenv("JWT_SECRET_KEY");
    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private Key getSigningKey() {
        String secret = (JWT_SECRET_ENV != null && !JWT_SECRET_ENV.isEmpty())
                ? JWT_SECRET_ENV
                : "DefaultSecureKeyMustBeAtLeast32BytesLongForHS256!";
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccessToken(String username, long expirationMinutes) {
        Instant now = Instant.now();
        Instant expiry = now.plus(expirationMinutes, ChronoUnit.MINUTES);
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            System.out.println("Validation Error: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        SecureTokenService service = new SecureTokenService();
        String testUser = "trader_pro";

        System.out.println("=== KIỂM TRA BẢO MẬT HỆ THỐNG ===");

        System.out.println("\n1. Kịch bản: Kẻ tấn công dùng Secret Key giả để tạo Token admin...");
        Key fakeKey = Keys.hmacShaKeyFor("WrongSecretKeyThatDoesNotMatchTheSystemOne".getBytes());
        String forgedToken = Jwts.builder()
                .setSubject("admin")
                .setExpiration(Date.from(Instant.now().plus(15, ChronoUnit.MINUTES)))
                .signWith(fakeKey, SignatureAlgorithm.HS256)
                .compact();

        boolean isForgedValid = service.validateToken(forgedToken);
        System.out.println("Kết quả xác thực Token giả mạo: " + (isForgedValid ? "THÀNH CÔNG (NGUY HIỂM)" : "BỊ TỪ CHỐI (AN TOÀN)"));


        System.out.println("\n2. Kịch bản: Kiểm tra Token hết hạn sau 15 phút...");
        String shortLivedToken = service.generateAccessToken(testUser, 0);
        String expiredToken = Jwts.builder()
                .setSubject(testUser)
                .setExpiration(Date.from(Instant.now().minus(1, ChronoUnit.SECONDS)))
                .signWith(service.getSigningKey(), SignatureAlgorithm.HS256)
                .compact();

        System.out.println("Xác thực Token đã hết hạn: " + (service.validateToken(expiredToken) ? "CÒN HẠN" : "ĐÃ HẾT HẠN"));

        System.out.println("\n3. Mô phỏng thực tế: Tạo token 15 phút và kiểm tra...");
        String validToken = service.generateAccessToken(testUser, ACCESS_TOKEN_EXPIRATION_MINUTES);
        System.out.println("Token hợp lệ vừa tạo: " + (service.validateToken(validToken) ? "XÁC THỰC THÀNH CÔNG" : "THẤT BẠI"));

        System.out.println("\n--- HOÀN TẤT KIỂM TRA ---");
    }
}