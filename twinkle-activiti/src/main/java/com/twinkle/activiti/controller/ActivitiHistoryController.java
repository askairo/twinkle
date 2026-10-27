package com.twinkle.activiti.controller;


import com.twinkle.activiti.domain.dto.ActivitiHighLineDTO;
import com.twinkle.activiti.service.IActivitiHistoryService;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.utils.SecurityUtils;
import org.activiti.bpmn.model.Process;
import org.activiti.bpmn.model.*;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.history.HistoricActivityInstance;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricTaskInstanceQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@org.springframework.security.access.prepost.PreAuthorize("@ss.hasPermi('activiti:engine:manage')")
@RequestMapping("/activitiHistory")
public class ActivitiHistoryController {

    @Autowired
    private IActivitiHistoryService activitiHistoryService;

    /** @param instanceId 流程实例ID @return 原引擎管理权限下的高亮信息 */
    @GetMapping("/gethighLine")
    public AjaxResultNew<ActivitiHighLineDTO> gethighLine(@RequestParam("instanceId") String instanceId) {

        ActivitiHighLineDTO activitiHighLineDTO = activitiHistoryService.gethighLine(instanceId);
        return AjaxResultNew.success(activitiHighLineDTO);


    }


}

