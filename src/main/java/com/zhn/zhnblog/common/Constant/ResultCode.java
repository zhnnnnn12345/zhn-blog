package com.zhn.zhnblog.common.Constant;

/**
 * 统一状态码枚举
 * 规范：使用常见的HTTP状态码格式（三位数字）
 */
public enum ResultCode {

    /* 成功状态码 */
    SUCCESS(200, "操作成功"),

    /* 客户端错误 4xx */
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    /* 服务端错误 5xx */
    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    /* 业务自定义错误（映射到标准HTTP状态码） */
    USER_NOT_EXIST(404, "用户不存在"),
    LOGIN_FAILED(401, "用户名或密码错误"),
    DUPLICATE_USERNAME(400, "用户名已存在"),
    TOKEN_EXPIRED(401, "Token已过期"),
    TOKEN_INVALID(401, "Token无效"),
    TOKEN_NOT_FOUND(401, "Token未找到"),
    LOGOUT_FAILED(401, "退出失败");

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