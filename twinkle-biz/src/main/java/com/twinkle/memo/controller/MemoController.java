package com.twinkle.memo.controller;

import com.twinkle.common.annotation.Log;
import com.twinkle.common.annotation.RepeatSubmit;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.ApiResult;
import com.twinkle.common.core.page.PageResult;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.memo.appservice.MemoAppService;
import com.twinkle.memo.domain.dto.MemoDTO;
import com.twinkle.memo.domain.dto.MemoQueryDTO;
import com.twinkle.memo.domain.vo.MemoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** 备忘 HTTP 边界；业务编排在 AppService。 */
@RestController
@RequestMapping("/biz/memos")
@Tag(name = "备忘")
@RequiredArgsConstructor
public class MemoController extends BaseController {
  private final MemoAppService memos;

  /**
   * @param query 筛选
   * @return 分页列表
   */
  @GetMapping
  @Operation(summary = "备忘分页列表")
  @PreAuthorize("@ss.hasPermi('memo:list')")
  public PageResult<List<MemoVO>> list(@Valid MemoQueryDTO query) {
    startPage();
    return getDataTable(memos.list(query));
  }

  /**
   * @param id 主键
   * @return 详情
   */
  @GetMapping("/{id}")
  @Operation(summary = "备忘详情")
  @PreAuthorize("@ss.hasPermi('memo:query')")
  public ApiResult<MemoVO> detail(@PathVariable Long id) {
    return ApiResult.success(memos.detail(id));
  }

  /**
   * @param dto 表单
   * @return 新主键字符串
   */
  @PostMapping
  @Operation(summary = "新建备忘")
  @PreAuthorize("@ss.hasPermi('memo:add')")
  @Log(
      title = "备忘",
      businessType = BusinessType.INSERT,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<String> create(@Valid @RequestBody MemoDTO dto) {
    return ApiResult.success("保存成功", memos.create(dto));
  }

  /**
   * @param id 主键
   * @param dto 表单
   * @return 空载荷
   */
  @PutMapping("/{id}")
  @Operation(summary = "更新备忘")
  @PreAuthorize("@ss.hasPermi('memo:edit')")
  @Log(
      title = "备忘",
      businessType = BusinessType.UPDATE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> update(@PathVariable Long id, @Valid @RequestBody MemoDTO dto) {
    memos.update(id, dto);
    return ApiResult.success();
  }

  /**
   * @param id 主键
   * @return 空载荷
   */
  @DeleteMapping("/{id}")
  @Operation(summary = "删除备忘")
  @PreAuthorize("@ss.hasPermi('memo:remove')")
  @Log(
      title = "备忘",
      businessType = BusinessType.DELETE,
      isSaveRequestData = false,
      isSaveResponseData = false)
  @RepeatSubmit
  public ApiResult<Void> remove(@PathVariable Long id) {
    memos.remove(id);
    return ApiResult.success();
  }
}
