package com.twinkle.framework.web.service;

import cn.hutool.core.util.ObjectUtil;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.constant.Constants;
import com.twinkle.common.core.domain.model.LoginUser;
import com.twinkle.common.core.redis.RedisCache;
import com.twinkle.common.security.JwtAuthenticationSupport;
import com.twinkle.common.utils.ServletUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.ip.AddressUtils;
import com.twinkle.common.utils.ip.IpUtils;
import com.twinkle.common.utils.uuid.IdUtils;
import eu.bitwalker.useragentutils.UserAgent;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * JWT token assembly implementing ordinary-jar {@link JwtAuthenticationSupport}. Remains product
 * framework assembly (Redis/JWT secrets); not packed into the platform aggregate starter.
 *
 * @author twinkle
 */
@Component
public class TokenService implements JwtAuthenticationSupport {
  private static final Logger log = LoggerFactory.getLogger(TokenService.class);

  // 令牌自定义标识
  @Value("${token.header}")
  private String header;

  // 令牌秘钥
  @Value("${token.secret}")
  private String secret;

  // 令牌有效期（默认30分钟）
  @Value("${token.expireTime}")
  private int expireTime;

  protected static final long MILLIS_SECOND = 1000;

  protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

  private static final Long MILLIS_MINUTE_TEN = 20 * 60 * 1000L;

  @Autowired private RedisCache redisCache;

  /**
   * 获取用户身份信息
   *
   * @param request 当前请求
   * @return 用户信息
   */
  @Override
  public LoginUser getLoginUser(HttpServletRequest request) {
    // 获取请求携带的令牌
    String token = getToken(request);
    if (StringUtils.isNotEmpty(token)) {
      try {
        Claims claims = parseToken(token);
        // 解析对应的权限以及用户信息
        String uuid = (String) claims.get(Constants.LOGIN_USER_KEY);
        String userKey = getTokenKey(uuid);
        return redisCache.getCacheObject(userKey);
      } catch (Exception e) {
        log.error("获取用户信息异常:", e);
      }
    }
    return null;
  }

  /** 设置用户身份信息 */
  public void setLoginUser(LoginUser loginUser) {
    if (StringUtils.isNotNull(loginUser) && StringUtils.isNotEmpty(loginUser.getToken())) {
      refreshToken(loginUser);
    }
  }

  /** 删除用户身份信息 */
  public void delLoginUser(String token) {
    if (StringUtils.isNotEmpty(token)) {
      String userKey = getTokenKey(token);
      redisCache.deleteObject(userKey);
    }
  }

  /**
   * 删除用户身份信息
   *
   * <p>根据用户id
   *
   * @param userId 用户id
   */
  public void delLoginUser(Long userId) {
    if (userId == null) {
      return;
    }

    // 获取所有当前的登录的用户列表
    Collection<String> keys = redisCache.keys(CacheConstants.LOGIN_TOKEN_KEY + "*");

    // 找到对应用户的token 并删除
    keys.forEach(
        key -> {
          // 获取用户信息
          LoginUser user = redisCache.getCacheObject(key);
          // 如果用户信息中包含当前角色，则添加到用户列表中
          if (ObjectUtil.isNotNull(user) && ObjectUtil.equals(user.getUserId(), userId)) {
            redisCache.deleteObject(key);
          }
        });
  }

  /**
   * 创建令牌
   *
   * @param loginUser 用户信息
   * @return 令牌
   */
  public String createToken(LoginUser loginUser) {
    String token = IdUtils.fastUUID();
    loginUser.setToken(token);
    setUserAgent(loginUser);
    refreshToken(loginUser);

    Map<String, Object> claims = new HashMap<>();
    claims.put(Constants.LOGIN_USER_KEY, token);
    return createToken(claims);
  }

  /**
   * 验证令牌有效期，相差不足20分钟，自动刷新缓存
   *
   * @param loginUser 登录用户
   */
  @Override
  public void verifyToken(LoginUser loginUser) {
    long expireTime = loginUser.getExpireTime();
    long currentTime = System.currentTimeMillis();
    if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
      refreshToken(loginUser);
    }
  }

  /**
   * 刷新令牌有效期
   *
   * @param loginUser 登录信息
   */
  public void refreshToken(LoginUser loginUser) {
    loginUser.setLoginTime(System.currentTimeMillis());
    loginUser.setExpireTime(loginUser.getLoginTime() + expireTime * MILLIS_MINUTE);
    // 根据uuid将loginUser缓存
    String userKey = getTokenKey(loginUser.getToken());
    redisCache.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES);
  }

  /**
   * 设置用户代理信息
   *
   * @param loginUser 登录信息
   */
  public void setUserAgent(LoginUser loginUser) {
    UserAgent userAgent =
        UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
    String ip = IpUtils.getIpAddr();
    loginUser.setIpaddr(ip);
    loginUser.setLoginLocation(AddressUtils.getRealAddressByIP(ip));
    loginUser.setBrowser(userAgent.getBrowser().getName());
    loginUser.setOs(userAgent.getOperatingSystem().getName());
  }

  /**
   * 从数据声明生成令牌
   *
   * @param claims 数据声明
   * @return 令牌
   */
  private String createToken(Map<String, Object> claims) {
    String token =
        Jwts.builder().setClaims(claims).signWith(SignatureAlgorithm.HS512, secret).compact();
    return token;
  }

  /**
   * 从令牌中获取数据声明
   *
   * @param token 令牌
   * @return 数据声明
   */
  private Claims parseToken(String token) {
    return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
  }

  /**
   * 从令牌中获取用户名
   *
   * @param token 令牌
   * @return 用户名
   */
  public String getUsernameFromToken(String token) {
    Claims claims = parseToken(token);
    return claims.getSubject();
  }

  /**
   * 获取请求token
   *
   * @param request
   * @return token
   */
  private String getToken(HttpServletRequest request) {
    String token = request.getHeader(header);
    if (StringUtils.isNotEmpty(token) && token.startsWith(Constants.TOKEN_PREFIX)) {
      token = token.replace(Constants.TOKEN_PREFIX, "");
    }
    return token;
  }

  private String getTokenKey(String uuid) {
    return CacheConstants.LOGIN_TOKEN_KEY + uuid;
  }
}
