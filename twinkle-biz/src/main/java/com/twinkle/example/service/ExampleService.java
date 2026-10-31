package com.twinkle.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.example.domain.*;
import com.twinkle.example.domain.vo.ExampleCountVO;
import com.twinkle.example.mapper.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 本模块实体持久化；跨主从事务由AppService统一管理。 */
@Service
public class ExampleService extends ServiceImpl<ExampleMapper, Example> {
  @Autowired private ExampleContactMapper contacts;

  /**
   * @param filter 已授权过滤 @return 可分页的实体集合
   */
  public List<Example> visible(ExampleFilter filter) {
    return baseMapper.visible(filter);
  }

  /**
   * 持久化新草稿；挂操作日志以便创建后按主键回读快照。
   *
   * @param entity 已填编号与审计的实体
   * @return 是否插入成功
   */
  @EnableOperateLog(
      operateType = BusinessType.INSERT,
      serviceClass = ExampleService.class,
      bizModel = "业务功能示例")
  public boolean create(Example entity) {
    return save(entity);
  }

  /**
   * @param filter 同列表过滤 @return 各状态计数
   */
  public List<ExampleCountVO> counts(ExampleFilter filter) {
    return baseMapper.counts(filter);
  }

  /**
   * @param id 主键 @return 行锁保护实体
   */
  public Example lock(Long id) {
    return baseMapper.lock(id);
  }

  /**
   * @param row 资料与旧版本 @return 成功写入的行数
   */
  public int updateDraft(Example row) {
    return baseMapper.updateDraft(row);
  }

  /**
   * @param row 业务新状态及旧版本 @return 修改行数
   */
  public int changeStatus(Example row) {
    return baseMapper.changeStatus(row);
  }

  /**
   * @param applicantId 认证用户 @param key 创建请求键 @return 已提交结果或null
   */
  public Example creation(Long applicantId, String key) {
    return baseMapper.creation(applicantId, key);
  }

  /**
   * @param id 供应商ID @return 稳定顺序的未删除联系人
   */
  public List<ExampleContact> contacts(Long id) {
    return contacts.selectList(
        new LambdaQueryWrapper<ExampleContact>()
            .eq(ExampleContact::getBizExampleId, id)
            .orderByAsc(ExampleContact::getOrderNum)
            .orderByAsc(ExampleContact::getId));
  }

  /**
   * @param id 当前供应商，新增时可空 @param credit 非空规范化信用代码 @return 是否已占用
   */
  public boolean creditExists(Long id, String credit) {
    return credit != null
        && lambdaQuery()
            .eq(Example::getCreditCode, credit)
            .ne(id != null, Example::getId, id)
            .exists();
  }

  /**
   * @param id 当前供应商 @param name 规范化名称 @return 可重复名称的计数，不披露其他供应商身份
   */
  public long duplicateNames(Long id, String name) {
    return lambdaQuery()
        .eq(Example::getBizExampleName, name)
        .ne(id != null, Example::getId, id)
        .count();
  }

  /**
   * 保存主从差异；调用方已持父行锁并校验明细归属。
   *
   * @param id 供应商主键 @param rows 已补全创建/修改审计的联系人
   */
  public void saveContacts(Long id, List<ExampleContact> rows) {
    Set<Long> kept = new HashSet<>();
    for (ExampleContact row : rows) {
      if (row.getId() == null) {
        if (contacts.insert(row) != 1)
          throw new com.twinkle.common.exception.ServiceException("联系人未能保存，请重试。");
      } else if (contacts.updateContact(row) != 1)
        throw new com.twinkle.common.exception.ServiceException("联系人已变化，请刷新后重试。", 409);
      kept.add(row.getId());
    }
    for (ExampleContact old : contacts(id))
      if (!kept.contains(old.getId())) contacts.deleteById(old.getId());
  }

  /**
   * 逻辑删除主从，禁止物理删除审计或文件。
   *
   * @param id 已验证的未提交草稿
   */
  public void deleteDraft(Long id) {
    contacts.delete(
        new LambdaQueryWrapper<ExampleContact>().eq(ExampleContact::getBizExampleId, id));
    removeById(id);
  }
}
