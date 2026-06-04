package com.demo.ss19_b2;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class SecureTokenService {

    private static final long ACCESS_TOKEN_EXPIRATION_MINUTES = 15;

    private Key getSigningKey() {
        String secretKeyEnv = System.getenv("JWT_SECRET_KEY");
        if (secretKeyEnv == null || secretKeyEnv.isEmpty()) {
            secretKeyEnv = "ChuoiBiMatMacDinhPhaiDaiTren32KyTuChoAnToan";
        }
        return Keys.hmacShaKeyFor(secretKeyEnv.getBytes());
    }

    public String generateAccessToken(String username) {
        Instant now = Instant.now();
        Instant expiry = now.plus(ACCESS_TOKEN_EXPIRATION_MINUTES, ChronoUnit.MINUTES);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            System.out.println("Canh bao: Token khong hop le! " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        SecureTokenService service = new SecureTokenService();
        String username = "newbie_coder";

        System.out.println("=== TEST 1: KIEM TRA TOKEN HOP LE ===");
        String tokenHopLe = service.generateAccessToken(username);
        System.out.println("Token cap ra: " + tokenHopLe);
        System.out.println("Kiem tra token hop le: " + service.validateToken(tokenHopLe));

        System.out.println("\n=== TEST 2: MO PHONG KE XAU DUNG SAI KHOA SECRET ===");
        String khoaCuaKeXau = "KhoaBiMatDoanMoKhongChinhXac12345";
        Key attackerKey = Keys.hmacShaKeyFor(khoaCuaKeXau.getBytes());
        String tokenGiaMao = Jwts.builder()
                .setSubject("admin")
                .setIssuedAt(new Date())
                .setExpiration(Date.from(Instant.now().plus(15, ChronoUnit.MINUTES)))
                .signWith(attackerKey, SignatureAlgorithm.HS256)
                .compact();
        System.out.println("Token gia mao: " + tokenGiaMao);
        System.out.println("Ket qua he thong check token gia: " + service.validateToken(tokenGiaMao));

        System.out.println("\n=== TEST 3: CHUNG MINH THOI GIAN HET HAN (15 PHUT) ===");
        Claims claims = Jwts.parser()
                .setSigningKey(service.getSigningKey()).build().parseClaimsJws(tokenHopLe).getBody();
        long thoiGianTao = claims.getIssuedAt().getTime();
        long thoiGianHetHan = claims.getExpiration().getTime();
        long soPhutTonTai = (thoiGianHetHan - thoiGianTao) / (60 * 1000);
        System.out.println("Token se het han sau: " + soPhutTonTai + " phut");

        System.out.println("\n=== TEST 4: THU THREAD.SLEEP DE CHECK TOKEN ===");
        System.out.println("Cho 2 giay...");
        Thread.sleep(2000);
        System.out.println("Kiem tra lai token sau khi cho: " + service.validateToken(tokenHopLe));
    }
}
