package com.twinkle.bizexample.domain;

import com.twinkle.common.exception.ServiceException;
import java.util.*;
import java.util.regex.Pattern;

/** 与HTTP/持久化无关的供应商业务校验。 */
public final class BizExampleRules {
  public static final Set<String> STATUSES = Set.of("draft", "in_review", "returned", "approved");
  private static final Pattern CREDIT = Pattern.compile("[0-9A-Z]{18}");

  /** 禁止实例化。 */
  private BizExampleRules() {}

  /**
   * @param supplier 规范化资料 @param contacts 完整联系人 @param submitting 是否执行提交所需完整性校验
   */
  public static void validate(
      BizExample supplier, List<BizExampleContact> contacts, boolean submitting) {
    if (supplier.getBizExampleName() == null || supplier.getBizExampleName().isBlank())
      throw new ServiceException("请填写供应商名称后保存。");
    if (supplier.getCreditCode() != null && !CREDIT.matcher(supplier.getCreditCode()).matches())
      throw new ServiceException("统一社会信用代码须为18位大写字母或数字；没有此代码可留空。");
    if (contacts == null || contacts.size() > 30) throw new ServiceException("供应商联系人最多30位，请检查明细。");
    if (contacts.stream().filter(c -> Boolean.TRUE.equals(c.getPrimaryContact())).count() > 1)
      throw new ServiceException("只能设置一位主联系人，请调整后保存。");
    Set<Long> ids = new HashSet<>();
    for (BizExampleContact contact : contacts) {
      if (contact.getId() != null && !ids.add(contact.getId()))
        throw new ServiceException("联系人重复，请刷新明细后重试。");
      if (submitting
          && (blank(contact.getName()) || (blank(contact.getPhone()) && blank(contact.getEmail()))))
        throw new ServiceException("提交前请为每位联系人填写姓名及电话或邮箱，或移除空白明细。");
    }
    if (submitting && contacts.isEmpty()) throw new ServiceException("提交前请至少填写一位有效联系人。");
  }

  /**
   * @param existing 当前供应商的未删除联系人 @param inputs 请求明细 @return 无返回；跨供应商/已删ID拒绝
   */
  public static void requireContactOwnership(
      List<BizExampleContact> existing, List<BizExampleContact> inputs) {
    Set<Long> allowed = new HashSet<>();
    for (BizExampleContact row : existing) allowed.add(row.getId());
    for (BizExampleContact row : inputs)
      if (row.getId() != null && !allowed.contains(row.getId()))
        throw new ServiceException("联系人不属于当前供应商或已删除，请刷新后重试。", 403);
  }

  /**
   * @param value 可空字段 @return 是否为空
   */
  private static boolean blank(String value) {
    return value == null || value.isBlank();
  }
}
