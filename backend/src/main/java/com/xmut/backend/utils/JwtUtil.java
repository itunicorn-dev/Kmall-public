package com.xmut.backend.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.context.annotation.Configuration;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * jwt工具类
 */
@Configuration
public class JwtUtil {

    private static long EXPIRATION_TIME = 3600000 * 24; // 24 hour

    private static String SECRET = "MDk4ZjZiY2Q0NjIxZDM3M2NhZGU0ZTgzMjY34DFDSSSd";// 秘钥

    private static final String USER_ID = "id";
    private static final String TIME = "currentTime";

    /**
     * 生成jwtToken
     *
     * @param id
     * @return
     */
    public static String generateToken(String id) {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put(USER_ID, id);

        String jwt = Jwts.builder().setClaims(map).setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS512, SECRET).compact();
        return jwt;//token
    }

    public static String generateTokenByTime(String id) {
        HashMap<String, Object> map = new HashMap<String, Object>();
        map.put(USER_ID, id);
        map.put(TIME, DateTool.getCurrTime());

        String jwt = Jwts.builder().setClaims(map).setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS512, SECRET).compact();
        return jwt;//token
    }

    /**
     * 校验jwtToken
     *
     * @param token
     * @return
     */
    public static Result validateToken(String token) {

        Result result = new Result();

        if (token == null || "".equals(token.trim())) {
            result.fail("missing token");
            return result;
        }

        try {
            Map<String, Object> body = Jwts.parser().setSigningKey(SECRET).parseClaimsJws(token).getBody();
            Object idObj = body.get(USER_ID);
            String id = idObj == null ? null : String.valueOf(idObj);

            if (id == null || "".equals(id.trim())) {
                result.fail("Wrong token without id");
                return result;
            }

            result.setData(id);
            return result;
        } catch (Exception e) {
            result.fail(e.toString());
            return result;
        }

    }
}
