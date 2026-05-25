package com.wusd.skeleton.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用处理结果对象
 *
 * @author Akira
 * @since 2021/9/15
 */
@Data
public class ActionResult<T> implements Serializable {

    public static final String CODE_SUCCESS = "200";
    public static final String CODE_FAILED = "500";
    public static final String CODE_ILLEGAL_ARGUMENT = "400";
    public static final String CODE_CHECKED_DISPATCH = "666"; // 用于经过校验的、且无需处理的异常
    /**
     * 返回代码
     * 200 成功
     */
    private String code;
    /**
     * 标识位
     * true / false
     */
    private Boolean flag;
    /**
     * 返回信息
     * 建议出错是返回
     */
    private String message;
    /**
     * 返回数据
     */
    private T data;
    /**
     * 填充线程(框架处理)
     */
    private String threadHold;

    public String getThreadHold() {
        return threadHold;
    }

    public void setThreadHold(String threadHold) {
        this.threadHold = threadHold;
    }

    public boolean isSuccess() {
        return flag == true;
    }

    public ActionResult<T> asSuccessResult() {
        this.code = CODE_SUCCESS;
        this.flag = true;
        return this;
    }

    public ActionResult<T> asSuccessResult(T data) {
        this.data = data;
        return this.asSuccessResult();
    }

    public ActionResult<T> asSuccessResult(T data, String message) {
        this.message = message;
        return this.asSuccessResult(data);
    }

    public ActionResult<T> asFailResult() {
        this.code = CODE_FAILED;
        this.flag = false;
        return this;
    }

    public ActionResult<T> asFailResult(String message) {
        this.message = message;
        return this.asFailResult();
    }

    public ActionResult<T> asFailResult(String code, String message) {
        this.code = code;
        return this.asFailResult(message);
    }

    public static <T> ActionResult<T> build(String code, T t, String message) {
        ActionResult<T> result = new ActionResult<>();
        result.setCode(code);
        result.setData(t);
        result.setMessage(message);
        result.setFlag(code.equals(CODE_SUCCESS));
        return result;
    }

    public static <T> ActionResult<T> build(String code, T t, String threadHold, String message) {
        ActionResult<T> result = new ActionResult<>();
        result.setCode(code);
        result.setData(t);
        result.setThreadHold(threadHold);
        result.setMessage(message);
        result.setFlag(code.equals(CODE_SUCCESS));
        return result;
    }
}

