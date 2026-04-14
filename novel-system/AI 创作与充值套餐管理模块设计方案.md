# AI 创作与充值套餐管理模块设计方案

## 设计日期
2026-04-14

## 设计目标
1. 完善 AI 创作功能前端入口，实现 AI 辅助创作全流程
2. 实现充值套餐管理后台，支持套餐配置与运营
3. 确保代码符合现有项目架构和规范
4. 提供高可用、可扩展的技术实现

---

## 第一部分：AI 创作功能模块设计

### 一、需求分析

#### 1.1 功能需求

基于系统功能架构图，AI 创作功能包括：

| 功能点 | 需求描述 | 使用场景 | 优先级 |
|--------|----------|----------|--------|
| AI 辅助创作 | 根据大纲生成章节内容 | 作者创建章节时快速生成初稿 | P0 |
| AI 润色 | 优化已有章节内容 | 作者对已写内容进行润色优化 | P0 |
| AI 起名 | 生成角色名、地名、功法名 | 创作初期设定人物、场景 | P1 |
| AI 评价 | 获取 AI 对作品的评价和建议 | 章节完成后获取改进建议 | P1 |

#### 1.2 用户需求分析

**目标用户：** 作者端用户

**核心场景：**
1. 作者创建新章节时，输入大纲，AI 生成完整章节内容
2. 作者写完章节后，使用 AI 润色优化文笔
3. 创作新小说时，使用 AI 生成角色名、地名等设定
4. 章节完成后，获取 AI 评价和改进建议

**用户体验要求：**
- 操作简单，一键调用
- 响应快速，3-5 秒内返回结果
- 结果可预览、可编辑、可应用
- 支持多次生成，直到满意

#### 1.3 技术现状

**后端现状：**
- ✅ `AiController` 已有 `expand()` 接口（AI 扩写）
- ✅ `AiController` 已有 `chat()` 接口（AI 对话）
- ✅ `AiService` 和 `AiChatService` 已实现
- ✅ `AiConfig` 配置表已存在
- ❌ 缺少专门的 AI 创作接口（起名、评价等）

**前端现状：**
- ✅ `AuthorCenter.vue` 已有"AI 写作"按钮（第 447 行）
- ✅ 已有 `aiWritingDialogVisible` 对话框
- ✅ 已有 `aiWritingForm` 表单（原文本、长度、风格）
- ✅ 已有 `handleAiExpand()` 方法调用
- ❌ AI 写作对话框功能不完整
- ❌ 缺少 AI 起名、AI 评价功能入口

---

### 二、技术方案设计

#### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                     前端（Vue3）                        │
│  ┌─────────────┐  ┌─────────────┐  ┌───────────────┐  │
│  │ 章节编辑页  │  │  AI 起名工具 │  │  AI 评价面板   │  │
│  │  AI 扩写/润色 │  │  角色/地名  │  │  改进建议     │  │
│  └─────────────┘  └─────────────┘  └───────────────┘  │
│              │              │                │          │
│              └──────────────┴────────────────┘          │
│                           │                              │
│              ┌────────────▼────────────┐                │
│              │   AI 创作统一入口组件    │                │
│              └─────────────────────────┘                │
└─────────────────────────────────────────────────────────┘
                           │
                           │ HTTP/RESTful
                           ▼
┌─────────────────────────────────────────────────────────┐
│                   后端（Spring Boot）                    │
│  ┌──────────────────────────────────────────────────┐  │
│  │           AiController（AI 创作控制器）            │  │
│  │  - /ai/expand（扩写）                            │  │
│  │  - /ai/polish（润色）                            │  │
│  │  - /ai/naming（起名）                            │  │
│  │  - /ai/evaluate（评价）                          │  │
│  └──────────────────────────────────────────────────┘  │
│                           │                              │
│              ┌────────────▼────────────┐                │
│              │   AiCreationService     │                │
│              │   （AI 创作服务层）       │                │
│              └────────────┬────────────┘                │
│                           │                              │
│              ┌────────────▼────────────┐                │
│              │   AiService / AiChat    │                │
│              │   （底层 AI 服务）         │                │
│              └─────────────────────────┘                │
└─────────────────────────────────────────────────────────┘
                           │
                           │ 调用
                           ▼
