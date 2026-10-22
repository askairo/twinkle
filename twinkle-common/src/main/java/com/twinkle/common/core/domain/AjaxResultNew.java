package com.twinkle.common.core.domain;

import com.twinkle.common.constant.HttpStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;

/**
 * 操作消息提醒
 *
 * @author twinkle
 */
@Schema
@Data
public class AjaxResultNew<T> implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 状态码 */
  @Schema(description = "状态码")
  private int code;

  /** 返回内容 */
  @Schema(description = "返回内容")
  private String msg;

  /** 数据对象 */
  @Schema(description = "数据对象")
  private T data;

  /** 初始化一个新创建的 AjaxResult 对象，使其表示一个空消息。 */
  public AjaxResultNew() {}

  /**
   * 初始化一个新创建的 AjaxResult 对象
   *
   * @param code 状态码
   * @param msg 返回内容
   */
  public AjaxResultNew(int code, String msg) {
    this.code = code;
    this.msg = msg;
  }

  /**
   * 初始化一个新创建的 AjaxResult 对象
   *
   * @param code 状态码
   * @param msg 返回内容
   * @param data 数据对象
   */
  public AjaxResultNew(int code, String msg, T data) {
    this.code = code;
    this.msg = msg;
    this.data = data;
  }

  /**
   * 返回成功消息
   *
   * @return 成功消息
   */
  public static <T> AjaxResultNew<T> success() {
    return success("操作成功");
  }

  /**
   * 返回成功数据
   *
   * @return 成功消息
   */
  public static <T> AjaxResultNew<T> success(T data) {
    return success("操作成功", data);
  }

  /**
   * 返回成功消息
   *
   * @param msg 返回内容
   * @return 成功消息
   */
  public static <T> AjaxResultNew<T> success(String msg) {
    return success(msg, null);
  }

  /**
   * 返回成功消息
   *
   * @param msg 返回内容
   * @param data 数据对象
   * @return 成功消息
   */
  public static <T> AjaxResultNew<T> success(String msg, T data) {
    return new AjaxResultNew<>(HttpStatus.SUCCESS, msg, data);
  }

  /**
   * 返回错误消息
   *
   * @return
   */
  public static <T> AjaxResultNew<T> error() {
    return error("操作失败");
  }

  /**
   * 返回错误消息
   *
   * @param msg 返回内容
   * @return 警告消息
   */
  public static <T> AjaxResultNew<T> error(String msg) {
    return error(msg, null);
  }

  /**
   * 返回错误消息
   *
   * @param msg 返回内容
   * @param data 数据对象
   * @return 警告消息
   */
  public static <T> AjaxResultNew<T> error(String msg, T data) {
    return new AjaxResultNew<>(HttpStatus.ERROR, msg, data);
  }

  /**
   * 返回错误消息
   *
   * @param code 状态码
   * @param msg 返回内容
   * @return 警告消息
   */
  public static <T> AjaxResultNew<T> error(int code, String msg) {
    return new AjaxResultNew<>(code, msg, null);
  }
}

