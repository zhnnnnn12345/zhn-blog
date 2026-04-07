package com.zhn.zhnblog.common.exception;

import com.zhn.zhnblog.common.Constant.ResultCode;

/**
 * 自定义业务异常
 */
public class BusinessException extends RuntimeException {
    private ResultCode resultCode;

    // 仅传入错误消息，默认使用 ResultCode.INTERNAL_ERROR
    public BusinessException(String message) {
        super(message);
        this.resultCode = ResultCode.INTERNAL_ERROR;
    }

    // 传入 ResultCode 枚举（推荐）
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
    }

    // 传入 ResultCode 和自定义消息（覆盖枚举中的消息）
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }

    public ResultCode getResultCode() {
        return resultCode;
    }
}