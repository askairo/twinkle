package com.twinkle.workbench.appservice;

import com.github.pagehelper.PageHelper;
import com.twinkle.activiti.appservice.WorkItemFactAppService;
import com.twinkle.common.core.domain.model.WorkbenchBusinessSummary;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.demo.appservice.ApplicationAppService;
import com.twinkle.bizexample.appservice.BizExampleAppService;
import com.twinkle.workbench.domain.assembler.PersonalTodoAssembler;
import com.twinkle.workbench.domain.vo.PersonalTodoGroupVO;
import com.twinkle.workbench.domain.vo.PersonalTodoSummaryVO;
import com.twinkle.workbench.domain.vo.PersonalWorkbenchCapabilitiesVO;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/** Personal positive-action summary; no initiated/handled history scan or parallel list subsystem. */
@Service
public class PersonalWorkbenchAppService {
  private final WorkItemFactAppService facts;
  private final BizExampleAppService bizExamples;
  private final ApplicationAppService applications;
  private final int batch;
  /** @param facts public active facts @param suppliers public business visibility @param applications public business visibility
   * @param batch bounded active-source window */
  public PersonalWorkbenchAppService(WorkItemFactAppService facts,BizExampleAppService bizExamples,ApplicationAppService applications,
      @Value("${twinkle.workbench.batch-size:200}") int batch) {
    if(batch<1||batch>500)throw new IllegalArgumentException("Invalid todo batch size");
    this.facts=facts;this.bizExamples=bizExamples;this.applications=applications;this.batch=batch;
  }
  /** @return authenticated contract declaration, not an authorization grant */
  public PersonalWorkbenchCapabilitiesVO capabilities(){SecurityUtils.requireLoginUser();return PersonalTodoAssembler.capabilities();}
  /** @param parameters no external subject/filter is supported @return same-snapshot positive groups and distinct authorized document total for both UI surfaces */
  @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
  public PersonalTodoSummaryVO summary(Map<String,String> parameters) {
    PageHelper.clearPage();
    try {
      SecurityUtils.requireLoginUser();
      if(parameters==null||!parameters.isEmpty())throw new ServiceException("待办提醒仅查询当前本人，不接受外部人员或查询参数。",400);
      List<PersonalTodoGroupVO> groups=new ArrayList<>();long total=0;long deadline=System.nanoTime()+15_000_000_000L;
      for(String type:List.of("bizExample","application")) {
        if("bizExample".equals(type)&&(!SecurityUtils.hasPermi("bizExample:list")||!SecurityUtils.hasPermi("bizExample:query")))continue;
        String model="bizExample".equals(type)?"biz_example":"biz_application";Map<String,Long> counts=new HashMap<>();long offset=0;Long lastDocumentId=null;
        for(;;) {
          if(System.nanoTime()>deadline||Thread.currentThread().isInterrupted())throw new ServiceException("待办读取超时，请稍后重试。",503);
          var window=facts.window(model,offset,batch);offset+=window.size();
          if(!window.isEmpty()) {
            var ids=window.stream().map(row->row.bizId()).toList();
            List<WorkbenchBusinessSummary> rows="bizExample".equals(type)?bizExamples.workbenchRows(ids,null):applications.workbenchRows(ids,null);
            Set<Long> visible=new HashSet<>();for(var row:rows)visible.add(row.id());
            for(var fact:window)if(visible.contains(fact.bizId())) {
              counts.merge(fact.taskKind(),1L,Long::sum);
              if(lastDocumentId!=null&&fact.bizId()<lastDocumentId)throw new IllegalStateException("Active facts must stay ordered by document ID");
              if(!fact.bizId().equals(lastDocumentId)){total=Math.incrementExact(total);lastDocumentId=fact.bizId();}
            }
          }
          if(window.size()<batch)break;
        }
        var group=PersonalTodoAssembler.group(type,counts);if(group!=null)groups.add(group);
      }
      return PersonalTodoAssembler.summary(groups,total);
    } finally { PageHelper.clearPage(); }
  }
}
