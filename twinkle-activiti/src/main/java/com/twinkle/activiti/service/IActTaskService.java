package com.twinkle.activiti.service;

import com.github.pagehelper.Page;
import com.twinkle.activiti.domain.dto.ActWorkflowFormDataDTO;
import com.twinkle.activiti.domain.dto.ActTaskDTO;
import com.twinkle.common.core.page.PageDomain;

import java.text.ParseException;
import java.util.List;

@Deprecated
public interface IActTaskService {
    public Page<ActTaskDTO> selectProcessDefinitionList(PageDomain pageDomain);
    public List<String>formDataShow(String taskID);
    public int formDataSave(String taskID, List<ActWorkflowFormDataDTO> awfs) throws ParseException;
}

