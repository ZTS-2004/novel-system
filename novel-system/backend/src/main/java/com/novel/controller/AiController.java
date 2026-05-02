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
            String context = (String) params.get("originalText");
            if (context == null || context.trim().isEmpty()) {
                context = (String) params.get("context");
            }
            if (context == null || context.trim().isEmpty()) {
                return Result.error("前文内容不能为空");
            }
            String prompt = (String) params.get("prompt");
            String style = (String) params.get("style");
            Integer length = params.get("length") != null ? ((Number) params.get("length")).intValue() : 1000;
            if (params.get("maxLength") != null) {
                length = ((Number) params.get("maxLength")).intValue();
            }

            if (prompt == null || prompt.isEmpty()) {
                prompt = style != null && !style.isEmpty() ? style + "小说续写" : "小说续写";
            }

            String expandPrompt = buildExpandPrompt(context, length, prompt);
            String result = aiConfigService.callAi(context, length, expandPrompt);
            return Result.success(result);
        } catch (Exception e) {
            log.error("AI 扩写服务调用失败", e);
            return Result.error("AI 服务暂时不可用，请稍后重试");
        }
    }

    /**
     * 构建扩写 Prompt
     */
    private String buildExpandPrompt(String context, Integer length, String userPrompt) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("你是一位资深玄幻小说作家，擅长情节构思和场景描写。\n\n");
        
        prompt.append("【任务要求】\n");
        prompt.append("根据提供的前文内容，继续创作后续情节，让故事自然延伸发展。\n\n");
        
        prompt.append("【扩写原则】\n");
        prompt.append("1. 连贯性：保持人物性格、故事线索、世界观设定一致\n");
        prompt.append("2. 合理性：情节发展符合逻辑，不突兀跳跃\n");
        prompt.append("3. 吸引力：设置悬念、冲突或转折，吸引读者继续阅读\n");
        prompt.append("4. 细节丰富：增加环境描写、心理活动、对话互动等\n");
        prompt.append("5. 节奏把控：张弛有度，避免平铺直叙\n\n");
        
        prompt.append("【创作技巧】\n");
        prompt.append("- 运用五感描写增强代入感（视觉、听觉、嗅觉、触觉、味觉）\n");
        prompt.append("- 通过对话推进剧情或展现人物性格\n");
        prompt.append("- 适当运用伏笔和暗示\n");
        prompt.append("- 注意场景转换的自然过渡\n");
        prompt.append("- 保持叙述视角一致（第一人称/第三人称）\n\n");
        
        if (userPrompt != null && !userPrompt.isEmpty() && !"小说续写".equals(userPrompt)) {
            prompt.append("【特别要求】\n");
            prompt.append(userPrompt).append("\n\n");
        }
        
        prompt.append("【输出要求】\n");
        prompt.append("1. 字数要求：约 ").append(length).append(" 字（允许±10% 浮动）\n");
        prompt.append("2. 直接输出续写内容，不要解释说明\n");
        prompt.append("3. 保持与前文相同的文风和叙述方式\n");
        prompt.append("4. 段落分明，便于阅读\n");
        prompt.append("5. 如有对话，使用规范的对话格式\n\n");
        
        prompt.append("【前文内容】\n");
        prompt.append("━━━━━━━━━━━━━━━━━━━━━━━━\n");
        prompt.append(context);
        prompt.append("\n━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        
        prompt.append("请开始续写：\n");

        return prompt.toString();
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
        
        prompt.append("你是一位资深玄幻小说编辑，拥有 10 年编辑经验，擅长文字打磨和文学创作。\n\n");
        prompt.append("【任务要求】\n");
        
        if ("polish".equals(polishType)) {
            prompt.append("润色优化：提升文字质感，优化句式结构，增强文学性和可读性\n");
            prompt.append("- 保持原意不变，但让表达更流畅自然\n");
            prompt.append("- 替换平淡词汇为更精准生动的词语\n");
            prompt.append("- 调整句式节奏，避免单调重复\n");
            prompt.append("- 适当运用修辞手法（比喻、拟人、排比等）增强表现力\n");
        } else if ("grammar".equals(polishType)) {
            prompt.append("语法纠错：找出并修正所有语法错误、用词不当、标点错误\n");
            prompt.append("- 修正病句、错别字、标点符号错误\n");
            prompt.append("- 确保主谓宾搭配合理\n");
            prompt.append("- 检查时态、语态一致性\n");
            prompt.append("- 避免语义重复和逻辑矛盾\n");
        } else if ("simplify".equals(polishType)) {
            prompt.append("精简表达：去除冗余，让文字更简洁有力\n");
            prompt.append("- 删除不必要的修饰词和填充词\n");
            prompt.append("- 合并重复表达的意思\n");
            prompt.append("- 用更少的字表达相同的意思\n");
            prompt.append("- 保持信息完整性，不丢失关键内容\n");
        } else if ("enhance".equals(polishType)) {
            prompt.append("增强描写：丰富细节，增强画面感和代入感\n");
            prompt.append("- 增加感官描写（视觉、听觉、嗅觉、触觉、味觉）\n");
            prompt.append("- 细化动作描写，让场景更生动\n");
            prompt.append("- 添加环境烘托，营造氛围\n");
            prompt.append("- 运用细节刻画人物心理和情感\n");
        } else {
            prompt.append("润色优化：全面提升文字质量\n");
        }

        if (style != null && !style.isEmpty()) {
            prompt.append("\n【风格要求】").append(style).append("\n");
            if ("古风".equals(style)) {
                prompt.append("- 使用文言词汇和古雅表达\n");
                prompt.append("- 注重韵律和节奏感\n");
                prompt.append("- 体现传统文化底蕴\n");
            } else if ("现代".equals(style)) {
                prompt.append("- 使用现代口语化表达\n");
                prompt.append("- 贴近当代读者阅读习惯\n");
                prompt.append("- 简洁明快，不矫揉造作\n");
            } else if ("简洁".equals(style)) {
                prompt.append("- 文字精炼，不拖泥带水\n");
                prompt.append("- 直击要点，不拐弯抹角\n");
            }
        }

        prompt.append("\n【原文内容】\n");
        prompt.append("━━━━━━━━━━━━━━━━━━━━\n");
        prompt.append(originalText);
        prompt.append("\n━━━━━━━━━━━━━━━━━━━━\n\n");
        prompt.append("【输出要求】\n");
        prompt.append("1. 直接输出润色后的完整文本\n");
        prompt.append("2. 保持段落结构不变\n");
        prompt.append("3. 不需要解释修改理由\n");
        prompt.append("4. 字数控制在原文的 80%-120% 之间\n");

        return prompt.toString();
    }

    /**
     * 构建筑名 Prompt
     */
    private String buildNamingPrompt(String nameType, String description, Integer count) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("你是一位精通古典文学和玄幻文化的命名大师，擅长创造富有诗意和文化底蕴的名字。\n\n");
        prompt.append("【命名类型】\n");
        
        if ("character".equals(nameType)) {
            prompt.append("角色名字（人名）\n");
            prompt.append("- 符合角色身份、性格、命运特征\n");
            prompt.append("- 可借鉴古诗词、典故、成语\n");
            prompt.append("- 考虑姓氏搭配，音韵和谐\n");
            prompt.append("- 男女角色名字风格区分明显\n");
        } else if ("place".equals(nameType)) {
            prompt.append("地名（城池、山脉、河流、秘境等）\n");
            prompt.append("- 体现地理特征和文化底蕴\n");
            prompt.append("- 可融入神话传说或历史典故\n");
            prompt.append("- 营造意境和画面感\n");
            prompt.append("- 符合玄幻世界观设定\n");
        } else if ("skill".equals(nameType)) {
            prompt.append("功法/技能名字\n");
            prompt.append("- 体现功法特点和威力\n");
            prompt.append("- 可引用天地自然、阴阳五行等概念\n");
            prompt.append("- 名称要有气势和震慑力\n");
            prompt.append("- 分为攻击、防御、辅助等类型\n");
        } else if ("sect".equals(nameType)) {
            prompt.append("宗门/门派名字\n");
            prompt.append("- 体现宗门理念和特色\n");
            prompt.append("- 可融入自然意象或哲学思想\n");
            prompt.append("- 名称大气磅礴，有底蕴\n");
            prompt.append("- 区分正派、反派、中立势力\n");
        } else if ("weapon".equals(nameType)) {
            prompt.append("武器/法宝名字\n");
            prompt.append("- 体现武器属性和威能\n");
            prompt.append("- 可融入神话元素或自然力量\n");
            prompt.append("- 名称独特且富有想象力\n");
            prompt.append("- 区分品阶（凡器、灵器、仙器等）\n");
        } else {
            prompt.append("创意名字\n");
            prompt.append("- 富有创意和文化内涵\n");
            prompt.append("- 符合玄幻仙侠风格\n");
        }

        prompt.append("\n【生成数量】");
        prompt.append(count != null ? count : 5).append(" 个\n");

        if (description != null && !description.isEmpty()) {
            prompt.append("\n【具体要求】\n");
            prompt.append(description).append("\n");
        }

        prompt.append("\n【命名原则】\n");
        prompt.append("1. 文化底蕴：借鉴《诗经》《楚辞》《道德经》等古典文献\n");
        prompt.append("2. 音韵美感：平仄搭配，朗朗上口，避免拗口\n");
        prompt.append("3. 意境深远：富有画面感和想象力\n");
        prompt.append("4. 独特性：避免烂大街的名字\n");
        prompt.append("5. 系统性：同一系列名字风格统一\n");

        prompt.append("\n【输出格式】\n");
        prompt.append("每个名字独占一行，格式：【名字】+ 简短寓意解释（10 字以内）\n");
        prompt.append("例如：【萧逸尘】超脱世俗，飘逸出尘\n");
        prompt.append("\n直接输出名字列表，不要编号和多余说明。\n");

        return prompt.toString();
    }

    /**
     * 构建评价 Prompt
     */
    private String buildEvaluatePrompt(String text) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("你是一位资深文学评论家，拥有深厚的文学理论功底和丰富的小说鉴赏经验。\n");
        prompt.append("请对以下小说片段进行专业、全面、深入的评价分析。\n\n");
        
        prompt.append("【待评价文本】\n");
        prompt.append("━━━━━━━━━━━━━━━━━━━━━━━━\n");
        prompt.append(text);
        prompt.append("\n━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        
        prompt.append("【评价维度】（每个维度满分 10 分）\n\n");
        
        prompt.append("一、剧情设计（权重 25%）\n");
        prompt.append("- 情节是否紧凑合理，有无逻辑漏洞\n");
        prompt.append("- 冲突设置是否巧妙，张力是否足够\n");
        prompt.append("- 伏笔铺设是否自然，悬念设置是否吸引人\n");
        prompt.append("- 节奏把控是否得当，有无拖沓或仓促\n\n");
        
        prompt.append("二、人物塑造（权重 25%）\n");
        prompt.append("- 人物性格是否鲜明立体\n");
        prompt.append("- 行为动机是否合理可信\n");
        prompt.append("- 人物成长弧线是否清晰\n");
        prompt.append("- 对话是否符合人物身份和性格\n\n");
        
        prompt.append("三、文笔表达（权重 20%）\n");
        prompt.append("- 语言是否流畅优美\n");
        prompt.append("- 描写是否生动形象\n");
        prompt.append("- 修辞手法运用是否恰当\n");
        prompt.append("- 有无语法错误或表达不当\n\n");
        
        prompt.append("四、创意新颖（权重 15%）\n");
        prompt.append("- 设定是否有新意\n");
        prompt.append("- 情节发展是否出人意料\n");
        prompt.append("- 有无套路化、同质化问题\n\n");
        
        prompt.append("五、节奏把控（权重 15%）\n");
        prompt.append("- 叙事节奏是否合理\n");
        prompt.append("- 详略是否得当\n");
        prompt.append("- 高潮铺垫是否充分\n\n");
        
        prompt.append("【输出格式】\n");
        prompt.append("━━━━━━━━━━━━━━━━━━━━━━━━\n");
        prompt.append("【综合评分】X.X/10 分\n\n");
        prompt.append("【分项评分】\n");
        prompt.append("剧情设计：X/10\n");
        prompt.append("人物塑造：X/10\n");
        prompt.append("文笔表达：X/10\n");
        prompt.append("创意新颖：X/10\n");
        prompt.append("节奏把控：X/10\n\n");
        
        prompt.append("【亮点分析】\n");
        prompt.append("（列出 2-3 个突出优点，每条 50 字以内）\n\n");
        
        prompt.append("【不足之处】\n");
        prompt.append("（指出 2-3 个主要问题，每条 50 字以内）\n\n");
        
        prompt.append("【改进建议】\n");
        prompt.append("（给出 3-5 条具体可行的修改建议）\n\n");
        
        prompt.append("【总体评价】\n");
        prompt.append("（200 字左右的综合评价，包括文学价值、商业潜力、目标读者群体等）\n");
        prompt.append("━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        
        prompt.append("请严格按照以上格式输出评价结果，保持专业、客观、建设性的态度。\n");

        return prompt.toString();
    }

    /**
     * 从评价文本中解析评分
     */
    private Map<String, Object> parseScores(String evaluationText) {
        Map<String, Object> scores = new HashMap<>();
        try {
            // 解析综合评分
            if (evaluationText.contains("【综合评分】")) {
                scores.put("overall", extractScore(evaluationText, "【综合评分】"));
            }
            
            // 解析各维度评分
            if (evaluationText.contains("剧情设计：")) {
                scores.put("plot", extractScore(evaluationText, "剧情设计："));
            }
            if (evaluationText.contains("人物塑造：")) {
                scores.put("character", extractScore(evaluationText, "人物塑造："));
            }
            if (evaluationText.contains("文笔表达：")) {
                scores.put("writing", extractScore(evaluationText, "文笔表达："));
            }
            if (evaluationText.contains("创意新颖：")) {
                scores.put("creativity", extractScore(evaluationText, "创意新颖："));
            }
            if (evaluationText.contains("节奏把控：")) {
                scores.put("pacing", extractScore(evaluationText, "节奏把控："));
            }
        } catch (Exception e) {
            log.warn("解析评分失败", e);
        }
        return scores;
    }

    /**
     * 从文本中提取某个维度的分数
     */
    private Integer extractScore(String text, String keyword) {
        try {
            int index = text.indexOf(keyword);
            if (index != -1) {
                // 从关键词后面开始查找数字
                String subText = text.substring(index, Math.min(index + 30, text.length()));
                // 匹配数字（包括小数）
                java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d+(\\.\\d+)?)");
                java.util.regex.Matcher matcher = pattern.matcher(subText);
                if (matcher.find()) {
                    String numStr = matcher.group(1);
                    // 如果是小数，转换为 10 分制的整数
                    double num = Double.parseDouble(numStr);
                    return (int) Math.round(num);
                }
            }
        } catch (Exception e) {
            log.warn("提取分数失败：{}", keyword, e);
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
