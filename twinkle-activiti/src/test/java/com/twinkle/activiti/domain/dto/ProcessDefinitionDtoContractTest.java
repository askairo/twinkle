package com.twinkle.activiti.domain.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/** Contracts for suspend/activate request body and list suspendState filter semantics. */
class ProcessDefinitionDtoContractTest {

  /** POST /suspendOrActiveApply body {id,suspendState} must deserialize without NPE. */
  @Test
  void suspendRequestBodyDeserializes() throws Exception {
    var mapper =
        JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
    var dto = mapper.readValue("{\"id\":\"def-1\",\"suspendState\":1}", ProcessDefinitionDTO.class);
    assertEquals("def-1", dto.getId());
    assertEquals(1, dto.getSuspendState());
    var activate =
        mapper.readValue("{\"id\":\"def-2\",\"suspendState\":2}", ProcessDefinitionDTO.class);
    assertEquals(2, activate.getSuspendState());
  }

  /** List filter must compare SUSPENSION_STATE_ to the same 1/2 values exposed on each row. */
  @Test
  void listSuspendStateFilterMatchesRowSemantics() throws Exception {
    try (var stream =
        getClass().getResourceAsStream("/mapper/activiti/ActReDeploymentMapper.xml")) {
      assertNotNull(stream);
      var sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
      assertTrue(sql.contains("AND a.SUSPENSION_STATE_ = #{suspendState}"));
      assertFalse(sql.contains("suspendState == 0"));
      assertFalse(sql.contains("suspendState == 1"));
    }
  }
}
