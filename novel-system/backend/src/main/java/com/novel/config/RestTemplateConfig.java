package com.novel.config;

import jakarta.annotation.PreDestroy;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate 配置类
 * 配置连接池、超时时间等参数，提升 AI 调用性能
 */
@Configuration
public class RestTemplateConfig {

    /**
     * 连接超时时间（毫秒）
     */
    private static final int CONNECT_TIMEOUT = 5000;

    /**
     * 读取超时时间（毫秒）- AI 调用可能较慢，设置 60 秒
     */
    private static final int READ_TIMEOUT = 60000;

    /**
     * 连接池最大连接数
     */
    private static final int MAX_TOTAL_CONNECTIONS = 50;

    /**
     * 每个路由的最大连接数
     */
    private static final int MAX_PER_ROUTE_CONNECTIONS = 20;

    /**
     * 连接池管理器，用于优雅关闭
     */
    private PoolingHttpClientConnectionManager connectionManager;

    /**
     * HttpClient 实例，用于优雅关闭
     */
    private CloseableHttpClient httpClient;

    /**
     * 创建配置了连接池和超时的 RestTemplate 单例
     */
    @Bean
    public RestTemplate restTemplate() {
        // 创建连接池管理器
        connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(MAX_TOTAL_CONNECTIONS);
        connectionManager.setDefaultMaxPerRoute(MAX_PER_ROUTE_CONNECTIONS);

        // 创建 HttpClient，配置超时
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofMilliseconds(CONNECT_TIMEOUT))
                .setResponseTimeout(Timeout.ofMilliseconds(READ_TIMEOUT))
                .build();

        httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .build();

        // 创建请求工厂
        HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);

        return new RestTemplate(requestFactory);
    }

    /**
     * 应用关闭时优雅释放连接池资源
     */
    @PreDestroy
    public void destroy() {
        try {
            if (httpClient != null) {
                httpClient.close();
            }
        } catch (Exception e) {
            // 忽略关闭异常
        }
        if (connectionManager != null) {
            connectionManager.close();
        }
    }
}
