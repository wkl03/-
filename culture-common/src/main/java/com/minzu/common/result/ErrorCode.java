package com.minzu.common.result;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {
    
    // 成功
    SUCCESS(0, "ok"),
    
    // 认证相关 1001-1999
    UNAUTHORIZED(1001, "未登录，请先登录"),
    FORBIDDEN(1002, "无权限访问"),
    
    // 参数错误 2001-2999
    PARAM_ERROR(2001, "参数错误"),
    PARAM_MISSING(2002, "缺少必要参数"),
    
    // 资源相关 3001-3999
    RESOURCE_NOT_FOUND(3001, "资源不存在"),
    RESOURCE_NOT_APPROVED(4001, "资源未审核"),
    
    // AI服务相关 5001-5999
    AI_SERVICE_UNAVAILABLE(5001, "AI服务暂时不可用，请稍后再试"),
    AI_CONTENT_BLOCKED(5002, "内容触发文化审查，暂不适宜回答"),
    
    // 内部错误 9999
    INTERNAL_ERROR(9999, "服务器内部错误");
    
    private final Integer code;
    private final String message;
    
    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
