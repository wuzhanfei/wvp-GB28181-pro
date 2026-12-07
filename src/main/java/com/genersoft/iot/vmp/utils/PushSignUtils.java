package com.genersoft.iot.vmp.utils;

import cn.hutool.core.util.HexUtil;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 开放推流签名工具（参考腾讯云 time + sign 方式）
 * <p>
 * time 可选：为空时 sign = hex(HMAC-SHA256(secret, app + "\n" + stream + "\n"))，地址无过期时间；
 * time 不为空时为过期时间（秒级时间戳的十六进制），并校验过期。
 * sign 统一截断为 128 bit（32 位 hex）。
 */
public class PushSignUtils {

    /**
     * 开放推流 app（固定标识）
     */
    public static final String OPEN_PUSH_APP = "open_push";

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private static final String SEPARATOR = "\n";

    /**
     * 签名截断长度：128 bit
     */
    private static final int SIGN_LENGTH = 32;

    private PushSignUtils() {
    }

    /**
     * 签发签名
     *
     * @param secret HMAC 密钥
     * @param app    推流 app
     * @param stream 推流流名
     * @param time   过期时间（秒级时间戳的十六进制），可为空
     */
    public static String sign(String secret, String app, String stream, String time) {
        return hmacHex(secret, app, stream, StringUtils.defaultString(time)).substring(0, SIGN_LENGTH);
    }

    /**
     * 校验签名：time 非空时校验过期，随后 HMAC 恒定时间比较
     */
    public static boolean verify(String secret, String app, String stream, String time, String sign) {
        if (StringUtils.isAnyBlank(secret, app, stream, sign)) {
            return false;
        }
        String timeSlot = StringUtils.defaultString(time);
        if (StringUtils.isNotBlank(timeSlot)) {
            long expireAt;
            try {
                expireAt = Long.parseLong(timeSlot, 16);
            } catch (NumberFormatException e) {
                return false;
            }
            if (expireAt < System.currentTimeMillis() / 1000) {
                return false;
            }
        }
        String expected = sign(secret, app, stream, timeSlot);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                sign.getBytes(StandardCharsets.UTF_8));
    }

    private static String hmacHex(String secret, String app, String stream, String time) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] digest = mac.doFinal((app + SEPARATOR + stream + SEPARATOR + time)
                    .getBytes(StandardCharsets.UTF_8));
            return HexUtil.encodeHexStr(digest);
        } catch (Exception e) {
            throw new IllegalStateException("推流签名计算失败", e);
        }
    }

}