┌─────────────────────────────────────────────────────────┐
│                    AI 服务提供商                          │
│  ┌─────────────┐  ┌─────────────┐  ┌───────────────┐  │
│  │  OpenAI API │  │ 通义千问 API│  │  文心一言 API  │  │
│  └─────────────┘  └─────────────┘  └───────────────┘  │
└─────────────────────────────────────────────────────────┘
```

#### 2.2 接口设计

##### 2.2.1 AI 扩写接口（已有，需增强）

**接口：** `POST /api/ai/expand`

**请求参数：**
```json
{
  "originalText": "需要扩写的原文本，至少 10 个字",
  "maxLength": 1000,  // 扩写目标长度
  "style": "玄幻",    // 风格：玄幻/都市/穿越/科幻/仙侠/言情/悬疑/历史
  "context": "前文内容（可选）"  // 新增：用于上下文连贯
}
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "expandedText": "扩写后的完整内容",
    "wordCount": 1200,
    "processingTime": 3.5
  }
}
```

**实现位置：** 增强现有 `AiController.expand()` 方法

---

##### 2.2.2 AI 润色接口（新增）

**接口：** `POST /api/ai/polish`

**请求参数：**
```json
{
  "originalText": "需要润色的原文本",
  "polishType": "文笔优化",  // 文笔优化/语法纠错/精简表达/增强描写
  "style": "玄幻"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "polishedText": "润色后的文本",
    "modifications": [
      {
        "original": "原文片段",
        "modified": "修改后片段",
        "reason": "修改原因"
      }
    ],
    "wordCountBefore": 500,
    "wordCountAfter": 520
  }
}
```

**后端实现：**
```java
@PostMapping("/polish")
public Result<Map<String, Object>> polishText(
        @RequestBody Map<String, Object> params) {
    try {
        String originalText = (String) params.get("originalText");
        String polishType = (String) params.get("polishType");
        String style = (String) params.get("style");
        
        Map<String, Object> result = aiService.polishText(originalText, polishType, style);
        return Result.success(result);
    } catch (Exception e) {
        log.error("AI 润色服务调用失败", e);
        return Result.error("AI 润色服务暂时不可用，请稍后重试");
    }
}
```

---

##### 2.2.3 AI 起名接口（新增）

**接口：** `POST /api/ai/naming`

**请求参数：**
```json
{
  "nameType": "角色名",  // 角色名/地名/功法名/宗门名/武器名
  "gender": "男",        // 男/女（仅角色名需要）
  "style": "玄幻",       // 风格
  "surname": "张",       // 指定姓氏（可选）
  "count": 5            // 生成数量（1-10）
}
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "names": [
      {
        "name": "萧炎",
        "meaning": "火焰般热烈的男子",
        "pinyin": "Xiāo Yán"
      },
      {
        "name": "林动",
        "meaning": "如林木般生机勃勃",
        "pinyin": "Lín Dòng"
      }
    ],
    "count": 5
  }
}
```

**后端实现：**
```java
@PostMapping("/naming")
public Result<Map<String, Object>> generateNames(
        @RequestBody Map<String, Object> params) {
    try {
        String nameType = (String) params.get("nameType");
        String gender = (String) params.get("gender");
        String style = (String) params.get("style");
        String surname = (String) params.get("surname");
        Integer count = (Integer) params.get("count");
        
        Map<String, Object> result = aiService.generateNames(
            nameType, gender, style, surname, count != null ? count : 5);
        return Result.success(result);
    } catch (Exception e) {
        log.error("AI 起名服务调用失败", e);
        return Result.error("AI 起名服务暂时不可用，请稍后重试");
    }
}
```

---

##### 2.2.4 AI 评价接口（新增）

**接口：** `POST /api/ai/evaluate`

**请求参数：**
```json
{
  "content": "章节内容或小说简介",
  "evaluateType": "章节评价",  // 章节评价/整体评价
  "novelId": 123,            // 小说 ID（可选，用于获取上下文）
  "chapterId": 456           // 章节 ID（可选）
}
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "overallScore": 85,      // 总体评分（0-100）
    "scores": {
      "plot": 80,            // 剧情
      "character": 85,       // 人物塑造
      "writing": 88,         // 文笔
      "creativity": 90       // 创意
    },
    "strengths": [
      "剧情紧凑，悬念设置巧妙",
      "人物性格鲜明"
    ],
    "weaknesses": [
      "部分对话略显生硬",
      "场景描写可以更细腻"
    ],
    "suggestions": [
      "建议增加心理描写，让角色更立体",
      "可以适当放缓节奏，给读者喘息空间"
    ],
    "evaluationText": "完整的评价文本..."
  }
}
```

**后端实现：**
```java
@PostMapping("/evaluate")
public Result<Map<String, Object>> evaluateContent(
        @RequestBody Map<String, Object> params) {
    try {
        String content = (String) params.get("content");
        String evaluateType = (String) params.get("evaluateType");
        Long novelId = params.get("novelId") != null ? 
                       Long.valueOf(params.get("novelId").toString()) : null;
        Long chapterId = params.get("chapterId") != null ? 
                         Long.valueOf(params.get("chapterId").toString()) : null;
        
        Map<String, Object> result = aiService.evaluateContent(
            content, evaluateType, novelId, chapterId);
        return Result.success(result);
    } catch (Exception e) {
        log.error("AI 评价服务调用失败", e);
        return Result.error("AI 评价服务暂时不可用，请稍后重试");
    }
}
```

---

#### 2.3 Service 层设计

##### 2.3.1 新增 AiCreationService 接口

```java
package com.novel.service;

import java.util.List;
import java.util.Map;

/**
 * AI 创作服务接口
 * 整合 AI 扩写、润色、起名、评价等功能
 */
public interface AiCreationService {
    
    /**
     * AI 智能扩写
     * @param originalText 原文本
     * @param maxLength 目标长度
     * @param style 风格
     * @param context 上下文（可选）
     * @return 扩写结果
     */
    Map<String, Object> expandText(String originalText, int maxLength, 
                                   String style, String context);
    
    /**
     * AI 润色优化
     * @param originalText 原文本
     * @param polishType 润色类型
     * @param style 风格
     * @return 润色结果
     */
    Map<String, Object> polishText(String originalText, String polishType, 
                                   String style);
    
    /**
     * AI 起名
     * @param nameType 名称类型
     * @param gender 性别（可选）
     * @param style 风格
     * @param surname 姓氏（可选）
     * @param count 生成数量
     * @return 名称列表
     */
    Map<String, Object> generateNames(String nameType, String gender, 
                                      String style, String surname, int count);
    
    /**
     * AI 评价
     * @param content 内容
     * @param evaluateType 评价类型
     * @param novelId 小说 ID（可选）
     * @param chapterId 章节 ID（可选）
     * @return 评价结果
     */
    Map<String, Object> evaluateContent(String content, String evaluateType, 
                                        Long novelId, Long chapterId);
    
    /**
     * 检查 AI 服务是否可用
     * @return true 表示可用
     */
    boolean isServiceAvailable();
}
```

---

##### 2.3.2 AiCreationServiceImpl 实现

```java
package com.novel.service.impl;

