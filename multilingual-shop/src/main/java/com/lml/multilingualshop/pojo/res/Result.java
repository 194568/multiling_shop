package com.lml.multilingualshop.pojo.res;

import lombok.Data;

import java.io.Serializable;

@Data
public class Result implements Serializable {
    private int code;
    private String msg;
    private Object data;

    public static Result success(Object data)
    {
        Result result = success();
       result.setData(data);
       return result;
    }

    public static Result success()
    {
        Result result = new Result();
        result.setCode(Code.SUCCESS.code);
        result.setMsg(Code.SUCCESS.msg);
        return result;
    }

    public static Result error(int code,String msg)
    {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
    public static Result error(Code codeEnum) {
        return error(codeEnum.code, codeEnum.msg);
    }
}
