package com.twinkle.common.security.spi;

/**
 * Direct-report identity used by field permission without exposing a system entity to callers.
 *
 * @param userId account id, may be null when the source row has none
 * @param userName login name, may be blank
 * @param nickName display name, may be blank
 */
public record SubordinateIdentity(Long userId, String userName, String nickName) {}
