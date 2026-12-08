package com.genersoft.iot.vmp.internal.push.bean;

import lombok.Data;

/**
 * 开放推流签名响应
 */
@Data
public class PushSignVO {

    /**
     * 签名（HMAC-SHA256 时间槽，十六进制字符串）
     */
    private String sign;

}