import com.novel.service.AiCreationService;
import com.novel.service.AiService;
import com.novel.service.AiChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AiCreationServiceImpl implements AiCreationService {
    
    private static final Logger log = LoggerFactory.getLogger(AiCreationServiceImpl.class);
    
    @Autowired
    private AiService aiService;
    
    @Autowired
    private AiChatService aiChatService;
    
    @Override
    public Map<String, Object> expandText(String originalText, int maxLength, 
                                          String style, String context) {
        long startTime = System.currentTimeMillis();
        
        // 参数校验
        if (originalText == null || originalText.trim().length() < 10) {
            throw new IllegalArgumentException("原文本至少需要 10 个字符");
        }
        
        // 调用底层 AI 服务
        String expandedText = aiService.expandText(originalText, maxLength, style);
        
        // 如果有上下文，进行连贯性处理
        if (context != null && !context.trim().isEmpty()) {
            expandedText = ensureCoherence(context, expandedText);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("expandedText", expandedText);
        result.put("wordCount", expandedText.length());
        result.put("processingTime", (System.currentTimeMillis() - startTime) / 1000.0);
        
        log.info("AI 扩写完成：原文{}字，扩写后{}字，耗时{}秒", 
                originalText.length(), expandedText.length(), result.get("processingTime"));
        
        return result;
    }
    
    @Override
    public Map<String, Object> polishText(String originalText, String polishType, 
                                          String style) {
        long startTime = System.currentTimeMillis();
        
        if (originalText == null || originalText.trim().isEmpty()) {
            throw new IllegalArgumentException("原文本不能为空");
        }
        
        // 构建润色提示词
        String prompt = buildPolishPrompt(originalText, polishType, style);
        
        // 调用 AI 对话服务
        String polishedText = callAiWithPrompt(prompt);
        
        // 分析修改点
        List<Map<String, String>> modifications = analyzeModifications(originalText, polishedText);
        
        Map<String, Object> result = new HashMap<>();
        result.put("polishedText", polishedText);
        result.put("modifications", modifications);
        result.put("wordCountBefore", originalText.length());
        result.put("wordCountAfter", polishedText.length());
        result.put("processingTime", (System.currentTimeMillis() - startTime) / 1000.0);
        
        log.info("AI 润色完成：类型={}, 原文{}字，润色后{}字", 
                polishType, originalText.length(), polishedText.length());
        
        return result;
    }
    
    @Override
    public Map<String, Object> generateNames(String nameType, String gender, 
                                             String style, String surname, int count) {
        long startTime = System.currentTimeMillis();
        
        // 构建起名提示词
        String prompt = buildNamingPrompt(nameType, gender, style, surname, count);
        
        // 调用 AI 对话服务
        String aiResponse = callAiWithPrompt(prompt);
        
        // 解析 AI 返回的名称列表
        List<Map<String, String>> names = parseNamesFromResponse(aiResponse, nameType);
        
        Map<String, Object> result = new HashMap<>();
        result.put("names", names);
        result.put("count", names.size());
        result.put("processingTime", (System.currentTimeMillis() - startTime) / 1000.0);
        
        log.info("AI 起名完成：类型={}, 性别={}, 生成{}个名称", 
                nameType, gender, names.size());
        
        return result;
    }
    
    @Override
    public Map<String, Object> evaluateContent(String content, String evaluateType, 
                                               Long novelId, Long chapterId) {
        long startTime = System.currentTimeMillis();
        
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评价内容不能为空");
        }
        
        // 构建评价提示词
        String prompt = buildEvaluationPrompt(content, evaluateType);
        
        // 调用 AI 对话服务
        String evaluationText = callAiWithPrompt(prompt);
        
        // 解析评分和结构化数据
        Map<String, Object> structuredEvaluation = parseEvaluation(evaluationText);
        
        Map<String, Object> result = new HashMap<>();
        result.put("overallScore", structuredEvaluation.get("overallScore"));
        result.put("scores", structuredEvaluation.get("scores"));
        result.put("strengths", structuredEvaluation.get("strengths"));
        result.put("weaknesses", structuredEvaluation.get("weaknesses"));
        result.put("suggestions", structuredEvaluation.get("suggestions"));
        result.put("evaluationText", evaluationText);
        result.put("processingTime", (System.currentTimeMillis() - startTime) / 1000.0);
        
        log.info("AI 评价完成：类型={}, 评分={}", 
                evaluateType, result.get("overallScore"));
        
        return result;
    }
    
    @Override
    public boolean isServiceAvailable() {
        return aiService.isAvailable();
    }
    
    // ==================== 私有辅助方法 ====================
    
    /**
     * 确保扩写内容与前文连贯
     */
    private String ensureCoherence(String context, String expandedText) {
        // TODO: 实现连贯性处理逻辑
        // 可以通过 AI 重新生成过渡段落
        return expandedText;
    }
    
    /**
     * 构建润色提示词
     */
    private String buildPolishPrompt(String text, String polishType, String style) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的小说编辑，请对以下").append(style).append("小说内容进行").append(polishType).append("：\n\n");
        prompt.append(text).append("\n\n");
        prompt.append("要求：\n");
        prompt.append("1. 保持原意不变\n");
        prompt.append("2. 提升文笔质量\n");
        prompt.append("3. 符合").append(style).append("风格特点\n");
        prompt.append("4. 语句通顺，无语法错误\n\n");
        prompt.append("请直接输出润色后的内容：");
        return prompt.toString();
    }
    
    /**
     * 构建起名提示词
     */
    private String buildNamingPrompt(String nameType, String gender, 
                                     String style, String surname, int count) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位").append(style).append("小说作家，请为小说创作").append(count).append("个");
        
        if (surname != null && !surname.trim().isEmpty()) {
            prompt.append("以\"").append(surname).append("\"为姓的");
        }
        
        prompt.append(nameType);
        
        if ("角色名".equals(nameType) && gender != null) {
            prompt.append("（").append(gender).append("性");
        }
        
        prompt.append("，要求：\n");
        prompt.append("1. 符合").append(style).append("风格\n");
        prompt.append("2. 有内涵和寓意\n");
        prompt.append("3. 朗朗上口，易于记忆\n\n");
        prompt.append("请按以下格式输出：\n");
        prompt.append("名称 | 寓意 | 拼音\n");
        prompt.append("例如：萧炎 | 火焰般热烈的男子 | Xiāo Yán\n\n");
        prompt.append("请开始创作：");
        
        return prompt.toString();
    }
    
    /**
     * 构建评价提示词
     */
    private String buildEvaluationPrompt(String content, String evaluateType) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位资深小说编辑，请对以下").append(evaluateType).append("内容：\n\n");
        prompt.append(content).append("\n\n");
        prompt.append("请从以下维度进行评价：\n");
        prompt.append("1. 总体评分（0-100 分）\n");
        prompt.append("2. 分项评分：剧情、人物塑造、文笔、创意（各 0-100 分）\n");
        prompt.append("3. 优点（2-3 条）\n");
        prompt.append("4. 不足（2-3 条）\n");
        prompt.append("5. 改进建议（2-3 条）\n\n");
        prompt.append("请按以下格式输出：\n");
        prompt.append("总体评分：XX\n");
        prompt.append("剧情：XX\n");
        prompt.append("人物：XX\n");
        prompt.append("文笔：XX\n");
        prompt.append("创意：XX\n");
        prompt.append("优点：1... 2... 3...\n");
        prompt.append("不足：1... 2... 3...\n");
        prompt.append("建议：1... 2... 3...\n\n");
        prompt.append("综合评价：（详细评价文本）\n\n");
        prompt.append("请开始评价：");
        
        return prompt.toString();
    }
    
    /**
     * 调用 AI 服务
     */
    private String callAiWithPrompt(String prompt) {
        // TODO: 实现真实的 AI 服务调用
        // 目前返回模拟数据
        return "模拟 AI 返回内容";
    }
    
    /**
     * 分析修改点
     */
    private List<Map<String, String>> analyzeModifications(String original, String polished) {
        // TODO: 实现文本差异分析
        List<Map<String, String>> modifications = new ArrayList<>();
        return modifications;
    }
    
    /**
     * 解析名称列表
     */
    private List<Map<String, String>> parseNamesFromResponse(String response, String nameType) {
        // TODO: 实现名称解析逻辑
        List<Map<String, String>> names = new ArrayList<>();
        return names;
    }
    
    /**
     * 解析评价结果
     */
    private Map<String, Object> parseEvaluation(String evaluationText) {
        // TODO: 实现评价解析逻辑
        Map<String, Object> result = new HashMap<>();
        result.put("overallScore", 85);
        result.put("scores", Map.of(
            "plot", 80,
            "character", 85,
            "writing", 88,
            "creativity", 90
        ));
        result.put("strengths", List.of("剧情紧凑", "人物鲜明"));
        result.put("weaknesses", List.of("对话生硬", "描写不足"));
        result.put("suggestions", List.of("增加心理描写", "放缓节奏"));
        return result;
    }
}
```

---

#### 2.4 前端组件设计

##### 2.4.1 章节编辑增强（AuthorCenter.vue）

**修改位置：** `AuthorCenter.vue` 章节编辑对话框

**新增功能：**
1. AI 写作按钮点击后，打开完整的 AI 创作面板
2. 支持扩写、润色、续写多种模式
3. 支持结果预览和一键应用

**修改代码：**
```vue
<!-- 在章节编辑对话框中增强 AI 写作功能 -->
<el-form-item
  label="章节内容"
  prop="content"
