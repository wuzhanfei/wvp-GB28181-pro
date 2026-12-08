package com.genersoft.iot.vmp.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@ConfigurationProperties(prefix = "video")
@Configuration
public class VideoConfig {

    private String taskStreamApp = "check_task_proxy";

    private boolean taskStreamEnableMp4 = false;

    private String openPushApp = "open_push";

    /**
     * 开放推流 HMAC 密钥
     */
    private String openPushSecret = "wvp-4bLCNvEH7Ob6FueuAw";

    /**
     * 开放推流是否录制 mp4
     */
    private boolean openPushEnableMp4 = false;
}
