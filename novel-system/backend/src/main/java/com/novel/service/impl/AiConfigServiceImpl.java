package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.entity.AiConfig;
import com.novel.mapper.AiConfigMapper;
import com.novel.service.AiConfigService;
import com.novel.utils.IdReorganizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiConfigServiceImpl implements AiConfigService {

    private static final Logger log = LoggerFactory.getLogger(AiConfigServiceImpl.class);

    @Autowired
    private AiConfigMapper aiConfigMapper;

    @Autowired
    private RestTemplate restTemplate;

    private static final Map<String, String> DEFAULT_API_URLS = new HashMap<>();
    private static final Map<String, String> DEFAULT_MODELS = new HashMap<>();

    static {
        DEFAULT_API_URLS.put("qwen", "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions");
        DEFAULT_API_URLS.put("deepseek", "https://api.deepseek.com/v1/chat/completions");
        DEFAULT_API_URLS.put("openai", "https://api.openai.com/v1/chat/completions");
        DEFAULT_API_URLS.put("siliconflow", "https://api.siliconflow.cn/v1/chat/completions");
        DEFAULT_API_URLS.put("zhipu", "https://open.bigmodel.cn/api/paas/v4/chat/completions");

        DEFAULT_MODELS.put("qwen", "qwen-plus");
        DEFAULT_MODELS.put("deepseek", "deepseek-chat");
        DEFAULT_MODELS.put("openai", "gpt-3.5-turbo");
        DEFAULT_MODELS.put("siliconflow", "Qwen/Qwen2.5-7B-Instruct");
        DEFAULT_MODELS.put("zhipu", "glm-4-flash");
    }

    @Override
    public List<AiConfig> listAll() {
        return aiConfigMapper.selectList(new LambdaQueryWrapper<>());
    }

    @Override
    public AiConfig getDefaultConfig() {
        return aiConfigMapper.selectOne(new LambdaQueryWrapper<AiConfig>()
                .eq(AiConfig::getIsDefault, 1)
                .eq(AiConfig::getStatus, 1));
    }

    @Override
    public AiConfig getByProvider(String provider) {
        return aiConfigMapper.selectOne(new LambdaQueryWrapper<AiConfig>()
                .eq(AiConfig::getProvider, provider));
    }

    @Override
    public boolean save(AiConfig config) {
        if (config.getIsDefault() != null && config.getIsDefault() == 1) {
            clearDefaultFlag();
        }
        return aiConfigMapper.insert(config) > 0;
    }

    @Override
    public boolean update(AiConfig config) {
        if (config.getIsDefault() != null && config.getIsDefault() == 1) {
            clearDefaultFlag();
        }
        return aiConfigMapper.updateById(config) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        // 1. 删除AI配置记录
        boolean deleted = aiConfigMapper.deleteById(id) > 0;
        
        if (deleted) {
            // 2. 执行ID重排，保持ID连续
            IdReorganizer.reorganizeIds(
                aiConfigMapper,
                AiConfig.class,
                "ai_config",
                id
            );
            
            log.info("[删除AI配置] 删除完成并执行ID重排 - aiConfigId={}", id);
        }
        
        return deleted;
    }

    @Override
    public boolean setDefault(Long id) {
        clearDefaultFlag();
        AiConfig config = new AiConfig();
        config.setId(id);
        config.setIsDefault(1);
        return aiConfigMapper.updateById(config) > 0;
    }

    private void clearDefaultFlag() {
        List<AiConfig> defaults = aiConfigMapper.selectList(new LambdaQueryWrapper<AiConfig>()
                .eq(AiConfig::getIsDefault, 1));
        for (AiConfig config : defaults) {
            config.setIsDefault(0);
            aiConfigMapper.updateById(config);
        }
    }

    @Override
    public String callAi(String originalText, int maxLength, String style) {
        AiConfig config = getDefaultConfig();
        if (config == null) {
            log.error("AI服务未配置，请先在管理后台配置AI服务");
            throw new RuntimeException("请先配置AI服务");
        }

        String apiUrl = config.getApiUrl() != null && !config.getApiUrl().isEmpty()
                ? config.getApiUrl()
                : DEFAULT_API_URLS.getOrDefault(config.getProvider(), DEFAULT_API_URLS.get("qwen"));

        String model = config.getModel() != null && !config.getModel().isEmpty()
                ? config.getModel()
                : DEFAULT_MODELS.getOrDefault(config.getProvider(), DEFAULT_MODELS.get("qwen"));

        String prompt = buildPrompt(originalText, maxLength, style);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        requestBody.put("messages", new Object[]{message});

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + config.getApiKey());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        log.info("开始调用AI服务: provider={}, model={}, apiUrl={}", config.getProvider(), model, apiUrl);
        long startTime = System.currentTimeMillis();

        try {
            ResponseEntity<Map> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, Map.class);
            long costTime = System.currentTimeMillis() - startTime;
            log.info("AI服务调用成功: provider={}, model={}, 耗时={}ms", config.getProvider(), model, costTime);

            Map<String, Object> body = response.getBody();
            if (body != null && body.containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> msg = (Map<String, Object>) choice.get("message");
                    String content = (String) msg.get("content");
                    log.info("AI返回内容长度: {} 字符", content != null ? content.length() : 0);
                    return content;
                }
            }
            log.error("AI返回格式异常: {}", body);
            throw new RuntimeException("AI返回格式异常");
        } catch (RestClientException e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("AI服务调用失败: provider={}, model={}, apiUrl={}, 耗时={}ms, 错误={}",
                    config.getProvider(), model, apiUrl, costTime, e.getMessage(), e);

            if (e.getMessage() != null && e.getMessage().contains("401")) {
                throw new RuntimeException("AI服务认证失败，请检查API密钥是否正确");
            } else if (e.getMessage() != null && e.getMessage().contains("429")) {
                throw new RuntimeException("AI服务请求过于频繁，请稍后重试");
            } else if (e.getMessage() != null && (e.getMessage().contains("timeout") || e.getMessage().contains("Timeout"))) {
                throw new RuntimeException("AI服务响应超时，请稍后重试");
            } else {
                throw new RuntimeException("AI服务调用失败: " + e.getMessage());
            }
        } catch (Exception e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("AI服务未知异常: provider={}, model={}, 耗时={}ms", config.getProvider(), model, costTime, e);
            throw new RuntimeException("AI服务异常: " + e.getMessage());
        }
    }

    private String buildPrompt(String originalText, int maxLength, String style) {
        if ("智能助手".equals(style) || "智能问答".equals(style) || "对话".equals(style)) {
            return String.format(
                    "你是一位专业、友善的智能小助手，服务于小说阅读平台。用户会向你提问各种问题，包括：\n" +
                    "1. 网站功能使用问题\n" +
                    "2. 小说内容相关问题\n" +
                    "3. 账号问题\n" +
                    "4. 网站数据分析相关问题\n" +
                    "5. 其他各类问题\n\n" +
                    "请根据用户的具体问题，给出准确、有帮助的回答。回答要简洁明了，直接回答用户的问题，不要过度扩写或偏离主题。如果问题涉及数据分析，请基于提供的数据进行合理分析。\n\n" +
                    "用户问题：\n%s\n\n" +
                    "请直接回答：",
                    originalText
            );
        }
        return String.format(
                "你是一位专业的网络小说作家，擅长%s风格的小说创作。\n\n" +
                "请对下面的文本进行扩写，要求：\n" +
                "1. 扩写后的内容约%d字\n" +
                "2. 保持原文的核心情节和人物\n" +
                "3. 适当添加环境描写、人物心理、对话等细节\n" +
                "4. 语言流畅，符合网络小说的阅读习惯\n\n" +
                "原文：\n%s\n\n" +
                "扩写内容：",
                style, maxLength, originalText
        );
    }
}
