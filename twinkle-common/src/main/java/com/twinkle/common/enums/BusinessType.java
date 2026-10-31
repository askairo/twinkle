package com.twinkle.common.enums;

/**
 * 业务操作类型
 *
 * @author twinkle
 */
public enum BusinessType {
  /** 其它 */
  OTHER("其它"),

  /** 新增 */
  INSERT("新增"),

  /** 修改 */
  UPDATE("修改"),

  /** 删除 */
  DELETE("删除"),

  /** 授权 */
  GRANT("授权"),

  /** 导出 */
  EXPORT("导出"),

  /** 导入 */
  IMPORT("导入"),

  /** 强退 */
  FORCE("强退"),

  /** 历史操作槽位8；禁止用于新日志，保留其位置以免后续操作类型错位。 */
  RESERVED_8("历史操作"),

  /** 清空数据 */
  CLEAN("清空数据"),

  /** 申请 */
  APPLY("申请"),

  /** 审批 */
  APPROVE("审批"),

  /** 签约 */
  SIGN("签约"),

  /** 履约 */
  FULFILL("履约"),

  /** 发送钉钉消息 */
  DINGTALK("发送钉钉消息"),

  /** 接口 */
  INTERFACE("接口"),

  /** 查询 */
  QUERY("查询"),

  /** 作废 */
  INVALIDATE("作废"),

  /** 下单 */
  ORDER("下单"),

  /** 分配 */
  ASSIGN("分配"),

  /** 重分 */
  REASSIGN("重分");

  private final String info;

  BusinessType(String info) {
    this.info = info;
  }

  public String getInfo() {
    return info;
  }

  public static String getInfoByOrdinal(Integer ordinal) {
    if (ordinal == null || ordinal < 0 || ordinal >= values().length) {
      return null;
    }
    return values()[ordinal].getInfo();
  }
}
