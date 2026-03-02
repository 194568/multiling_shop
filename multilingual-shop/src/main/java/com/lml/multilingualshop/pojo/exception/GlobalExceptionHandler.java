package com.lml.multilingualshop.pojo.exception;

import com.lml.multilingualshop.pojo.res.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusException.class)
    public Result handleBusException(BusException e) {
        return Result.error(e.getCode(), e.getMsg());
    }

}
