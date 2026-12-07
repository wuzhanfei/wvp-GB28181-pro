package com.genersoft.iot.vmp.internal.push.bean;

import lombok.Data;

/**
 * 开放推流签名请求
 */
@Data
public class PushSignReq {

    /**
     * 推流 app
     */
    private String app;

    /**
     * 推流流名
     */
    private String stream;

    /**
     * 过期时间（秒级时间戳的十六进制）
     */
    private String time;

}
