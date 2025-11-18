package com.saas.enums;

public enum ResultCodeEnum {

    // 成功
    SUCCESS(200, "Success"),
    // 失败
    FAILED(300, "Failed"),
    // 参数校验错误
    PARAMS_VALID_ERROR(310, "Parameters validation error"),
    // 参数类型错误
    PARAMS_TYPE_ERROR(311, "Parameters type error"),
    // 请求方法错误
    REQUEST_METHOD_ERROR(312, "Request method error"),
    // 断言参数错误
    ASSERT_ARGUMENT_ERROR(313, "Assertion argument error"),
    // 断言Mybatis错误
    ASSERT_MYBATIS_ERROR(314, "Assertion MyBatis error"),
    // 登录账号或密码错误
    LOGIN_ACCOUNT_ERROR(330, "Login account or password error"),
    // 登录账号已被禁用了
    LOGIN_DISABLE_ERROR(331, "Login account is disabled"),
    // token参数为空
    TOKEN_EMPTY(332, "Token parameter is empty"),
    // token参数无效
    TOKEN_INVALID(333, "Token parameter is invalid"),
    // 无相关权限
    NO_PERMISSION(403, "No permission"),
    // 请求接口不存在
    REQUEST_404_ERROR(404, "Request interface not found"),
    // 系统错误
    SYSTEM_ERROR(500, "System error");

    /**
     * 构造方法
     */
    private final int code;
    private final String msg;
    ResultCodeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 获取状态码
     *
     * @author fzr
     * @return Long
     */
    public int getCode() {
        return this.code;
    }

    /**
     * 获取提示
     *
     * @author fzr
     * @return String
     */
    public String getMsg() {
        return this.msg;
    }

}
