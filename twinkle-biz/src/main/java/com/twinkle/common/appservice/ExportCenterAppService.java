package com.twinkle.common.appservice;

import com.github.pagehelper.PageHelper;
import com.twinkle.common.domain.DTO.ReportTaskQueryDTO;
import com.twinkle.common.domain.ReportTask;
import com.twinkle.common.domain.VO.ReportCapabilitiesVO;
import com.twinkle.common.domain.VO.ReportDownloadVO;
import com.twinkle.common.domain.VO.ReportTaskVO;
import com.twinkle.common.domain.assembler.ReportTaskAssembler;
import com.twinkle.common.exception.ServiceException;
import com.twinkle.common.service.IReportTaskService;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.system.appservice.FileStorageAppService;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 本人导出中心，不以管理员身份豁免任务归属；链接按需签发而不存入任务。 */
@Service
@RequiredArgsConstructor
public class ExportCenterAppService {
  private final IReportTaskService tasks;
  private final FileStorageAppService files;
  private static final Set<String> STATES = Set.of("WAITING", "RUNNING", "SUCCESS", "FAIL");

  /**
   * @return 新后台导出中心能力；旧预览不冒认已接入新接口
   */
  public ReportCapabilitiesVO capabilities() {
    SecurityUtils.requireLoginUser();
    return new ReportCapabilitiesVO(true);
  }

  /**
   * @param query 客户端白名单筛选
   * @return 本人真实分页，不接受客户端归属/排序SQL
   */
  @Transactional(readOnly = true)
  public List<ReportTaskVO> list(ReportTaskQueryDTO query) {
    Long owner = SecurityUtils.requireLoginUser().getUserId();
    if (query.getStatus() != null && !STATES.containsAll(query.getStatus()))
      throw new ServiceException("请选择有效导出状态。", 400);
    if (query.getBeginTime() != null
        && query.getEndTime() != null
        && query.getBeginTime().after(query.getEndTime()))
      throw new ServiceException("开始时间不能晚于结束时间。", 400);
    var page = PageHelper.getLocalPage();
    if (page != null) page.setOrderBy(null);
    return ReportTaskAssembler.views(tasks.owned(ReportTaskAssembler.filter(query, owner)));
  }

  /**
   * @param id 本人任务ID
   * @return 当前真实状态，不含文件标识/签名
   */
  @Transactional(readOnly = true)
  public ReportTaskVO detail(Long id) {
    return ReportTaskAssembler.view(requireOwned(id));
  }

  /**
   * @param id 本人成功任务
   * @return 60秒有效的私有下载链接，持有者在有效期可访问
   */
  @Transactional(readOnly = true)
  public ReportDownloadVO download(Long id) {
    ReportTask task = requireOwned(id);
    requireDownloadable(task);
    return new ReportDownloadVO(files.url(task.getFileId()), task.getFileName(), 60);
  }

  /**
   * @param fileId 任意文件入口的文件标识
   * @return 是否为当前用户有权下载的报表文件；遇到受保护但不可读文件时直接拒绝
   */
  @Transactional(readOnly = true)
  public boolean requireFileAccess(String fileId) {
    SecurityUtils.requireLoginUser();
    var references = tasks.references(fileId);
    for (ReportTask task : references) {
      requireOwner(task);
      requireDownloadable(task);
    }
    return !references.isEmpty();
  }

  /**
   * @param id 客户端任务ID
   * @return 本人的未删除任务
   */
  private ReportTask requireOwned(Long id) {
    SecurityUtils.requireLoginUser();
    var task = id == null ? null : tasks.getById(id);
    if (task == null || !Integer.valueOf(0).equals(task.getIsDel()))
      throw new ServiceException("导出任务不存在或不在您的范围。", 403);
    requireOwner(task);
    return task;
  }

  /**
   * @param task 待校验实体，不因管理员而绕过归属
   */
  private void requireOwner(ReportTask task) {
    if (!Objects.equals(SecurityUtils.requireLoginUser().getUserId(), task.getCreateId()))
      throw new ServiceException("导出任务不存在或不在您的范围。", 403);
  }

  /**
   * @param task 已确认归属的任务，当前业务权限仍需有效
   */
  private void requireDownloadable(ReportTask task) {
    if (!"SUCCESS".equals(task.getStatus())
        || task.getFileId() == null
        || task.getFileId().isBlank()) throw new ServiceException("任务尚无可下载文件，请刷新任务状态。", 409);
    if ("biz_example".equals(task.getBizModel())
        && (!SecurityUtils.hasPermi("bizExample:list")
            || !SecurityUtils.hasPermi("bizExample:query")))
      throw new ServiceException("业务功能示例读取权限已不可用，不能下载该报表。", 403);
  }
}
