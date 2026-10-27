package com.twinkle.workbench.domain.assembler;

import com.twinkle.workbench.domain.vo.PersonalTodoGroupVO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Pure personal action presentation mapping, without navigation URLs or auth decisions. */
public final class PersonalTodoAssembler {
  /** No instances. */
  private PersonalTodoAssembler() {}
  /** @return version2 denotes the personal positive-action contract, not the removed three-view list */
  public static Map<String,Object> capabilities(){return Map.of("enabled",true,"version",2,"mode","personal-actions","personalOnly",true);}
  /** @param business registered type @param counts distinct-document action counts @return nonempty group or null */
  public static PersonalTodoGroupVO group(String business,Map<String,Long> counts){
    var actions=new ArrayList<PersonalTodoGroupVO.Action>();
    for(String key:List.of("approve","resubmit")){long count=counts.getOrDefault(key,0L);if(count>0)actions.add(new PersonalTodoGroupVO.Action(key,"approve".equals(key)?"待我审批":"退回待修改",count));}
    return actions.isEmpty()?null:new PersonalTodoGroupVO(business,"supplier".equals(business)?"供应商准入":"通用申请",List.copyOf(actions));
  }
}
