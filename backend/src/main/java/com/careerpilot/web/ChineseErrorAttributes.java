package com.careerpilot.web;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

import java.util.LinkedHashMap;
import java.util.Map;

/** 未进入业务接口时也返回统一中文结构，不带堆栈。 */
@Component
public class ChineseErrorAttributes extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest webRequest, ErrorAttributeOptions options) {
        Map<String, Object> defaults = super.getErrorAttributes(webRequest, ErrorAttributeOptions.defaults());
        int status = defaults.get("status") instanceof Integer value ? value : 500;
        String message = switch (status) {
            case 401 -> "登录已失效，请重新登录。";
            case 403 -> "没有权限执行此操作。";
            case 404 -> "接口不存在。";
            default -> "系统繁忙，请稍后再试。";
        };
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("message", message);
        body.put("data", null);
        return body;
    }
}
