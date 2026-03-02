package com.lml.multilingualshop.pojo.exception;

import com.lml.multilingualshop.pojo.res.Code;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BusException extends RuntimeException {
    private int code;
    private String msg;

    public BusException(Code code) {
        this.code = code.code;
        this.msg = code.msg;
    }
}
