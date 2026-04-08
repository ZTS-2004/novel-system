package com.novel.controller;

import com.novel.entity.AiConfig;
import com.novel.entity.Novel;
import com.novel.mapper.NovelMapper;
import com.novel.service.AiChatService;
import com.novel.service.AiConfigService;
import com.novel.common.Result;
import com.novel.vo.ChatAskVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

@RestController
@RequestMapping("/ai")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);

    @Autowired
    private AiConfigService aiConfigService;

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private NovelMapper novelMapper;

    @GetMapping("/config")
    public Result<List<AiConfig>> listConfigs() {
        return Result.success(aiConfigService.listAll());
    }

    @GetMapping("/config/default")
    public Result<AiConfig> getDefaultConfig() {
        AiConfig config = aiConfigService.getDefaultConfig();
        if (config != null) {
            config.setApiKey("******");
        }
        return Result.success(config);
    }

    @PostMapping("/config")
    public Result<Boolean> saveConfig(@RequestBody AiConfig config) {
        return Result.success(aiConfigService.save(config));
    }

    @PutMapping("/config")
    public Result<Boolean> updateConfig(@RequestBody AiConfig config) {
        return Result.success(aiConfigService.update(config));
    }

    @DeleteMapping("/config/{id}")
    public Result<Boolean> deleteConfig(@PathVariable Long id) {
        return Result.success(aiConfigService.delete(id));
    }

    @PostMapping("/config/default/{id}")
    public Result<Boolean> setDefault(@PathVariable Long id) {
        return Result.success(aiConfigService.setDefault(id));
    }

    @PostMapping("/expand")
    public Result<String> expand(@RequestBody(required = false) java.util.Map<String, Object> params) {
        try {
            if (params == null) {
                return Result.error("请求参数不能为空");
            }
            String originalText = (String) params.get("originalText");
            if (originalText == null || originalText.trim().isEmpty()) {
                return Result.error("原文内容不能为空");
            }
            Integer maxLength = params.get("maxLength") != null ? (Integer) params.get("maxLength") : 500;
            String style = params.get("style") != null ? (String) params.get("style") : "小说";

            String result = aiConfigService.callAi(originalText, maxLength, style);
            return Result.success(result);
        } catch (Exception e) {
            log.error("AI扩写服务调用失败", e);
            return Result.error("AI服务暂时不可用，请稍后重试");
        }
    }

    @PostMapping("/chat")
    public Result<ChatAskVO> chat(@RequestBody java.util.Map<String, Object> params) {
        try {
            String question = (String) params.get("question");
            if (question == null || question.trim().isEmpty()) {
                return Result.error("问题不能为空");
            }
            ChatAskVO result = aiChatService.ask(question.trim());
            return Result.success(result);
        } catch (Exception e) {
            log.error("AI对话服务调用失败", e);
            return Result.error("AI对话服务暂时不可用，请稍后重试");
        }
    }

    @GetMapping("/debug/novels")
    public Result<Map<String, Object>> debugNovels(@RequestParam(required = false) String category) {
        Map<String, Object> result = new HashMap<>();
        try {
            LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Novel::getStatus, 1);
            if (category != null && !category.isEmpty()) {
                wrapper.eq(Novel::getCategory, category);
                result.put("queryCategory", category);
            }
            wrapper.orderByDesc(Novel::getReadCount);
            wrapper.last("LIMIT 20");

            List<Novel> novels = novelMapper.selectList(wrapper);

            result.put("count", novels != null ? novels.size() : 0);
            result.put("novels", novels);
            result.put("success", true);
        } catch (Exception e) {
            log.error("调试接口查询小说列表失败", e);
            result.put("success", false);
            result.put("error", "查询失败");
        }
        return Result.success(result);
    }
}
