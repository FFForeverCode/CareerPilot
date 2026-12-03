package com.careerpilot.common;

/** 业务失败默认 HTTP 200 + success=false；401 / 403 保留对应状态码。 */
public class ApiException extends RuntimeException {

    private final int httpStatus;

    public ApiException(String message) {
        this(200, message);
    }

    public ApiException(int httpStatus, String message) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public static ApiException unauthorized(String message) {
        return new ApiException(401, message);
    }

    public static ApiException forbidden(String message) {
        return new ApiException(403, message);
    }

    public int httpStatus() {
        return httpStatus;
    }
}
