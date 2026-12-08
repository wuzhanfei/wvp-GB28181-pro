package com.genersoft.iot.vmp.internal.push.bean;

import lombok.Data;

/**
 * 开放推流状态通知（WVP -> 平台）
 */
@Data
public class OpenPushNoticeDto {

    /**
     * 推流 app
     */
    private String app;

    /**
     * 推流流名
     */
    private String stream;

    /**
     * 1-上线 0-下线
     */
    private Integer action;

    /**
     * 媒体服务器ID
     */
    private String mediaServerId;

    /**
     * 事件时间(ms)
     */
    private Long eventTime;

}
