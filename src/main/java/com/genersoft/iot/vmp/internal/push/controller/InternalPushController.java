package com.genersoft.iot.vmp.internal.push.controller;

import com.genersoft.iot.vmp.conf.VideoConfig;
import com.genersoft.iot.vmp.conf.exception.ControllerException;
import com.genersoft.iot.vmp.internal.push.bean.PushSignReq;
import com.genersoft.iot.vmp.internal.push.bean.PushSignVO;
import com.genersoft.iot.vmp.utils.PushSignUtils;
import com.genersoft.iot.vmp.vmanager.bean.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口 - 开放推流签名
 *
 * @author wuzhanfei
 * @since 2026-12-07
 */
@RestController
@RequestMapping("internal/push")
@Slf4j
public class InternalPushController {

    @Autowired
    private VideoConfig videoConfig;

    @PostMapping("/sign")
    @Operation(summary = "签发开放推流签名")
    public PushSignVO sign(@RequestBody PushSignReq req) {
        if (StringUtils.isAnyBlank(req.getApp(), req.getStream())) {
            throw new ControllerException(ErrorCode.ERROR400.getCode(), "参数缺失");
        }
        if (StringUtils.isBlank(videoConfig.getOpenPushSecret())) {
            throw new ControllerException(ErrorCode.ERROR400.getCode(), "开放推流密钥未配置");
        }
        PushSignVO result = new PushSignVO();
        result.setSign(PushSignUtils.sign(videoConfig.getOpenPushSecret(), req.getApp(), req.getStream(), req.getTime()));
        return result;
    }

}
