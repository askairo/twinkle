package com.twinkle.activiti.controller;

import com.twinkle.activiti.domain.dto.ProcessDefinitionDTO;
import com.twinkle.activiti.domain.dto.QueryProcessDefinitionDTO;
import com.twinkle.activiti.domain.vo.ProcessDefinitionVO;
import com.twinkle.activiti.service.IProcessDefinitionService;
import com.twinkle.activiti.appservice.IProcessAppService;
import com.twinkle.activiti.utils.ProcessHelper;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.activiti.domain.dto.DefinitionIdDTO;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;


@Tag(name ="流程定义管理")
@RestController
@org.springframework.security.access.prepost.PreAuthorize("@ss.hasPermi('activiti:definition:manage')")
@RequestMapping("/processDefinition")
public class ProcessDefinitionController extends BaseController {

    @Autowired
    private IProcessDefinitionService processDefinitionService;

    @Autowired
    private IProcessAppService processService;


    /**
     * 获取流程定义集合
     *
     * @param processDefinition 入参
     * @return 结果
     */
  @Operation(summary = "列表")
    @GetMapping(value = "/list")
    public PageResult<List<ProcessDefinitionVO>> list(QueryProcessDefinitionDTO processDefinition) {
        startPage();
        List<ProcessDefinitionVO> list = processDefinitionService.selectProcessDefinitionList(processDefinition);
        return getDataTable(list);
    }


    /**
     * 获取流程定义详情
     *
     * @param instanceId 入参
     * @return 结果
     */
    @GetMapping(value = "/getDefinitions/{instanceId}")
    public ApiResult<DefinitionIdDTO> getDefinitionsByInstanceId(@PathVariable("instanceId") String instanceId) {
        return ApiResult.success(processDefinitionService.getDefinitionsByInstanceId(instanceId));
    }

    /**
     * 删除流程定义
     *
     * @param deploymentId 部署ID
     * @return 结果
     */
    @Log(title = "流程定义管理", businessType = BusinessType.DELETE)
    @DeleteMapping(value = "/remove/{deploymentId}")
    public ApiResult<Void> delDefinition(@PathVariable("deploymentId") String deploymentId) {
        return ApiResult.fromRows(processDefinitionService.deleteProcessDefinitionById(deploymentId));
    }

    /**
     * 上传并部署流程定义
     *
     * @param file 文件
     * @return 结果
     * @throws IOException
     */
    @Log(title = "流程定义管理", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/uploadStreamAndDeployment")
    public ApiResult<Void> uploadStreamAndDeployment(@RequestParam("file") MultipartFile file) throws IOException {
        processDefinitionService.uploadStreamAndDeployment(file);
        return ApiResult.success();

    }

    /**
     * 启动挂起流程流程定义
     *
     * @param processDefinition 定义ID与挂起状态
     * @return 原操作结果
     */
    @Log(title = "流程定义管理", businessType = BusinessType.UPDATE)
    @PostMapping("/suspendOrActiveApply")
    @ResponseBody
    public ApiResult<Void> suspendOrActiveApply(@RequestBody ProcessDefinitionDTO processDefinition) {
        processDefinitionService.suspendOrActiveApply(processDefinition.getId(), processDefinition.getSuspendState());
        return ApiResult.success();
    }

    /**
     * 上传流程流程定义
     *
     * @param multipartFile 定义文件
     * @return 已上传的文件名称或原失败消息
     * @throws IOException
     */
    @Log(title = "流程定义管理", businessType = BusinessType.IMPORT)
    @PostMapping(value = "/upload")
    public ApiResult<String> upload(@RequestParam("processFile") MultipartFile multipartFile) throws IOException {

        if (!multipartFile.isEmpty()) {
            String fileName = processDefinitionService.upload(multipartFile);
            return ApiResult.success("操作成功", fileName);

        }
        return ApiResult.error("不允许上传空文件！");
    }


    /**
     * 通过stringBPMN添加流程定义
     *
     * @param stringBPMN BPMN正文
     * @return 原部署结果
     */
    @PostMapping(value = "/addDeploymentByString")
    public ApiResult<Void> addDeploymentByString(@RequestParam("stringBPMN") String stringBPMN) {
        processDefinitionService.addDeploymentByString(stringBPMN);
        return ApiResult.success();

    }


    /**
     * 获取流程定义XML
     *
     * @param response
     * @param deploymentId
     * @param resourceName
     */
    @GetMapping(value = "/getDefinitionXML")
    public void getProcessDefineXML(HttpServletResponse response, @RequestParam("deploymentId") String deploymentId, @RequestParam("resourceName") String resourceName) throws IOException {

        processDefinitionService.getProcessDefineXML(response, deploymentId, resourceName);
    }

}

