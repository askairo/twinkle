package com.twinkle.common.utils.http;

import com.alibaba.fastjson2.JSON;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.*;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.net.URI;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import static org.springframework.http.HttpHeaders.ACCEPT_LANGUAGE;

/**
 * @author Jacky.Fan
 * @date 2019年2月28日
 * @Description: httpClient工具类
 */
public class HttpClientUtils {

    // 编码格式。发送编码格式统一用UTF-8
    private static final String ENCODING = "UTF-8";

    // 设置连接超时时间，单位毫秒。
    public static final int CONNECT_TIMEOUT = 30000;

    // 请求获取数据的超时时间(即响应时间)，单位毫秒。
    public static final int SOCKET_TIMEOUT = 600000;
    private static final RequestConfig requestConfig = RequestConfig.custom()
            .setConnectTimeout(CONNECT_TIMEOUT).setSocketTimeout(SOCKET_TIMEOUT).build();

    /**
     * 发送get请求；不带请求头和请求参数
     *
     * @param url 请求地址
     */
    public static Object doGet(String url) throws Exception {
        return doGet(url, null, null);
    }

    /**
     * 发送get请求；带请求参数
     *
     * @param url     请求地址
     * @param headers 请求头集合
     */
    public static Object doGet(String url, Map<String, String> headers) throws Exception {
        return doGet(url, headers, null);
    }

    /**
     * 发送get请求；带请求头和请求参数
     *
     * @param url     请求地址
     * @param headers 请求头集合
     * @param params  请求参数集合
     */
    public static Object doGet(String url, Map<String, String> headers, Map<String, String> params) throws Exception {
        // 创建访问的地址
        URIBuilder uriBuilder = new URIBuilder(url);
        if (params != null) {
            Set<Entry<String, String>> entrySet = params.entrySet();
            for (Entry<String, String> entry : entrySet) {
                uriBuilder.setParameter(entry.getKey(), entry.getValue());
            }
        }

        // 创建http对象
        HttpGet httpGet = new HttpGet(uriBuilder.build());
		/*
		  setConnectTimeout：设置连接超时时间，单位毫秒。
		  setConnectionRequestTimeout：设置从connect Manager(连接池)获取Connection
		  超时时间，单位毫秒。这个属性是新加的属性，因为目前版本是可以共享连接池的。
		  setSocketTimeout：请求获取数据的超时时间(即响应时间)，单位毫秒。
		  如果访问一个接口，多少时间内无法返回数据，就直接放弃此次调用。
		 */
        httpGet.setConfig(requestConfig);

        // 设置请求头
        packageHeader(headers, httpGet);
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 执行请求并获得响应结果
            return getHttpClientResult(httpClient, httpGet);
        }
    }

    /**
     * 发送post请求；带请求头和请求参数
     *
     * @param url       请求地址
     * @param headers   请求头集合
     * @param paramJson 请求参数json
     */
    public static Object doPostWithJson(String url, Map<String, String> headers, String paramJson) throws Exception {
        // 创建http对象
        HttpPost httpPost = new HttpPost(url);
		/*
		  setConnectTimeout：设置连接超时时间，单位毫秒。
		  setConnectionRequestTimeout：设置从connect Manager(连接池)获取Connection
		  超时时间，单位毫秒。这个属性是新加的属性，因为目前版本是可以共享连接池的。
		  setSocketTimeout：请求获取数据的超时时间(即响应时间)，单位毫秒。
		  如果访问一个接口，多少时间内无法返回数据，就直接放弃此次调用。
		 */
        httpPost.setConfig(requestConfig);
        // 设置请求头
        packageHeader(headers, httpPost);

        // 封装请求参数
        packageParamJson(paramJson, httpPost);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 执行请求并获得响应结果
            return getHttpClientResult(httpClient, httpPost);
        }
    }

    /**
     * 发送put请求；带请求参数
     *
     * @param url       请求地址
     * @param paramJson 参数集合
     */
    public static Object doPutWithJson(String url, Map<String, String> headers, String paramJson) throws Exception {
        HttpPut httpPut = new HttpPut(url);
        httpPut.setConfig(requestConfig);

        // 设置请求头
        packageHeader(headers, httpPut);

        packageParamJson(paramJson, httpPut);
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            return getHttpClientResult(httpClient, httpPut);
        }
    }

    /**
     * 发送delete请求；不带请求参数
     *
     * @param url 请求地址
     */
    public static Object doDelete(String url, Map<String, String> headers) throws Exception {
        HttpDelete httpDelete = new HttpDelete(url);
        httpDelete.setConfig(requestConfig);
        // 设置请求头
        packageHeader(headers, httpDelete);

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            return getHttpClientResult(httpClient, httpDelete);
        }
    }

    public static Object doDeleteWithJson(String url, Map<String, String> headers, String paramJson) throws Exception {
        HttpDeleteWithBody httpDelete = new HttpDeleteWithBody(url);
        httpDelete.setConfig(requestConfig);

        // 设置请求头
        packageHeader(headers, httpDelete);
        packageParamJson(paramJson, httpDelete);
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            return getHttpClientResult(httpClient, httpDelete);
        }
    }

    /**
     * Description: 封装请求头
     */
    private static void packageHeader(Map<String, String> params, HttpRequestBase httpMethod) {
        // 封装请求头
        //httpMethod.setHeader(USER_NAME, UserHolder.get());
        //httpMethod.setHeader(ACCEPT_LANGUAGE, LocaleHolder.get());
        //httpMethod.setHeader("tenant", DataSourceTenantContextHolder.getCurrentTenant());
        if (params != null) {
            Set<Entry<String, String>> entrySet = params.entrySet();
            for (Entry<String, String> entry : entrySet) {
                // 设置到请求头到HttpRequestBase对象中
                httpMethod.setHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * Description: 封装请求参数
     */
    private static void packageParamJson(String paramJson, HttpEntityEnclosingRequestBase httpMethod) {
        // 封装请求参数
        if (paramJson != null) {
            StringEntity entity = new StringEntity(paramJson, "utf-8");//解决中文乱码问题
            entity.setContentEncoding("UTF-8");
            entity.setContentType("application/json");
            // 设置到请求的http对象中
            httpMethod.setEntity(entity);
        }
    }

    /**
     * Description: 获得响应结果
     */
    @SuppressWarnings("DuplicatedCode")
    private static Object getHttpClientResult(CloseableHttpClient httpClient, HttpRequestBase httpMethod) throws Exception {
        // 执行请求
        try (CloseableHttpResponse httpResponse = httpClient.execute(httpMethod)) {
            // 获取返回结果
            if (httpResponse != null && httpResponse.getStatusLine() != null) {
                String content = "";
                if (httpResponse.getEntity() != null) {
                    content = EntityUtils.toString(httpResponse.getEntity(), ENCODING);
                }
                Object object;
                try {
                    if (content.startsWith("[")) {
                        object = JSON.parseArray(content);
                    } else if (content.startsWith("{")) {
                        object = JSON.parseObject(content);
                    } else {
                        object = content;
                    }
                } catch (Exception e) {
                    object = content;
                }
                return object;
            }
        }
        return null;
    }

    public static class HttpDeleteWithBody extends HttpEntityEnclosingRequestBase {
        public final static String METHOD_NAME = "DELETE";

        public HttpDeleteWithBody(final String uri) {
            super();
            setURI(URI.create(uri));
        }

        @Override
        public String getMethod() {
            return METHOD_NAME;
        }

    }
}



