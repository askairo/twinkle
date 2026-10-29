package com.twinkle.supplier.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.supplier.domain.*;
import com.twinkle.supplier.domain.vo.SupplierCountVO;
import com.twinkle.supplier.mapper.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 本模块实体持久化；跨主从事务由AppService统一管理。 */
@Service
public class SupplierService extends ServiceImpl<SupplierMapper, Supplier> {
  @Autowired private SupplierContactMapper contacts;

  /** @param filter 已授权过滤 @return 可分页的实体集合 */
  public List<Supplier> visible(SupplierFilter filter) { return baseMapper.visible(filter); }
  /**
   * 持久化新草稿；挂操作日志以便创建后按主键回读快照。
   * @param entity 已填编号与审计的实体
   * @return 是否插入成功
   */
  @EnableOperateLog(operateType = BusinessType.INSERT, serviceClass = SupplierService.class, bizModel = "业务功能示例")
  public boolean create(Supplier entity) { return save(entity); }
  /** @param filter 同列表过滤 @return 各状态计数 */
  public List<SupplierCountVO> counts(SupplierFilter filter) { return baseMapper.counts(filter); }
  /** @param id 主键 @return 行锁保护实体 */
  public Supplier lock(Long id) { return baseMapper.lock(id); }
  /** @param row 资料与旧版本 @return 成功写入的行数 */
  public int updateDraft(Supplier row) { return baseMapper.updateDraft(row); }
  /** @param row 业务新状态及旧版本 @return 修改行数 */
  public int changeStatus(Supplier row) { return baseMapper.changeStatus(row); }
  /** @param applicantId 认证用户 @param key 创建请求键 @return 已提交结果或null */
  public Supplier creation(Long applicantId,String key) { return baseMapper.creation(applicantId,key); }
  /** @param id 供应商ID @return 稳定顺序的未删除联系人 */
  public List<SupplierContact> contacts(Long id) {
    return contacts.selectList(new LambdaQueryWrapper<SupplierContact>().eq(SupplierContact::getSupplierId, id)
        .orderByAsc(SupplierContact::getOrderNum).orderByAsc(SupplierContact::getId));
  }
  /** @param id 当前供应商，新增时可空 @param credit 非空规范化信用代码 @return 是否已占用 */
  public boolean creditExists(Long id, String credit) {
    return credit != null && lambdaQuery().eq(Supplier::getCreditCode, credit).ne(id != null, Supplier::getId, id).exists();
  }
  /** @param id 当前供应商 @param name 规范化名称 @return 可重复名称的计数，不披露其他供应商身份 */
  public long duplicateNames(Long id, String name) {
    return lambdaQuery().eq(Supplier::getSupplierName, name).ne(id != null, Supplier::getId, id).count();
  }
  /** 保存主从差异；调用方已持父行锁并校验明细归属。
   * @param id 供应商主键 @param rows 已补全创建/修改审计的联系人 */
  public void saveContacts(Long id, List<SupplierContact> rows) {
    Set<Long> kept = new HashSet<>();
    for (SupplierContact row : rows) {
      if (row.getId() == null) {
        if (contacts.insert(row) != 1) throw new com.twinkle.common.exception.ServiceException("联系人未能保存，请重试。");
      }
      else if (contacts.updateContact(row) != 1) throw new com.twinkle.common.exception.ServiceException("联系人已变化，请刷新后重试。", 409);
      kept.add(row.getId());
    }
    for (SupplierContact old : contacts(id)) if (!kept.contains(old.getId())) contacts.deleteById(old.getId());
  }
  /** 逻辑删除主从，禁止物理删除审计或文件。
   * @param id 已验证的未提交草稿 */
  public void deleteDraft(Long id) {
    contacts.delete(new LambdaQueryWrapper<SupplierContact>().eq(SupplierContact::getSupplierId, id));
    removeById(id);
  }
}
