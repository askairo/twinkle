package com.twinkle.activiti.appservice;

import com.twinkle.activiti.constants.ProcessConstants;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.system.appservice.DictionaryReferenceAppService;
import com.twinkle.system.appservice.UserReferenceAppService;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 业务启动或推进前验证抽象角色；不允许客户端或默认申请人替代缺失配置。 */
@Service
@RequiredArgsConstructor
public class WorkflowRoleAppService {
  private final DictionaryReferenceAppService dictionaries;
  private final UserReferenceAppService users;

  /**
   * @param roleKeys 服务端业务角色变量 @return 已校验有效账号的可信变量
   */
  public Map<String, Object> requireRoles(String... roleKeys) {
    var entries = dictionaries.entries(ProcessConstants.DICT_TYPE_WORKFLOW_ROLE);
    Map<String, Object> result = new HashMap<>();
    for (String key : roleKeys) {
      var matches = entries.stream().filter(row -> key.equals(row.getDictLabel())).toList();
      if (matches.size() != 1
          || matches.getFirst().getDictValue() == null
          || matches.getFirst().getDictValue().isBlank())
        throw new ServiceException("审批角色“" + key + "”未唯一配置，请在工作流角色字典配置有效账号后重试。");
      result.put(key, users.requireActive(matches.getFirst().getDictValue().trim()).getUserName());
    }
    return result;
  }
}
