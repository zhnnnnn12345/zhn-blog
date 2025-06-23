package com.zhn.zhnblog.common.Constant;

/**
 * 统一状态码枚举
 * 规范：code为6位数字，前3位代表模块，后3位代表具体状态
 */
public enum ResultCode {

    /* 成功状态码 */
    SUCCESS(200_000, "操作成功"),

    /* 客户端错误 4xx */
    BAD_REQUEST(400_000, "请求参数错误"),
    UNAUTHORIZED(401_000, "未授权"),
    FORBIDDEN(403_000, "禁止访问"),
    NOT_FOUND(404_000, "资源不存在"),
    METHOD_NOT_ALLOWED(405_000, "请求方法不支持"),

    /* 服务端错误 5xx */
    INTERNAL_ERROR(500_000, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503_000, "服务暂不可用"),

    /* 业务自定义错误（示例） */
    USER_NOT_EXIST(404_001, "用户不存在"),
    LOGIN_FAILED(401_001, "用户名或密码错误"),
    DUPLICATE_USERNAME(400_001, "用户名已存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
    // ---------- 公共方法 ----------
    public static Integer getCode(String name) {
        for (ResultCode resultCode : ResultCode.values()) {
            if (resultCode.name().equals(name)) {
                return resultCode.code;
            }
        }
        return null;
    }

    public static String getMessage(String name) {
        for (ResultCode resultCode : ResultCode.values()) {
            if (resultCode.name().equals(name)) {
                return resultCode.message;
            }
        }
        return name;
    }


    @Override
    public String toString() {
        return this.name();
    }
}
