package com.carsales.vo;

import lombok.Data;

/**
 * 统一接口返回格式
 *
 * 所有接口都用这个格式返回，前端好处理：
 * {
 *   "code": 200,
 *   "message": "success",
 *   "data": { ... }
 * }
 *
 * 用法：
 *   return Result.success(vehicleList);   // 成功
 *   return Result.error("车型不存在");    // 失败
 */
@Data
public class Result<T> {

    /** 状态码：200成功，其他失败 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 返回的数据，泛型可以是任意类型 */
    private T data;

    // ---- 私有构造，只能通过下面的静态方法创建 ----
    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功，带数据 */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /** 成功，不带数据（如删除操作） */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /** 失败，自定义错误信息 */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /** 失败，自定义状态码和错误信息 */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
