package com.twinkle.common.constant;

import io.jsonwebtoken.Claims;
import java.util.Locale;

/** 通用常量信息 */
public class Constants {
  public static final String UTF8 = "UTF-8";
  public static final String GBK = "GBK";
  public static final Locale DEFAULT_LOCALE = Locale.SIMPLIFIED_CHINESE;
  public static final String WWW = "www.";
  public static final String HTTP = "http://";
  public static final String HTTPS = "https://";
  public static final String SUCCESS = "0";
  public static final String FAIL = "1";
  public static final String DOING = "2";
  public static final String LOGIN_SUCCESS = "Success";
  public static final String LOGOUT = "Logout";
  public static final String REGISTER = "Register";
  public static final String LOGIN_FAIL = "Error";
  public static final String ALL_PERMISSION = "*:*:*";
  public static final String SUPER_ADMIN = "admin";
  public static final String ROLE_DELIMETER = ",";
  public static final String PERMISSION_DELIMETER = ",";
  public static final Integer CAPTCHA_EXPIRATION = 2;
  /** 仅由服务端MCP会话过滤器设置，用于同一已认证请求的异步/错误派发，不读取HTTP同名头。 */
  public static final String MCP_AUTHENTICATED_REQUEST = "twinkle.mcp.authenticated-request";
  public static final String TOKEN = "token";
  public static final String TOKEN_PREFIX = "Bearer ";
  public static final String LOGIN_USER_KEY = "login_user_key";
  public static final String JWT_USERID = "userid";
  public static final String JWT_USERNAME = Claims.SUBJECT;
  public static final String JWT_AVATAR = "avatar";
  public static final String JWT_CREATED = "created";
  public static final String PWD_EXPIRE = "pwd_expire";
  public static final String JWT_AUTHORITIES = "authorities";
  public static final String RESOURCE_PREFIX = "/profile";
  public static final String LOOKUP_RMI = "rmi:";
  public static final String LOOKUP_LDAP = "ldap:";
  public static final String LOOKUP_LDAPS = "ldaps:";

  public static final String[] JSON_WHITELIST_STR = {"org.springframework", "com.twinkle"};

  public static final String[] JOB_WHITELIST_STR = {
    "com.twinkle.quartz.task"
  };

  public static final String[] JOB_ERROR_STR = {
    "java.net.URL",
    "javax.naming.InitialContext",
    "org.yaml.snakeyaml",
    "org.springframework",
    "org.apache",
    "com.twinkle.common.utils.file",
    "com.twinkle.common.config",
    "com.twinkle.generator"
  };
}