>
  <el-input
    v-model="chapterForm.content"
    type="textarea"
    :rows="14"
    placeholder="请输入章节内容"
  />
  <div class="ai-writing-tools">
    <el-button
      type="primary"
      size="small"
      @click="openAiWriting('expand')"
    >
      <el-icon><Star /></el-icon>
      AI 扩写
    </el-button>
    <el-button
      type="success"
      size="small"
      @click="openAiWriting('polish')"
    >
      <el-icon><Edit /></el-icon>
      AI 润色
    </el-button>
    <el-button
      type="warning"
      size="small"
      @click="openAiWriting('continue')"
    >
      <el-icon><Connection /></el-icon>
      AI 续写
    </el-button>
    <el-button
      v-if="showRevertButton"
      type="info"
      size="small"
      @click="revertChapterContent"
    >
      <el-icon><RefreshLeft /></el-icon>
      撤回到扩写前
    </el-button>
  </div>
</el-form-item>
```

---

##### 2.4.2 新增 AI 创作面板组件

**文件：** `frontend/src/components/AiCreationPanel.vue`

```vue
<template>
  <div class="ai-creation-panel">
    <!-- 功能选择 -->
    <el-tabs v-model="activeFunction">
      <el-tab-pane label="AI 扩写" name="expand">
        <div class="function-content">
          <el-input
            v-model="originalText"
            type="textarea"
            :rows="6"
            placeholder="请输入需要扩写的原文本（至少 10 个字）"
          />
          <div class="ai-params">
            <el-form label-width="80px">
              <el-form-item label="扩写长度">
                <el-slider
                  v-model="maxLength"
                  :min="500"
                  :max="3000"
                  :step="100"
                  show-stops
                  :marks="{ 1000: '1000 字', 2000: '2000 字' }"
                />
              </el-form-item>
              <el-form-item label="风格">
                <el-select v-model="style" placeholder="请选择风格">
                  <el-option label="玄幻" value="玄幻" />
                  <el-option label="都市" value="都市" />
                  <el-option label="穿越" value="穿越" />
                  <el-option label="科幻" value="科幻" />
                  <el-option label="仙侠" value="仙侠" />
                  <el-option label="言情" value="言情" />
                  <el-option label="悬疑" value="悬疑" />
                  <el-option label="历史" value="历史" />
                </el-select>
              </el-form-item>
            </el-form>
          </div>
          <el-button
            type="primary"
            :loading="loading"
            @click="handleExpand"
          >
            <el-icon><Star /></el-icon>
            开始扩写
          </el-button>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="AI 润色" name="polish">
        <div class="function-content">
          <el-input
            v-model="originalText"
            type="textarea"
            :rows="6"
            placeholder="请输入需要润色的内容"
          />
          <el-form label-width="80px">
            <el-form-item label="润色类型">
              <el-select v-model="polishType">
                <el-option label="文笔优化" value="文笔优化" />
                <el-option label="语法纠错" value="语法纠错" />
                <el-option label="精简表达" value="精简表达" />
                <el-option label="增强描写" value="增强描写" />
              </el-select>
            </el-form-item>
            <el-form-item label="风格">
              <el-select v-model="style">
                <el-option label="玄幻" value="玄幻" />
                <el-option label="都市" value="都市" />
                <!-- 其他风格 -->
              </el-select>
            </el-form-item>
          </el-form>
          <el-button
            type="success"
            :loading="loading"
            @click="handlePolish"
          >
            <el-icon><Edit /></el-icon>
            开始润色
          </el-button>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="AI 起名" name="naming">
        <div class="function-content">
          <el-form label-width="100px">
            <el-form-item label="名称类型">
              <el-select v-model="nameType">
                <el-option label="角色名" value="角色名" />
                <el-option label="地名" value="地名" />
                <el-option label="功法名" value="功法名" />
                <el-option label="宗门名" value="宗门名" />
                <el-option label="武器名" value="武器名" />
              </el-select>
            </el-form-item>
            <el-form-item label="性别" v-if="nameType === '角色名'">
              <el-radio-group v-model="gender">
                <el-radio label="男" />
                <el-radio label="女" />
              </el-radio-group>
            </el-form-item>
            <el-form-item label="风格">
              <el-select v-model="style">
                <el-option label="玄幻" value="玄幻" />
                <!-- 其他风格 -->
              </el-select>
            </el-form-item>
            <el-form-item label="生成数量">
              <el-input-number v-model="nameCount" :min="1" :max="10" />
            </el-form-item>
          </el-form>
          <el-button
            type="warning"
            :loading="loading"
            @click="handleNaming"
          >
            <el-icon><EditPen /></el-icon>
            开始创作
          </el-button>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="AI 评价" name="evaluate">
        <div class="function-content">
          <el-input
            v-model="originalText"
            type="textarea"
            :rows="6"
            placeholder="请输入需要评价的内容（章节内容或小说简介）"
          />
          <el-form label-width="80px">
            <el-form-item label="评价类型">
              <el-select v-model="evaluateType">
                <el-option label="章节评价" value="章节评价" />
                <el-option label="整体评价" value="整体评价" />
              </el-select>
            </el-form-item>
          </el-form>
          <el-button
            type="info"
            :loading="loading"
            @click="handleEvaluate"
          >
            <el-icon><Comment /></el-icon>
            开始评价
          </el-button>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 结果展示 -->
    <div v-if="result" class="result-section">
      <el-divider>AI 生成结果</el-divider>
      
      <!-- 扩写/润色结果 -->
      <div v-if="['expand', 'polish'].includes(activeFunction)">
        <el-alert
          :title="activeFunction === 'expand' ? '扩写成功' : '润色成功'"
          type="success"
          :closable="false"
        />
        <div class="result-content">
          <div class="result-text">{{ result.text }}</div>
          <div class="result-stats">
            <span>原文：{{ result.wordCountBefore }}字</span>
            <span>结果：{{ result.wordCountAfter }}字</span>
            <span>耗时：{{ result.processingTime }}秒</span>
          </div>
        </div>
        <div class="result-actions">
          <el-button @click="handleApply">应用到章节</el-button>
          <el-button @click="handleRegenerate">重新生成</el-button>
          <el-button @click="handleCopy">复制结果</el-button>
        </div>
      </div>
      
      <!-- 起名结果 -->
      <div v-if="activeFunction === 'naming'">
        <el-alert title="名称创作完成" type="success" :closable="false" />
        <div class="name-list">
          <div
            v-for="(name, index) in result.names"
            :key="index"
            class="name-item"
          >
            <div class="name-info">
              <span class="name">{{ name.name }}</span>
              <span class="pinyin">{{ name.pinyin }}</span>
              <span class="meaning">{{ name.meaning }}</span>
            </div>
            <el-button
              size="small"
              @click="handleCopyName(name.name)"
            >
              复制
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 评价结果 -->
      <div v-if="activeFunction === 'evaluate'">
        <el-alert title="评价完成" type="info" :closable="false" />
        <div class="evaluation-result">
          <div class="score-card">
            <div class="score-title">总体评分</div>
            <div class="score-value">{{ result.overallScore }}</div>
          </div>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="sub-score">
                <div class="score-label">剧情</div>
                <div class="score-bar">
                  <el-progress
                    :percentage="result.scores.plot"
                    :color="getScoreColor(result.scores.plot)"
                  />
                </div>
              </div>
            </el-col>
            <!-- 其他分项评分 -->
          </el-row>
          <div class="evaluation-details">
            <div class="detail-section">
              <h4>优点</h4>
              <ul>
                <li v-for="(item, index) in result.strengths" :key="index">
                  {{ item }}
                </li>
              </ul>
            </div>
            <div class="detail-section">
              <h4>不足</h4>
              <ul>
                <li v-for="(item, index) in result.weaknesses" :key="index">
                  {{ item }}
                </li>
              </ul>
            </div>
            <div class="detail-section">
              <h4>建议</h4>
              <ul>
                <li v-for="(item, index) in result.suggestions" :key="index">
                  {{ item }}
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const props = defineProps({
  novelId: Number,
  chapterId: Number
})

