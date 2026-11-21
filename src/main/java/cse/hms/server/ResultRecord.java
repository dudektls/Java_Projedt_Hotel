/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Record.java to edit this template
 */
package cse.hms.server;

/**
 *
 * @author namgyumo
 */
public record ResultRecord<T>(
        T object,
        ResultCode code
) {
    public ResultRecord(T object, ResultCode code){
        if(code == null){
            throw new IllegalArgumentException("ResultCode cannot be null");
        }
        this.object = object;
        this.code = code;
    }
    public ResultRecord(ResultCode code){
        this(null, code);
    }
    public ResultRecord(T object){
        this(object, ResultCode.SUCCESS);
    }
    public boolean isSuccess() {
        return code == ResultCode.SUCCESS;
    }
}
