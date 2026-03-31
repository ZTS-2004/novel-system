package com.novel.controller;

import com.novel.entity.AiConfig;
import com.novel.service.AiChatService;
import com.novel.service.AiConfigService;
import com.novel.common.Result;
import com.novel.vo.ChatAskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Autowired
    private AiConfigService aiConfigService;

    @Autowired
    private AiChatService aiChatService;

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
            String originalText = (String) params.get("originalText");
            Integer maxLength = params.get("maxLength") != null ? (Integer) params.get("maxLength") : 500;
            String style = params.get("style") != null ? (String) params.get("style") : "小说";

            String result = aiConfigService.callAi(originalText, maxLength, style);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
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
            return Result.error("处理失败: " + e.getMessage());
        }
    }
}
