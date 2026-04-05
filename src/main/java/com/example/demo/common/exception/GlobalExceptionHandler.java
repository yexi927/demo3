package com.example.demo.common.exception;

import com.example.demo.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常：", e); // 打印完整异常栈，重启后在控制台看真实报错
        return Result.error("系统繁忙，请稍后重试");
    }
}