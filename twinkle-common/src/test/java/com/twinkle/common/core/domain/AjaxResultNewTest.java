package com.twinkle.common.core.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.twinkle.common.constant.HttpStatus;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class AjaxResultNewTest {
  private final JsonMapper mapper = JsonMapper.builder().build();

  @Test
  void keepsEmptyResponseShapeAndSerializesTypedData() throws Exception {
    var empty = AjaxResultNew.<Void>success();
    var emptyJson = mapper.readTree(mapper.writeValueAsString(empty));
    assertEquals(HttpStatus.SUCCESS, emptyJson.get("code").asInt());
    assertEquals("操作成功", emptyJson.get("msg").asString());
    assertFalse(emptyJson.has("data"));

    var data = AjaxResultNew.success("完成", List.of("one", "two"));
    var dataJson = mapper.readTree(mapper.writeValueAsString(data));
    assertEquals("完成", dataJson.get("msg").asString());
    assertEquals(2, dataJson.get("data").size());
  }

  /** String data and custom messages use separate unambiguous arities. */
  @Test
  void stringsAreDataUnlessMessageAndPayloadAreExplicit() {
    assertEquals("fixture-data", AjaxResultNew.success("fixture-data").getData());
    assertEquals("操作成功", AjaxResultNew.success("fixture-data").getMsg());
    assertEquals("fixture-message", AjaxResultNew.success("fixture-message", null).getMsg());
    assertFalse(mapper.valueToTree(AjaxResultNew.success("fixture-message", null)).has("data"));
  }

  /** Zero and negative update results retain failure semantics and never expose fake Integer data. */
  @Test
  void affectedRowsKeepTheLegacySuccessBoundary() {
    for (int rows : new int[] {-1, 0, 1, 3}) {
      var response = AjaxResultNew.fromRows(rows);
      assertEquals(rows > 0 ? HttpStatus.SUCCESS : HttpStatus.ERROR, response.getCode());
      assertFalse(mapper.valueToTree(response).has("data"));
    }
  }

  @Test
  void retainsWarningAndExplicitErrorCodes() {
    assertEquals(HttpStatus.WARN, AjaxResultNew.warn("提示").getCode());
    assertEquals(HttpStatus.FORBIDDEN, AjaxResultNew.error(HttpStatus.FORBIDDEN, "无权访问").getCode());
  }
}