const emit = defineEmits(['apply', 'copy'])

const activeFunction = ref('expand')
const loading = ref(false)
const result = ref(null)

// 扩写参数
const originalText = ref('')
const maxLength = ref(1000)
const style = ref('玄幻')

// 润色参数
const polishType = ref('文笔优化')

// 起名参数
const nameType = ref('角色名')
const gender = ref('男')
const nameCount = ref(5)

// 评价参数
const evaluateType = ref('章节评价')

// AI 扩写
const handleExpand = async () => {
  if (!originalText.value || originalText.value.length < 10) {
    ElMessage.warning('原文本至少需要 10 个字符')
    return
  }
  
  loading.value = true
  try {
    const res = await axios.post('/api/ai/expand', {
      originalText: originalText.value,
      maxLength: maxLength.value,
      style: style.value
    })
    
    if (res.data.code === 200) {
      result.value = {
        text: res.data.data.expandedText,
        wordCountBefore: originalText.value.length,
        wordCountAfter: res.data.data.wordCount,
        processingTime: res.data.data.processingTime
      }
      ElMessage.success('扩写成功')
    } else {
      ElMessage.error(res.data.message || '扩写失败')
    }
  } catch (error) {
    ElMessage.error('扩写失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// AI 润色
const handlePolish = async () => {
  if (!originalText.value) {
    ElMessage.warning('请输入需要润色的内容')
    return
  }
  
  loading.value = true
  try {
    const res = await axios.post('/api/ai/polish', {
      originalText: originalText.value,
      polishType: polishType.value,
      style: style.value
    })
    
    if (res.data.code === 200) {
      result.value = {
        text: res.data.data.polishedText,
        modifications: res.data.data.modifications,
        wordCountBefore: res.data.data.wordCountBefore,
        wordCountAfter: res.data.data.wordCountAfter,
        processingTime: res.data.data.processingTime
      }
      ElMessage.success('润色成功')
    } else {
      ElMessage.error(res.data.message || '润色失败')
    }
  } catch (error) {
    ElMessage.error('润色失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// AI 起名
const handleNaming = async () => {
  loading.value = true
  try {
    const res = await axios.post('/api/ai/naming', {
      nameType: nameType.value,
      gender: nameType.value === '角色名' ? gender.value : null,
      style: style.value,
      count: nameCount.value
    })
    
    if (res.data.code === 200) {
      result.value = {
        names: res.data.data.names,
        count: res.data.data.count,
        processingTime: res.data.data.processingTime
      }
      ElMessage.success('名称创作成功')
    } else {
      ElMessage.error(res.data.message || '创作失败')
    }
  } catch (error) {
    ElMessage.error('创作失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// AI 评价
const handleEvaluate = async () => {
  if (!originalText.value) {
    ElMessage.warning('请输入需要评价的内容')
    return
  }
  
  loading.value = true
  try {
    const res = await axios.post('/api/ai/evaluate', {
      content: originalText.value,
      evaluateType: evaluateType.value,
      novelId: props.novelId,
      chapterId: props.chapterId
    })
    
    if (res.data.code === 200) {
      result.value = res.data.data
      ElMessage.success('评价完成')
    } else {
      ElMessage.error(res.data.message || '评价失败')
    }
  } catch (error) {
    ElMessage.error('评价失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 应用到章节
const handleApply = () => {
  if (result.value && result.value.text) {
    emit('apply', result.value.text)
    ElMessage.success('已应用到章节')
  }
}

// 重新生成
const handleRegenerate = () => {
  result.value = null
  if (activeFunction.value === 'expand') {
    handleExpand()
  } else if (activeFunction.value === 'polish') {
    handlePolish()
  } else if (activeFunction.value === 'naming') {
    handleNaming()
  } else if (activeFunction.value === 'evaluate') {
    handleEvaluate()
  }
}

// 复制结果
const handleCopy = () => {
  if (result.value && result.value.text) {
    navigator.clipboard.writeText(result.value.text)
    ElMessage.success('已复制到剪贴板')
  }
}

// 复制名称
const handleCopyName = (name) => {
  navigator.clipboard.writeText(name)
  ElMessage.success('名称已复制')
}

// 获取评分颜色
const getScoreColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 70) return '#E6A23C'
  return '#F56C6C'
}
</script>

<style scoped lang="scss">
.ai-creation-panel {
  padding: 20px;
  
  .function-content {
    margin-top: 20px;
    
    .ai-params {
      margin: 20px 0;
    }
    
    .el-button {
      margin-top: 10px;
    }
  }
  
  .result-section {
    margin-top: 30px;
    
    .result-content {
      margin: 20px 0;
      
      .result-text {
        background: #f5f7fa;
        padding: 15px;
        border-radius: 4px;
        line-height: 1.8;
        white-space: pre-wrap;
      }
      
      .result-stats {
        margin-top: 10px;
        display: flex;
        gap: 20px;
        color: #909399;
        font-size: 14px;
      }
    }
    
    .result-actions {
      display: flex;
      gap: 10px;
      margin-top: 20px;
    }
    
    .name-list {
      margin-top: 20px;
      
      .name-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 15px;
        background: #f5f7fa;
        border-radius: 4px;
        margin-bottom: 10px;
        
        .name-info {
          display: flex;
          gap: 20px;
          align-items: center;
          
          .name {
            font-size: 18px;
            font-weight: bold;
            color: #303133;
          }
          
          .pinyin {
            color: #909399;
            font-size: 14px;
          }
          
          .meaning {
            color: #606266;
            font-size: 14px;
          }
        }
      }
    }
    
    .evaluation-result {
      margin-top: 20px;
      
      .score-card {
        text-align: center;
        padding: 20px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-radius: 8px;
        color: white;
        margin-bottom: 20px;
        
        .score-title {
          font-size: 16px;
          margin-bottom: 10px;
        }
        
        .score-value {
          font-size: 48px;
          font-weight: bold;
        }
      }
      
      .sub-score {
        margin-bottom: 15px;
        
        .score-label {
          margin-bottom: 5px;
          color: #606266;
        }
        
        .score-bar {
          width: 100%;
        }
      }
      
      .evaluation-details {
        margin-top: 20px;
        
        .detail-section {
          margin-bottom: 20px;
          
          h4 {
            margin-bottom: 10px;
            color: #303133;
          }
          
          ul {
            list-style: none;
            padding: 0;
            
            li {
              padding: 8px 12px;
              background: #f5f7fa;
              margin-bottom: 8px;
              border-radius: 4px;
              position: relative;
              padding-left: 30px;
              
              &::before {
                content: '✓';
                position: absolute;
                left: 10px;
                color: #67C23A;
              }
            }
          }
        }
      }
    }
  }
}
</style>
```

---

##### 2.4.3 在 AuthorCenter.vue 中集成

**修改：** 将 `AiCreationPanel` 组件集成到章节编辑对话框

```vue
<!-- 在 AuthorCenter.vue 中添加 AI 创作面板对话框 -->
<el-dialog
  v-model="aiCreationDialogVisible"
  title="AI 创作助手"
  width="800px"
  :close-on-click-modal="false"
>
  <AiCreationPanel
    :novel-id="currentNovel?.id"
    :chapter-id="editingChapter?.id"
    @apply="handleApplyAiResult"
  />
</el-dialog>
```

---

### 三、数据库设计

AI 创作功能主要依赖现有表结构，无需新增表：

- `ai_config` - AI 配置表（已有）
- `ai_conversation` - AI 对话记录表（已有）
- `ai_message` - AI 消息表（已有）
- `ai_agent` - AI 代理表（已有）

**建议：** 增加 AI 使用记录表，用于统计和计费

```sql
CREATE TABLE `ai_usage_record` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `function_type` VARCHAR(50) NOT NULL COMMENT '功能类型：expand/polish/naming/evaluate',
  `input_text` TEXT COMMENT '输入文本',
  `output_text` TEXT COMMENT '输出文本',
  `input_tokens` INT COMMENT '输入 token 数',
  `output_tokens` INT COMMENT '输出 token 数',
  `cost_points` INT COMMENT '消耗积分',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0 失败 1 成功',
  `error_message` VARCHAR(500) COMMENT '错误信息',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 使用记录表';
```

---

### 四、开发任务清单

#### 4.1 后端开发任务

| 任务 | 描述 | 预估工时 | 优先级 |
|------|------|----------|--------|
| 1. 创建 AiCreationService 接口 | 定义 AI 创作服务接口 | 0.5h | P0 |
| 2. 实现 AiCreationServiceImpl | 实现扩写、润色、起名、评价逻辑 | 4h | P0 |
| 3. 增强 AiController | 新增/polish、/naming、/evaluate 接口 | 2h | P0 |
| 4. 集成真实 AI 服务 | 接入 OpenAI/通义千问等 API | 4h | P0 |
| 5. 添加 AI 使用记录 | 记录每次 AI 调用，用于统计 | 2h | P1 |
| 6. 单元测试 | 为 AI 创作服务编写测试用例 | 2h | P1 |

**后端总工时：** 约 14.5 小时

---

#### 4.2 前端开发任务

| 任务 | 描述 | 预估工时 | 优先级 |
|------|------|----------|--------|
| 1. 创建 AiCreationPanel 组件 | AI 创作面板组件 | 4h | P0 |
| 2. 修改 AuthorCenter.vue | 集成 AI 创作面板 | 2h | P0 |
| 3. 新增 AI 起名工具页 | 独立的 AI 起名工具页面 | 3h | P1 |
| 4. 新增 AI 评价面板 | 章节评价面板 | 2h | P1 |
| 5. 样式优化 | 响应式适配、动画效果 | 2h | P1 |
| 6. 测试调试 | 功能测试、bug 修复 | 2h | P1 |

**前端总工时：** 约 15 小时

---

#### 4.3 联调测试任务

| 任务 | 描述 | 预估工时 |
|------|------|----------|
| 1. 前后端联调 | 接口联调、数据格式对齐 | 3h |
| 2. 功能测试 | 四大功能点测试 | 4h |
| 3. 性能测试 | 响应时间、并发测试 | 2h |
| 4. 用户体验测试 | 易用性、交互流畅度 | 2h |

**联调测试总工时：** 约 11 小时

---

### 五、技术难点与解决方案

#### 5.1 技术难点

1. **AI 服务集成**
   - 难点：需要接入真实 AI API（OpenAI、通义千问等）
   - 解决：封装统一的 AI 服务接口，支持多服务商切换

2. **Prompt 工程**
   - 难点：如何设计高质量的 Prompt 获得理想的 AI 输出
   - 解决：建立 Prompt 模板库，持续优化迭代

3. **响应时间**
   - 难点：AI 调用耗时较长（3-10 秒）
   - 解决：加载动画、进度提示、异步处理

4. **结果质量控制**
   - 难点：AI 生成内容质量不稳定
   - 解决：多次生成取最优、人工审核机制

#### 5.2 风险提示

| 风险 | 影响 | 概率 | 应对措施 |
|------|------|------|----------|
| AI 服务不稳定 | 高 | 中 | 降级方案、错误重试 |
| API 费用超预算 | 中 | 中 | 使用限制、积分计费 |
| 生成内容违规 | 高 | 低 | 内容审核、敏感词过滤 |
| 用户体验不佳 | 中 | 中 | 快速迭代、用户反馈 |

---

### 六、验收标准

#### 6.1 功能验收

- ✅ AI 扩写：输入 10 字以上原文，3-5 秒返回扩写结果
- ✅ AI 润色：支持 4 种润色类型，结果可对比
- ✅ AI 起名：支持 5 种名称类型，每次生成 5-10 个名称
- ✅ AI 评价：包含评分、优缺点、建议三个维度

#### 6.2 性能验收

- 接口响应时间 < 5 秒（90% 请求）
- 并发 100 请求，成功率 > 99%
- 前端页面加载时间 < 2 秒

#### 6.3 用户体验验收

- 操作流程简单，3 步内完成一次 AI 创作
- 结果预览清晰，支持一键应用
- 错误提示友好，有明确的重试引导

---

## 第二部分：充值套餐管理模块设计

### 一、需求分析

#### 1.1 功能需求

| 功能点 | 需求描述 | 使用场景 | 优先级 |
|--------|----------|----------|--------|
| 套餐列表 | 分页查询所有充值套餐 | 管理员查看套餐配置 | P0 |
| 套餐创建 | 创建新的充值套餐 | 新增优惠活动 | P0 |
| 套餐编辑 | 修改套餐价格、书币数量 | 调整套餐内容 | P0 |
| 套餐删除 | 删除已下架的套餐 | 清理过期套餐 | P1 |
| 套餐上下架 | 控制套餐的展示状态 | 活动上下架 | P0 |
| 推荐设置 | 设置推荐套餐 | 首页展示推荐 | P1 |
| 排序管理 | 调整套餐展示顺序 | 优化展示顺序 | P1 |

#### 1.2 用户需求分析

**目标用户：** 超级管理员

**核心场景：**
1. 运营人员配置充值套餐（价格、书币、赠送）
2. 设置推荐套餐，在充值页面优先展示
3. 根据运营活动调整套餐（节日特惠等）
4. 查看套餐使用情况和收益数据

#### 1.3 技术现状

**后端现状：**
- ✅ `RechargePackage` 实体已存在
- ✅ `RechargePackageMapper` 已存在
- ✅ `PricingController` 有查询套餐接口
- ❌ 缺少套餐管理 Controller（增删改查）
- ❌ 缺少套餐管理 Service

**前端现状：**
- ✅ `FinancialManagement.vue` 已有财务管理页面
- ❌ 缺少充值套餐管理 Tab
- ❌ 缺少套餐 CRUD 操作界面

---

### 二、技术方案设计

#### 2.1 接口设计

##### 2.1.1 套餐列表接口（新增）

**接口：** `GET /api/admin/recharge-packages`

**请求参数：**
```
page: 1              // 页码
size: 20             // 每页数量
status: 1            // 状态筛选（可选）：0-下架 1-上架
isRecommended: true  // 推荐筛选（可选）
keyword: "6 元"      // 关键词搜索（可选）
sort: "sortOrder"    // 排序字段
order: "asc"         // 排序方式
```

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "packageName": "6 元首充",
        "price": 6.00,
        "coins": 600,
        "bonusCoins": 100,
        "totalCoins": 700,
        "isRecommended": true,
        "sortOrder": 1,
        "status": 1,
        "createTime": "2026-01-01 10:00:00",
        "updateTime": "2026-01-01 10:00:00"
      }
    ],
    "total": 10,
    "page": 1,
    "size": 20
  }
}
```

---

##### 2.1.2 套餐详情接口（新增）

**接口：** `GET /api/admin/recharge-packages/{id}`

**响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "packageName": "6 元首充",
    "price": 6.00,
    "coins": 600,
    "bonusCoins": 100,
    "isRecommended": true,
    "sortOrder": 1,
    "status": 1,
    "description": "新手专属充值套餐",
    "createTime": "2026-01-01 10:00:00"
  }
}
```

---

##### 2.1.3 创建套餐接口（新增）

**接口：** `POST /api/admin/recharge-packages`

**请求参数：**
```json
{
  "packageName": "6 元首充",
  "price": 6.00,
  "coins": 600,
  "bonusCoins": 100,
  "isRecommended": true,
  "sortOrder": 1,
  "status": 1,
  "description": "新手专属充值套餐"
}
```

**字段校验：**
- `packageName`: 必填，1-50 字符
- `price`: 必填，> 0，最多 2 位小数
- `coins`: 必填，> 0 整数
- `bonusCoins`: 可选，>= 0 整数
- `isRecommended`: 布尔值
- `sortOrder`: 整数，>= 0
- `status`: 0 或 1

**响应：**
```json
{
  "code": 201,
  "message": "创建成功",
  "data": {
    "id": 1
  }
}
```

---

##### 2.1.4 更新套餐接口（新增）

**接口：** `PUT /api/admin/recharge-packages/{id}`

**请求参数：** 同创建接口（所有字段可选）

**响应：**
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

##### 2.1.5 删除套餐接口（新增）

**接口：** `DELETE /api/admin/recharge-packages/{id}`

**响应：**
```json
{
  "code": 204,
  "message": "删除成功",
  "data": null
}
```

---

##### 2.1.6 批量删除套餐接口（新增）

**接口：** `DELETE /api/admin/recharge-packages`

**请求参数：**
```json
{
  "ids": [1, 2, 3]
}
```

**响应：**
```json
{
  "code": 204,
  "message": "批量删除成功",
  "data": null
}
```

---

##### 2.1.7 套餐上下架接口（新增）

**接口：** `PATCH /api/admin/recharge-packages/{id}/status`

**请求参数：**
```json
{
  "status": 0  // 0-下架 1-上架
}
```

**响应：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

##### 2.1.8 设置推荐套餐接口（新增）

**接口：** `POST /api/admin/recharge-packages/{id}/recommend`

**请求参数：**
```json
{
  "isRecommended": true
}
```

**业务逻辑：**
- 设置某个套餐为推荐时，自动取消其他套餐的推荐状态
- 推荐套餐最多 3 个

**响应：**
```json
{
  "code": 200,
  "message": "设置成功",
  "data": null
}
```

---

#### 2.2 Service 层设计

##### 2.2.1 RechargePackageService 接口

```java
package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.RechargePackage;
import java.util.List;
import java.util.Map;

/**
 * 充值套餐服务接口
 */
public interface RechargePackageService {
    
    /**
     * 分页查询套餐列表
     */
    Page<RechargePackage> getPackageList(Integer page, Integer size, 
                                         Integer status, Boolean isRecommended, 
                                         String keyword, String sort, String order);
    
    /**
     * 获取套餐详情
     */
    RechargePackage getPackageDetail(Long id);
    
    /**
     * 创建套餐
     */
    RechargePackage createPackage(RechargePackage pkg);
    
    /**
     * 更新套餐
     */
    RechargePackage updatePackage(Long id, RechargePackage pkg);
    
    /**
     * 删除套餐
     */
    void deletePackage(Long id);
    
    /**
     * 批量删除套餐
     */
    void batchDeletePackages(List<Long> ids);
    
    /**
     * 更新套餐状态
     */
    void updatePackageStatus(Long id, Integer status);
    
    /**
     * 设置推荐套餐
     */
    void setRecommended(Long id, Boolean isRecommended);
    
    /**
     * 获取所有上架套餐（按排序）
     */
    List<RechargePackage> getActivePackages();
    
    /**
     * 获取推荐套餐
     */
    List<RechargePackage> getRecommendedPackages();
    
    /**
     * 检查套餐名称是否重复
     */
    boolean checkPackageNameUnique(Long id, String packageName);
}
```

---

##### 2.2.2 RechargePackageServiceImpl 实现

```java
package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.RechargePackage;
import com.novel.mapper.RechargePackageMapper;
import com.novel.service.RechargePackageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RechargePackageServiceImpl implements RechargePackageService {
    
    private static final Logger log = LoggerFactory.getLogger(RechargePackageServiceImpl.class);
    
    @Autowired
    private RechargePackageMapper rechargePackageMapper;
    
    @Override
    public Page<RechargePackage> getPackageList(Integer page, Integer size, 
                                                 Integer status, Boolean isRecommended, 
                                                 String keyword, String sort, String order) {
        Page<RechargePackage> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
        
        // 状态筛选
        if (status != null) {
            wrapper.eq(RechargePackage::getStatus, status);
        }
        
        // 推荐筛选
        if (isRecommended != null) {
            wrapper.eq(RechargePackage::getIsRecommended, isRecommended);
        }
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(RechargePackage::getPackageName, keyword)
                .or()
                .like(RechargePackage::getPrice, keyword)
            );
        }
        
        // 排序
        if (StringUtils.hasText(sort)) {
            if ("asc".equalsIgnoreCase(order)) {
                wrapper.orderByAsc(RechargePackage::getSortOrder);
            } else {
                wrapper.orderByDesc(RechargePackage::getSortOrder);
            }
        } else {
            wrapper.orderByAsc(RechargePackage::getSortOrder);
        }
        
        return rechargePackageMapper.selectPage(pageParam, wrapper);
    }
    
    @Override
    public RechargePackage getPackageDetail(Long id) {
        return rechargePackageMapper.selectById(id);
    }
    
    @Override
    public RechargePackage createPackage(RechargePackage pkg) {
        // 校验名称唯一性
        if (!checkPackageNameUnique(null, pkg.getPackageName())) {
            throw new IllegalArgumentException("套餐名称已存在");
        }
        
        // 校验价格
        if (pkg.getPrice() == null || pkg.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("套餐价格必须大于 0");
        }
        
        // 校验书币数量
        if (pkg.getCoins() == null || pkg.getCoins() <= 0) {
            throw new IllegalArgumentException("书币数量必须大于 0");
        }
        
        // 设置默认值
        pkg.setBonusCoins(pkg.getBonusCoins() != null ? pkg.getBonusCoins() : 0);
        pkg.setSortOrder(pkg.getSortOrder() != null ? pkg.getSortOrder() : 0);
        pkg.setStatus(pkg.getStatus() != null ? pkg.getStatus() : 1);
        pkg.setIsRecommended(pkg.getIsRecommended() != null ? pkg.getIsRecommended() : false);
        pkg.setCreateTime(LocalDateTime.now());
        pkg.setUpdateTime(LocalDateTime.now());
        
        rechargePackageMapper.insert(pkg);
        
        log.info("创建充值套餐成功：id={}, 名称={}", pkg.getId(), pkg.getPackageName());
        return pkg;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RechargePackage updatePackage(Long id, RechargePackage pkg) {
        RechargePackage existing = getPackageDetail(id);
        if (existing == null) {
            throw new IllegalArgumentException("套餐不存在");
        }
        
        // 校验名称唯一性
        if (!checkPackageNameUnique(id, pkg.getPackageName())) {
            throw new IllegalArgumentException("套餐名称已存在");
        }
        
        // 更新字段
        if (pkg.getPackageName() != null) {
            existing.setPackageName(pkg.getPackageName());
        }
        if (pkg.getPrice() != null) {
            if (pkg.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("套餐价格必须大于 0");
            }
            existing.setPrice(pkg.getPrice());
        }
        if (pkg.getCoins() != null) {
            if (pkg.getCoins()