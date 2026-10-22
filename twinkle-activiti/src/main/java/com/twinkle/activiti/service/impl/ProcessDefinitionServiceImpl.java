package com.twinkle.activiti.service.impl;

import com.twinkle.activiti.domain.dto.DefinitionIdDTO;
import com.twinkle.activiti.domain.dto.QueryProcessDefinitionDTO;
import com.twinkle.activiti.domain.vo.ProcessDefinitionVO;
import com.twinkle.activiti.mapper.ActReDeploymentMapper;
import com.twinkle.activiti.service.IProcessDefinitionService;
import com.twinkle.common.config.TwinkleConfig;
import com.twinkle.common.utils.file.FileUploadUtils;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * 流程定义服务：定义流程，部署流程，删除流程
 */
@Slf4j
@Service
public class ProcessDefinitionServiceImpl implements IProcessDefinitionService {
    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private ActReDeploymentMapper actReDeploymentMapper;
    @Autowired
    private HistoryService historyService;
    @Autowired
    private RuntimeService runtimeService;

    @Override
    public List<ProcessDefinitionVO> selectProcessDefinitionList(QueryProcessDefinitionDTO processDefinition) {
        return actReDeploymentMapper.selectProcessDefinitionList(processDefinition);
    }

    @Override
    public DefinitionIdDTO getDefinitionsByInstanceId(String instanceId) {
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(instanceId).singleResult();
        String deploymentId = processInstance.getDeploymentId();
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().deploymentId(deploymentId).singleResult();
        return new DefinitionIdDTO(processDefinition);
    }

    @Override
    public int deleteProcessDefinitionById(String id) {
        // 输入参数校验
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("definitionId必填");
        }

        try {
            repositoryService.deleteDeployment(id, false);
            return 1;
        } catch (Exception e) {
            log.error("Failed to delete deployment with ID: {}", id, e);
            throw new RuntimeException("删除失败：存在代办未处理");
        }
    }


    /**
     * 部署有界、可信的 BPMN XML，并验证确实生成含 DI 的流程定义。
     * @param file BPMN 文件，不接受 ZIP
     * @throws IOException 文件读取失败
     */
    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void uploadStreamAndDeployment(MultipartFile file) throws IOException {
        if (file.isEmpty() || file.getSize() > 2 * 1024 * 1024) {
            throw new com.twinkle.common.exception.ServiceException("请选择非空且不超过 2MB 的 BPMN XML 文件。");
        }
        String fileName = FilenameUtils.getName(file.getOriginalFilename());
        if (fileName == null || !(fileName.endsWith(".bpmn") || fileName.endsWith(".xml"))) {
            throw new com.twinkle.common.exception.ServiceException("请选择 BPMN 或 XML 流程文件，不支持 ZIP 导入。");
        }
        if (!fileName.endsWith(".bpmn") && !fileName.endsWith(".bpmn20.xml")) fileName += ".bpmn20.xml";
        try (InputStream input = file.getInputStream()) {
            var deployment = repositoryService.createDeployment().addInputStream(fileName, input).deploy();
            var definitions = repositoryService.createProcessDefinitionQuery().deploymentId(deployment.getId()).list();
            if (definitions.isEmpty()) throw new com.twinkle.common.exception.ServiceException("文件没有可执行的流程定义，请检查 process id 和 isExecutable。");
            for (var definition : definitions) {
                if (repositoryService.getBpmnModel(definition.getId()).getLocationMap().isEmpty()) {
                    throw new com.twinkle.common.exception.ServiceException("流程缺少 BPMN DI 布局，请从设计器导出完整流程图。");
                }
            }
        }
    }

    @Override
    public void suspendOrActiveApply(String id, Integer suspendState) {
        if (1==suspendState) {
            // 当流程定义被挂起时，已经发起的该流程定义的流程实例不受影响（如果选择级联挂起则流程实例也会被挂起）。
            // 当流程定义被挂起时，无法发起新的该流程定义的流程实例。
            // 直观变化：act_re_procdef 的 SUSPENSION_STATE_ 为 2
            repositoryService.suspendProcessDefinitionById(id);
        } else if (2==suspendState) {
            repositoryService.activateProcessDefinitionById(id);
        }
    }

    @Override
    public String upload(MultipartFile multipartFile) throws IOException {
       return FileUploadUtils.upload(TwinkleConfig.getUploadPath()+"/processDefinition" , multipartFile);
    }

    @Override
    public void addDeploymentByString(String stringBPMN) {
        repositoryService.createDeployment()
                .addString("CreateWithBPMNJS.bpmn", stringBPMN)
                .deploy();
    }

    /**
     * 导出完整流程 XML，不以 available() 推断流长度。
     * @param response HTTP 响应
     * @param deploymentId 部署标识
     * @param resourceName 资源名称
     * @throws IOException 读取或写入失败
     */
    @Override
    public void getProcessDefineXML(HttpServletResponse response, String deploymentId, String resourceName) throws IOException {
        response.setContentType("application/xml;charset=UTF-8");
        try (InputStream input = repositoryService.getResourceAsStream(deploymentId, resourceName)) {
            if (input == null) throw new com.twinkle.common.exception.ServiceException("流程资源不存在，请刷新定义列表。");
            input.transferTo(response.getOutputStream());
        }
    }
}

