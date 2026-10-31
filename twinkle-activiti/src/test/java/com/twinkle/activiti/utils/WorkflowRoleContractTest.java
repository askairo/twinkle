package com.twinkle.activiti.utils;

import static org.junit.jupiter.api.Assertions.*;

import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.activiti.domain.assembler.WorkflowVariableAssembler;
import com.twinkle.common.core.domain.entity.SysDictData;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Role-variable and applicant-key compatibility contracts inherited from the reference design. */
class WorkflowRoleContractTest {
  /**
   * Dictionary role keys remain variables; concrete accounts are not baked into the workflow class.
   */
  @Test
  void preservesRoleVariablesAndExplicitBusinessPrecedence() {
    SysDictData row = new SysDictData();
    row.setDictLabel("financeRole");
    row.setDictValue("configured-reviewer");
    assertEquals(
        "configured-reviewer",
        WorkflowVariableAssembler.merge(List.of(row), Map.of()).get("financeRole"));
    assertEquals(
        "business-reviewer",
        WorkflowVariableAssembler.merge(List.of(row), Map.of("financeRole", "business-reviewer"))
            .get("financeRole"));
    assertEquals("configured-reviewer", row.getDictValue());
  }

  /**
   * All bundled templates keep the unified applicant-node key rather than relying on translated
   * display names.
   */
  @Test
  void applicantNodeConstantMatchesEveryTemplate() throws Exception {
    for (String resource :
        List.of(
            "processes/twinkle-application.bpmn20.xml",
            "processes/twinkle-application-multi.bpmn20.xml")) {
      try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
        String xml = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(xml.contains("id=\"" + ProcessConstants.TASK_APPLY_NODE + "\""));
        assertTrue(xml.contains("${" + ProcessConstants.APPLICANT_ASSIGNEE_VARIABLE + "}"));
      }
    }
  }
}
