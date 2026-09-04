package com.rental.common.api;

public enum ResultCode {

    SUCCESS(200, "操作成功"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    PARAM_ERROR(400, "参数校验失败"),
    LOGIN_FAILED(1001, "用户名或密码错误"),
    ACCOUNT_DISABLED(1002, "账号已被禁用"),
    TOKEN_INVALID(1003, "Token无效或已过期"),
    DATA_EXISTS(1004, "数据已存在"),
    DATA_NOT_EXISTS(1005, "数据不存在"),
    BUSINESS_ERROR(500, "业务处理失败"),
    SYSTEM_ERROR(5000, "系统异常，请联系管理员");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
}