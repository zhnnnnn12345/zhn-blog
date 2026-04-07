package com.zhn.zhnblog.common.handler;

import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器，统一返回 Result 格式
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理自定义业务异常 BusinessException
     */
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
        // 获取异常中携带的 ResultCode，如果为 null 则使用默认的 INTERNAL_ERROR
        ResultCode resultCode = e.getResultCode() != null ? e.getResultCode() : ResultCode.INTERNAL_ERROR;
        log.warn("业务异常：{} - {}", resultCode.getCode(), e.getMessage());
        // 使用 Result.error(ResultCode, Object) 方法，第二个参数可以传 null 或附加数据
        return Result.error(resultCode, e.getMessage());
    }

    /**
     * 处理其他未捕获的异常（兜底）
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统异常", e); // 打印完整堆栈
        return Result.error(ResultCode.INTERNAL_ERROR);
    }
}