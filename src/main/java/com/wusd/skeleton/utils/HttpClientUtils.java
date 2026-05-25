package com.wusd.skeleton.utils;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HTTP客户端工具类 - 适配OkHttp 3.14.9
 * 支持JSON参数的POST请求和泛型返回
 */
public class HttpClientUtils {

    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final ObjectMapper objectMapper;

    // 单例实例
    private static volatile HttpClientUtils instance;

    /**
     * 私有构造方法
     */
    private HttpClientUtils() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private HttpClientUtils(int timeout) {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(timeout, TimeUnit.SECONDS)
                .readTimeout(timeout, TimeUnit.SECONDS)
                .writeTimeout(timeout, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * 获取单例实例
     */
    public static HttpClientUtils getInstance() {
        if (instance == null) {
            synchronized (HttpClientUtils.class) {
                if (instance == null) {
                    instance = new HttpClientUtils();
                }
            }
        }
        return instance;
    }

    /**
     * 配置自定义的OkHttpClient
     */
    public static void setInstance(HttpClientUtils customInstance) {
        synchronized (HttpClientUtils.class) {
            instance = customInstance;
        }
    }

    /**
     * 创建新的实例（非单例）
     */
    public static HttpClientUtils createNewInstance() {
        return new HttpClientUtils();
    }

    public static HttpClientUtils createNewInstance(int timeoutSeconds) {
        return new HttpClientUtils(timeoutSeconds);
    }

    /**
     * 执行POST请求（泛型返回）
     * @param url 请求URL
     * @param requestBody 请求体对象
     * @param responseType 返回类型
     * @return 响应对象
     */
    public <T> T post(String url, Object requestBody, Class<T> responseType) throws IOException {
        return post(url, requestBody, null, responseType);
    }

    /**
     * 执行POST请求（复杂泛型返回）
     * @param url 请求URL
     * @param requestBody 请求体对象
     * @param typeReference TypeReference对象
     * @return 响应对象
     */
    public <T> T post(String url, Object requestBody, TypeReference<T> typeReference) throws IOException {
        return post(url, requestBody, null, typeReference);
    }

    /**
     * 执行POST请求（带headers，简单泛型）
     */
    public <T> T post(String url, Object requestBody, Map<String, String> headers,
                      Class<T> responseType) throws IOException {
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        // OkHttp 3.x 的写法
        RequestBody body = RequestBody.create(JSON_MEDIA_TYPE, jsonBody);

        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .post(body);

        addHeaders(requestBuilder, headers);

        Request request = requestBuilder.build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Request failed with code: " + response.code()
                        + ", message: " + response.message());
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("Response body is null");
            }

            String responseString = responseBody.string();
            if (responseType == String.class) {
                return responseType.cast(responseString);
            }
            return JSON.parseObject(responseString, responseType);
//            return objectMapper.readValue(responseString, responseType);
        }
    }

    /**
     * 执行POST请求（带headers，复杂泛型）
     */
    public <T> T post(String url, Object requestBody, Map<String, String> headers,
                      TypeReference<T> typeReference) throws IOException {
        String jsonBody = objectMapper.writeValueAsString(requestBody);
        RequestBody body = RequestBody.create(JSON_MEDIA_TYPE, jsonBody);

        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .post(body);

        addHeaders(requestBuilder, headers);

        Request request = requestBuilder.build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Request failed with code: " + response.code()
                        + ", message: " + response.message());
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("Response body is null");
            }

            String responseString = responseBody.string();
            return objectMapper.readValue(responseString, typeReference);
        }
    }

    /**
     * 执行POST请求（原始JSON字符串）
     */
    public <T> T postJson(String url, String jsonBody, Class<T> responseType) throws IOException {
        RequestBody body = RequestBody.create(JSON_MEDIA_TYPE, jsonBody);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Request failed with code: " + response.code());
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("Response body is null");
            }

            String responseString = responseBody.string();
            if (responseType == String.class) {
                return responseType.cast(responseString);
            }
            return objectMapper.readValue(responseString, responseType);
        }
    }

    /**
     * 添加headers到请求
     */
    private void addHeaders(Request.Builder requestBuilder, Map<String, String> headers) {
        if (headers != null && !headers.isEmpty()) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * 获取ObjectMapper（供扩展使用）
     */
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    /**
     * 获取OkHttpClient（供扩展使用）
     */
    public OkHttpClient getOkHttpClient() {
        return client;
    }

    /**
     * 关闭HttpClient
     */
    public void close() {
        if (client != null) {
            try {
                client.dispatcher().executorService().shutdown();
                client.connectionPool().evictAll();
                if (client.cache() != null) {
                    client.cache().close();
                }
            } catch (Exception e) {
                // 忽略关闭异常
            }
        }
    }
}