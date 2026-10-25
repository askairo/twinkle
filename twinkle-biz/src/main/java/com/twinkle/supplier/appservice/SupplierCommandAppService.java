package com.twinkle.supplier.appservice;

import com.twinkle.supplier.domain.dto.SupplierDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 保存并提交的外层事务；启动失败不能留下半份主从资料。 */
@Service
@RequiredArgsConstructor
public class SupplierCommandAppService {
  private final SupplierAppService suppliers;
  /** @param dto 输入资料 @param submit 是否保存并提交 @return 创建主键 */
  @Transactional(rollbackFor = Exception.class)
  public String create(SupplierDTO dto, boolean submit) {
    String id=suppliers.create(dto,submit); if(submit) suppliers.submit(Long.valueOf(id)); return id;
  }
  /** @param id 供应商主键 @param dto 完整资料 @param submit 是否保存并提交 */
  @Transactional(rollbackFor = Exception.class)
  public void update(Long id,SupplierDTO dto,boolean submit) { suppliers.update(id,dto); if(submit) suppliers.submit(id); }
}
