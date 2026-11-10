package com.twinkle.common.security.spi;

import java.util.List;

/**
 * Consumer-supplied lookup of direct reports. Field-permission serialization must not reflect into
 * a system service bean.
 */
public interface DirectSubordinateQuery {

  /**
   * Returns the leader's direct reports.
   *
   * @param leaderId leader user id
   * @return direct reports; empty when the leader has none
   */
  List<SubordinateIdentity> findDirectSubordinates(Long leaderId);
}
