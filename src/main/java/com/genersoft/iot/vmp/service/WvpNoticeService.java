package com.genersoft.iot.vmp.service;

public interface WvpNoticeService {

    /**
     * 推送流开启关闭通知
     * @param app
     * @param streamName
     * @param action
     */
    void sendZlmStreamHook(String app,String streamName,Integer action);

    /**
     * 推送开放推流状态通知
     * @param app 推流 app
     * @param streamName 流名
     * @param action 1-上线 0-下线
     * @param mediaServerId 媒体服务器ID
     * @param eventTime 事件时间(ms)
     */
    void sendOpenPushNotice(String app, String streamName, Integer action, String mediaServerId, Long eventTime);
}
