package com.twinkle.system.appservice;

import com.twinkle.common.core.domain.entity.SysDictData;
import com.twinkle.system.service.ISysDictTypeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 跨模块只读字典边界，不向业务暴露字典Mapper/Service。 */
@Service
@RequiredArgsConstructor
public class DictionaryReferenceAppService {
  private final ISysDictTypeService dictionaries;

  /**
   * @param type 服务端定义的字典类型 @return 当前有效字典数据
   */
  public List<SysDictData> entries(String type) {
    return dictionaries.selectDictDataByType(type);
  }
}
