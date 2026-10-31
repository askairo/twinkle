package com.twinkle.common.core.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.twinkle.common.constant.HttpStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/** 固定字段的API响应；特殊端点通过具名子类显式声明附加字段。 */
@Schema(title = "API响应")
@Data
public class ApiResult<T> implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 状态码。 */
  @Schema(description = "状态码")
  private int code;

  /** 返回消息。 */
  @Schema(description = "返回消息")
  private String msg;

  /** 业务数据；无数据时省略，保持旧空响应JSON形状。 */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  @Schema(description = "业务数据", nullable = true)
  private T data;

  /** 创建空响应。 */
  public ApiResult() {}

  /**
   * 创建不带业务数据的响应。
   *
   * @param code 状态码 @param msg 返回消息
   */
  public ApiResult(int code, String msg) {
    this.code = code;
    this.msg = msg;
  }

  /**
   * 创建带业务数据的响应。
   *
   * @param code 状态码 @param msg 返回消息 @param data 业务数据
   */
  public ApiResult(int code, String msg, T data) {
    this.code = code;
    this.msg = msg;
    this.data = data;
  }

  /**
   * 返回默认成功消息。
   *
   * @param <T> 数据类型 @return 成功响应
   */
  public static <T> ApiResult<T> success() {
    return success("操作成功", null);
  }

  /**
   * 返回带业务数据的成功响应；String同样视为数据，消息使用双参工厂。
   *
   * @param data 业务数据 @param <T> 数据类型 @return 成功响应
   */
  public static <T> ApiResult<T> success(T data) {
    return success("操作成功", data);
  }

  /**
   * 返回成功响应。
   *
   * @param msg 返回消息 @param data 业务数据 @param <T> 数据类型 @return 成功响应
   */
  public static <T> ApiResult<T> success(String msg, T data) {
    return new ApiResult<>(HttpStatus.SUCCESS, msg, data);
  }

  /**
   * 将受影响行数映射为无载荷操作结果，保持原toAjax的正数成功语义。
   *
   * @param rows 受影响行数 @return 正数成功，零或负数失败；不把行数虚标为data
   */
  public static ApiResult<Void> fromRows(int rows) {
    return rows > 0 ? success() : error();
  }

  /**
   * 返回默认错误响应。
   *
   * @param <T> 数据类型 @return 错误响应
   */
  public static <T> ApiResult<T> error() {
    return error("操作失败");
  }

  /**
   * 返回错误响应。
   *
   * @param msg 返回消息 @param <T> 数据类型 @return 错误响应
   */
  public static <T> ApiResult<T> error(String msg) {
    return error(msg, null);
  }

  /**
   * 返回带数据的错误响应。
   *
   * @param msg 返回消息 @param data 业务数据 @param <T> 数据类型 @return 错误响应
   */
  public static <T> ApiResult<T> error(String msg, T data) {
    return new ApiResult<>(HttpStatus.ERROR, msg, data);
  }

  /**
   * 返回指定状态码的错误响应。
   *
   * @param code 状态码 @param msg 返回消息 @param <T> 数据类型 @return 错误响应
   */
  public static <T> ApiResult<T> error(int code, String msg) {
    return new ApiResult<>(code, msg);
  }

  /**
   * 返回警告响应。
   *
   * @param msg 返回消息 @param <T> 数据类型 @return 警告响应
   */
  public static <T> ApiResult<T> warn(String msg) {
    return new ApiResult<>(HttpStatus.WARN, msg);
  }

  /**
   * 返回带数据的警告响应。
   *
   * @param msg 返回消息 @param data 业务数据 @param <T> 数据类型 @return 警告响应
   */
  public static <T> ApiResult<T> warn(String msg, T data) {
    return new ApiResult<>(HttpStatus.WARN, msg, data);
  }
}
