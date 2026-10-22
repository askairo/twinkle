package com.twinkle.activiti.controller;


import com.github.pagehelper.Page;
import com.twinkle.activiti.domain.dto.ActTaskDTO;
import com.twinkle.activiti.domain.dto.ActWorkflowFormDataDTO;
import com.twinkle.activiti.service.IActTaskService;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResult;
import com.twinkle.common.core.page.PageDomain;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.core.page.TableSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.activiti.api.task.runtime.TaskRuntime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;

@Tag(name ="测试流程")
@RestController
@org.springframework.security.access.prepost.PreAuthorize("@ss.hasPermi('activiti:engine:manage')")
@RequestMapping("/task")
public class TaskController extends BaseController {
    @Autowired
    private TaskRuntime taskRuntime;

    @Autowired
    private IActTaskService actTaskService;



    //获取我的代办任务
  @Operation(summary = "获取我的代办任务")
    @GetMapping(value = "/list")
    public TableDataInfo getTasks() {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Page<ActTaskDTO> hashMaps = actTaskService.selectProcessDefinitionList(pageDomain);
         return getDataTable(hashMaps);


    }


    //渲染表单
    @GetMapping(value = "/formDataShow/{taskID}")
    public AjaxResult formDataShow(@PathVariable("taskID") String taskID) {

        return AjaxResult.success(actTaskService.formDataShow(taskID));
    }

    //保存表单
    @PostMapping(value = "/formDataSave/{taskID}")
    public AjaxResult formDataSave(@PathVariable("taskID") String taskID,
                                   @RequestBody   List<ActWorkflowFormDataDTO> formData ) throws ParseException {
        return toAjax(actTaskService.formDataSave(taskID, formData));

    }

}

