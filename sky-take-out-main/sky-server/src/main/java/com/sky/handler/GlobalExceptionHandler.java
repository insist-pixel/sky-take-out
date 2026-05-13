package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }
    /**
     * 处理SQ异常
     * @param ex
     * @return
     */
    @ExceptionHandler// 方法上一定有@ExceptionHandler注解，指定捕获SQLIntegrityConstraintViolationException异常
    public Result exceptionHandler(SQLIntegrityConstraintViolationException ex){
        // 注释是异常的原生格式示例：Duplicate entry 'zhangsan' for key 'employee.idx_username'
        // 含义：employee表的username唯一索引，插入了重复的'zhangsan'值
        String message = ex.getMessage(); // 获取数据库抛出的异常完整信息

        // 判断是否是「唯一索引重复」的异常（用户名重复）
        if(message.contains("Duplicate entry")){
            String[] split = message.split(" "); // 用空格拆分异常字符串，拆分后数组索引2就是重复的用户名
            String username = split[2]; // 取出重复的用户名（示例中是'zhangsan'）
            String msg = username + MessageConstant.ALREADY_EXISTS; // 拼接友好提示：'zhangsan已存在'
            return Result.error(msg); // 给前端返回带明确提示的错误响应
        }else{
            // 非用户名重复的其他数据库约束异常，返回通用未知错误
            return Result.error(MessageConstant.UNKNOWN_ERROR);
        }
    }
}
