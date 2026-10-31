package com.twinkle.bizexample;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.bizexample.domain.*;
import com.twinkle.common.exception.ServiceException;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 不启动Spring、不连接DB的供应商业务契约。 */
class BizExampleRulesTest {
  /**
   * @return 最少名称资料
   */
  private BizExample supplier() {
    BizExample s = new BizExample();
    s.setBizExampleName("Synthetic supplier");
    return s;
  }

  /**
   * @return 一位有效联系人
   */
  private BizExampleContact contact() {
    BizExampleContact c = new BizExampleContact();
    c.setName("Fixture contact");
    c.setEmail("contact@example.invalid");
    return c;
  }

  /** 草稿允许没有联系人，提交不允许。 */
  @Test
  void draftAndSubmitHaveDifferentCompleteness() {
    assertDoesNotThrow(() -> BizExampleRules.validate(supplier(), List.of(), false));
    assertThrows(
        ServiceException.class, () -> BizExampleRules.validate(supplier(), List.of(), true));
    assertDoesNotThrow(() -> BizExampleRules.validate(supplier(), List.of(contact()), true));
  }

  /** 草稿也必须名称。 */
  @Test
  void nameRequiredForDraft() {
    BizExample row = supplier();
    row.setBizExampleName(" ");
    assertThrows(ServiceException.class, () -> BizExampleRules.validate(row, List.of(), false));
  }

  /** 代码可空，有值必须规范格式；不是完整法定校验码认证。 */
  @Test
  void optionalCreditHasExplicitFormat() {
    BizExample row = supplier();
    assertDoesNotThrow(() -> BizExampleRules.validate(row, List.of(), false));
    row.setCreditCode("invalid");
    assertThrows(ServiceException.class, () -> BizExampleRules.validate(row, List.of(), false));
    row.setCreditCode("12345678901234567X");
    assertDoesNotThrow(() -> BizExampleRules.validate(row, List.of(), false));
  }

  /** 提交时空白姓名或联系方式被拒绝。 */
  @Test
  void everySubmittedContactMustBeComplete() {
    BizExampleContact row = contact();
    row.setName(null);
    assertThrows(
        ServiceException.class, () -> BizExampleRules.validate(supplier(), List.of(row), true));
    row.setName("Fixture");
    row.setEmail(null);
    assertThrows(
        ServiceException.class, () -> BizExampleRules.validate(supplier(), List.of(row), true));
    row.setPhone("+1 555 0100");
    assertDoesNotThrow(() -> BizExampleRules.validate(supplier(), List.of(row), true));
  }

  /** 主联系人最多一位。 */
  @Test
  void primaryContactCannotBeAmbiguous() {
    BizExampleContact a = contact(), b = contact();
    a.setPrimaryContact(true);
    b.setPrimaryContact(true);
    assertThrows(
        ServiceException.class, () -> BizExampleRules.validate(supplier(), List.of(a, b), false));
  }

  /** 既有ID重复或越权不能用于更新别的供应商。 */
  @Test
  void duplicateAndForeignIdsRejected() {
    BizExampleContact a = contact(), b = contact();
    a.setId(10L);
    b.setId(10L);
    assertThrows(
        ServiceException.class, () -> BizExampleRules.validate(supplier(), List.of(a, b), false));
    assertThrows(
        ServiceException.class,
        () -> BizExampleRules.requireContactOwnership(List.of(), List.of(a)));
    assertDoesNotThrow(() -> BizExampleRules.requireContactOwnership(List.of(a), List.of(b)));
  }
}
