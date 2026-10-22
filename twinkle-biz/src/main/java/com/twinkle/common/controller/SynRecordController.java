package com.twinkle.common.controller;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.domain.DTO.SynRecordQueryDTO;
import com.twinkle.common.domain.VO.SynRecordVO;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.service.ISynRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 描述: 同步记录Controller
 *
 * <p>创建日期: 2025-03-07
 *
 * @author dingsheng
 */
@Tag(name ="同步记录")
@RestController
@RequestMapping("/common/record")
public class SynRecordController extends BaseController {
  @Autowired private ISynRecordService synRecordService;

@Operation(summary = "列表")
  @Log(title = "同步记录-列表", businessType = BusinessType.QUERY, isSaveResponseData = false)
@PostMapping("/list")
  public TableDataInfo<List<SynRecordVO>> list(@RequestBody SynRecordQueryDTO synRecordQueryDTO) {
    startPage();
    List<SynRecordVO> list = synRecordService.list(synRecordQueryDTO);
    return getDataTable(list);
  }
}

