/**
 * 主要用于Entity到VO的数据装配，其他的装配逻辑建议遵循单一职责原则，由各自实现。
 *
 * <p>例如：DTO转Entity在DTO中由其实例方法来装配；业务代码中常用的列表VO和详情VO通常需要组装复杂的业务数据，则在AppService层各自装配。
 *
 * <p>命名规则：Entity+Assembler
 */
package com.twinkle.activiti.domain.assembler;

