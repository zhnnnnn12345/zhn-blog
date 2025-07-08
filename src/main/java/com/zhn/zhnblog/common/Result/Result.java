package com.zhn.zhnblog.common.Result;

import com.zhn.zhnblog.common.Constant.ResultCode;

import java.io.Serializable;


public class Result implements Serializable {
    /**
     * 状态码(业务自定义或使用HTTP状态码)
     */
    private Integer code;
    /**
     * 业务提示信息
     */
    private String msg;
    /**
     * 响应数据
     */
    private Object data;

    public Result() {}

    public Result(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 返回一个成功的响应（无数据）
     * @return
     */
    public static Result success() {
        Result result = new Result();
        result.setResultCode(ResultCode.SUCCESS);
        return result;
    }

    /**
     * 返回一个成功的响应（携带数据）。
     * @param data
     * @return
     */
    public static Result success(Object data) {
        Result result = new Result();
        result.setResultCode(ResultCode.SUCCESS);
        result.setData(data);
        return result;
    }

    /**
     * 返回一个错误的响应（无数据）。
     * @param resultCode
     * @return
     */
    public static Result error(ResultCode resultCode) {
        Result result = new Result();
        result.setResultCode(resultCode);
        return result;
    }

    /**
     * 返回一个错误的响应（携带数据）。
     * @param resultCode
     * @param data
     * @return
     */
    public static Result error(ResultCode resultCode, Object data) {
        Result result = new Result();
        result.setResultCode(resultCode);
        result.setData(data);
        return result;
    }

    public void setResultCode(ResultCode code) {
        this.code = code.getCode();
        this.msg = code.getMessage();
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getMsg() {
        return msg;
    }

    public Integer getCode() {
        return code;
    }

    public Object getData() {
        return data;
    }

}
