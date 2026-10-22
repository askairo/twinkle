package com.twinkle.system.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.twinkle.common.annotation.Log;
import com.twinkle.common.core.controller.BaseController;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.common.core.page.TableDataInfo;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.system.domain.UserExtendProperty;
import com.twinkle.system.domain.dto.userextend.UserExtendDTO;
import com.twinkle.system.domain.dto.userextend.UserExtendPropertyQueryDTO;
import com.twinkle.system.domain.vo.UserExtendPropertyVO;
import com.twinkle.system.service.IUserExtendPropertyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;import java.util.List;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 描述: 用户扩展属性Controller
 *
 * <p>创建日期: 2025-07-11
 *
 * @author dingsheng
 */
@Tag(name ="用户扩展属性")
@RestController
@RequestMapping("/system/property")
public class UserExtendPropertyController extends BaseController {
  @Autowired private IUserExtendPropertyService userExtendPropertyService;

@Operation(summary = "列表")
  @PostMapping("/list")
  public TableDataInfo<List<UserExtendPropertyVO>> list(
      @RequestBody UserExtendPropertyQueryDTO userExtendPropertyQueryDTO) {
    startPage();
    List<UserExtendPropertyVO> list = userExtendPropertyService.list(userExtendPropertyQueryDTO);
    return getDataTable(list);
  }

@Operation(summary = "修改")
  @Log(title = "用户扩展属性", businessType = BusinessType.UPDATE)
  @PutMapping
  public AjaxResultNew<Integer> submit(@Valid @RequestBody UserExtendDTO userExtendDTO) {
    return toAjaxNew(userExtendPropertyService.submit(userExtendDTO));
  }

@Operation(summary = "删除")
  @Log(title = "用户扩展属性", businessType = BusinessType.DELETE)
  @DeleteMapping("/{userId}/{type}")
  public AjaxResultNew<Integer> remove(
      @PathVariable("userId") Long userId, @PathVariable("type") String type) {
    return toAjaxNew(
        userExtendPropertyService.remove(
            Wrappers.<UserExtendProperty>lambdaQuery()
                .eq(UserExtendProperty::getUserId, userId)
                .eq(UserExtendProperty::getType, type)));
  }
}

