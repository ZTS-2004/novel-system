package com.novel.controller;

import com.novel.entity.AiConfig;
import com.novel.entity.Novel;
import com.novel.mapper.NovelMapper;
import com.novel.service.AiChatService;
import com.novel.service.AiConfigService;
import com.novel.service.CustomerService;
import com.novel.common.Result;
import com.novel.dto.AgentTakeoverDTO;
import com.novel.dto.SatisfactionDTO;
import com.novel.vo.AgentVO;
import com.novel.vo.ChatAskVO;
import com.novel.vo.ConversationVO;
import com.novel.vo.ServiceQualityVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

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

    @Autowired
    private CustomerService customerService;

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
            String context = (String) params.get("context");
            if (context == null || context.trim().isEmpty()) {
                return Result.error("前文内容不能为空");
            }
            String prompt = (String) params.get("prompt");
            Integer length = params.get("length") != null ? ((Number) params.get("length")).intValue() : 1000;

            String result = aiConfigService.callAi(context, length, prompt != null ? prompt : "小说续写");
            return Result.success(result);
        } catch (Exception e) {
            log.error("AI 扩写服务调用失败", e);
            return Result.error("AI 服务暂时不可用，请稍后重试");
        }
    }

    /**
     * AI 润色文本
     */
    @PostMapping("/polish")
    public Result<Map<String, Object>> polishText(@RequestBody Map<String, Object> params) {
        try {
            if (params == null) {
                return Result.error("请求参数不能为空");
            }
            String originalText = (String) params.get("originalText");
            String polishType = (String) params.get("polishType");
            String style = (String) params.get("style");

            if (originalText == null || originalText.trim().isEmpty()) {
                return Result.error("原文内容不能为空");
            }

            Map<String, Object> result = new HashMap<>();
            String polishedText = aiConfigService.callAi(
                originalText,
                1000,
                buildPolishPrompt(polishType, style, originalText)
            );
            result.put("originalText", originalText);
            result.put("polishedText", polishedText);
            result.put("polishType", polishType);
            result.put("style", style);

            return Result.success(result);
        } catch (Exception e) {
            log.error("AI 润色服务调用失败", e);
            return Result.error("AI 润色服务暂时不可用，请稍后重试");
        }
    }

    /**
     * AI 起名
     */
    @PostMapping("/naming")
    public Result<Map<String, Object>> generateNames(@RequestBody Map<String, Object> params) {
        try {
            if (params == null) {
                return Result.error("请求参数不能为空");
            }
            String nameType = (String) params.get("nameType");
            String description = (String) params.get("description");
            Integer count = params.get("count") != null ? ((Number) params.get("count")).intValue() : 5;

            if (nameType == null || nameType.trim().isEmpty()) {
                return Result.error("起名类型不能为空");
            }

            Map<String, Object> result = new HashMap<>();
            String namesText = aiConfigService.callAi(
                description != null ? description : "",
                800,
                buildNamingPrompt(nameType, description, count)
            );

            // 解析 AI 返回的名字列表（假设每行一个名字）
            String[] namesArray = namesText.split("\n");
            java.util.List<String> names = new java.util.ArrayList<>();
            for (String name : namesArray) {
                String trimmed = name.trim();
                if (!trimmed.isEmpty()) {
                    names.add(trimmed);
                }
            }

            result.put("nameType", nameType);
            result.put("description", description);
            result.put("names", names);
            result.put("count", names.size());

            return Result.success(result);
        } catch (Exception e) {
            log.error("AI 起名服务调用失败", e);
            return Result.error("AI 起名服务暂时不可用，请稍后重试");
        }
    }

    /**
     * AI 评价
     */
    @PostMapping("/evaluate")
    public Result<Map<String, Object>> evaluateText(@RequestBody Map<String, Object> params) {
        try {
            if (params == null) {
                return Result.error("请求参数不能为空");
            }
            String text = (String) params.get("text");

            if (text == null || text.trim().isEmpty()) {
                return Result.error("评价内容不能为空");
            }

            Map<String, Object> result = new HashMap<>();
            String evaluationText = aiConfigService.callAi(
                text,
                1500,
                buildEvaluatePrompt(text)
            );

            result.put("text", text);
            result.put("evaluation", evaluationText);
            result.put("evaluationText", evaluationText);

            // 解析评分（从 AI 返回的文本中提取）
            Map<String, Object> scores = parseScores(evaluationText);
            result.put("scores", scores);

            return Result.success(result);
        } catch (Exception e) {
            log.error("AI 评价服务调用失败", e);
            return Result.error("AI 评价服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 构建润色 Prompt
     */
    private String buildPolishPrompt(String polishType, String style, String originalText) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的小说编辑，请对以下文本进行");

        if ("polish".equals(polishType)) {
            prompt.append("润色优化");
        } else if ("grammar".equals(polishType)) {
            prompt.append("语法纠错");
        } else if ("simplify".equals(polishType)) {
            prompt.append("精简表达");
        } else if ("enhance".equals(polishType)) {
            prompt.append("增强描写");
        } else {
            prompt.append("润色优化");
        }

        if (style != null && !style.isEmpty()) {
            prompt.append("，风格要求：").append(style);
        }

        prompt.append("。\n\n原文：\n").append(originalText);
        prompt.append("\n\n请直接输出润色后的文本，不要解释。");

        return prompt.toString();
    }

    /**
     * 构建筑名 Prompt
     */
    private String buildNamingPrompt(String nameType, String description, Integer count) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的小说创作者，请为小说生成");
        prompt.append(count != null ? count : 5).append("个");

        if ("character".equals(nameType)) {
            prompt.append("角色名字");
        } else if ("place".equals(nameType)) {
            prompt.append("地名");
        } else if ("skill".equals(nameType)) {
            prompt.append("功法/技能名字");
        } else if ("sect".equals(nameType)) {
            prompt.append("宗门/门派名字");
        } else if ("weapon".equals(nameType)) {
            prompt.append("武器/法宝名字");
        } else {
            prompt.append("名字");
        }

        if (description != null && !description.isEmpty()) {
            prompt.append("，描述：").append(description);
        }

        prompt.append("。\n要求：\n");
        prompt.append("1. 符合玄幻/仙侠小说风格\n");
        prompt.append("2. 有特色且易记\n");
        prompt.append("3. 每个名字独占一行\n");
        prompt.append("\n请直接输出名字列表，不要编号和解释。");

        return prompt.toString();
    }

    /**
     * 构建评价 Prompt
     */
    private String buildEvaluatePrompt(String text) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的文学评论家，请对以下小说片段进行全面评价：\n\n");
        prompt.append(text);
        prompt.append("\n\n请从以下维度进行评价（每个维度满分 10 分）：\n");
        prompt.append("1. 剧情设计\n");
        prompt.append("2. 人物塑造\n");
        prompt.append("3. 文笔表达\n");
        prompt.append("4. 创意新颖\n");
        prompt.append("5. 节奏把控\n\n");
        prompt.append("评分格式：剧情：X 分\n");
        prompt.append("最后给出总体评价和改进建议。\n");

        return prompt.toString();
    }

    /**
     * 从评价文本中解析评分
     */
    private Map<String, Object> parseScores(String evaluationText) {
        Map<String, Object> scores = new HashMap<>();
        try {
            // 简单解析，实际可以更复杂
            if (evaluationText.contains("剧情")) {
                scores.put("plot", extractScore(evaluationText, "剧情"));
            }
            if (evaluationText.contains("人物")) {
                scores.put("character", extractScore(evaluationText, "人物"));
            }
            if (evaluationText.contains("文笔")) {
                scores.put("writing", extractScore(evaluationText, "文笔"));
            }
            if (evaluationText.contains("创意")) {
                scores.put("creativity", extractScore(evaluationText, "创意"));
            }
            if (evaluationText.contains("节奏")) {
                scores.put("pacing", extractScore(evaluationText, "节奏"));
            }
        } catch (Exception e) {
            log.warn("解析评分失败", e);
        }
        return scores;
    }

    /**
     * 从文本中提取某个维度的分数
     */
    private Integer extractScore(String text, String dimension) {
        try {
            int index = text.indexOf(dimension);
            if (index != -1) {
                String subText = text.substring(index, Math.min(index + 20, text.length()));
                int colonIndex = subText.indexOf(":");
                if (colonIndex != -1) {
                    String numStr = subText.substring(colonIndex + 1).trim();
                    numStr = numStr.replaceAll("[^0-9]", "");
                    if (!numStr.isEmpty()) {
                        return Integer.parseInt(numStr);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("提取分数失败：{}", dimension, e);
        }
        return null;
    }

    @PostMapping("/chat")
    public Result<ChatAskVO> chat(@RequestBody java.util.Map<String, Object> params) {
        try {
            String message = (String) params.get("message");
            if (message == null || message.trim().isEmpty()) {
                return Result.error("消息内容不能为空");
            }
            String sessionId = (String) params.get("sessionId");
            ChatAskVO result = aiChatService.ask(message.trim(), sessionId);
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

    @GetMapping("/agents")
    public Result<Page<AgentVO>> getAgentList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(customerService.getAgentList(page, size, status));
    }

    @GetMapping("/agents/{id}")
    public Result<AgentVO> getAgentDetail(@PathVariable Long id) {
        return Result.success(customerService.getAgentDetail(id));
    }

    @PatchMapping("/agents/{id}/status")
    public Result<Boolean> updateAgentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) return Result.badRequest("状态参数不能为空");
        return Result.success(customerService.updateAgentStatus(id, status));
    }

    @PostMapping("/agents/{agentId}/takeover")
    public Result<Boolean> agentTakeover(
            @PathVariable Long agentId,
            @RequestBody AgentTakeoverDTO dto) {
        return Result.success(customerService.agentTakeover(agentId, dto));
    }

    @PostMapping("/agents/{agentId}/send")
    public Result<Boolean> agentSendMessage(
            @PathVariable Long agentId,
            @RequestBody Map<String, String> body) {
        String sessionId = body.get("sessionId");
        String content = body.get("content");
        if (sessionId == null || content == null) return Result.badRequest("参数不完整");
        return Result.success(customerService.agentSendMessage(agentId, sessionId, content));
    }

    @GetMapping("/agents/{agentId}/conversations")
    public Result<Page<ConversationVO>> getAgentConversations(
            @PathVariable Long agentId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(customerService.getAgentConversations(agentId, page, size, status));
    }

    @PostMapping("/conversations/{sessionId}/satisfaction")
    public Result<Boolean> submitSatisfaction(
            @RequestAttribute("userId") Long userId,
            @PathVariable String sessionId,
            @RequestBody SatisfactionDTO dto) {
        return Result.success(customerService.submitSatisfaction(sessionId, userId, dto));
    }

    @GetMapping("/service-quality")
    public Result<ServiceQualityVO> getServiceQuality(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(customerService.getServiceQuality(startDate, endDate));
    }
}
