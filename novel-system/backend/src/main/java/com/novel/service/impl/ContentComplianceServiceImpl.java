package com.novel.service.impl;

import com.novel.service.ContentComplianceService;
import com.novel.vo.ContentCheckResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ContentComplianceServiceImpl implements ContentComplianceService {
    private static final Logger log = LoggerFactory.getLogger(ContentComplianceServiceImpl.class);

    private static final List<String> HIGH_RISK_KEYWORDS = Arrays.asList(
            "赌博", "博彩", "下注", "赌场", "押注",
            "毒品", "吸毒", "贩毒", "大麻", "冰毒",
            "枪支", "武器", "爆炸", "恐怖", "袭击",
            "自杀", "自残", "跳楼", "割腕",
            "色情", "裸体", "淫秽"
    );

    private static final List<String> MEDIUM_RISK_KEYWORDS = Arrays.asList(
            "暴力", "血腥", "杀戮", "虐杀",
            "歧视", "侮辱", "诽谤", "人身攻击",
            "传销", "诈骗", "非法", "违规",
            "代孕", "买卖器官"
    );

    private static final List<String> POLITICAL_KEYWORDS = Arrays.asList(
            "颠覆", "分裂", "极端", "邪教"
    );

    private static final Pattern URL_PATTERN = Pattern.compile(
            "https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "1[3-9]\\d{9}"
    );

    private static final int MIN_TITLE_LENGTH = 2;
    private static final int MAX_TITLE_LENGTH = 50;
    private static final int MIN_CHAPTER_WORDS = 1000;
    private static final int MAX_CHAPTER_WORDS = 50000;

    @Override
    public ContentCheckResultVO checkNovelContent(String title, String intro, String category) {
        List<String> riskItems = new ArrayList<>();
        String riskLevel = "NONE";

        if (title == null || title.trim().isEmpty()) {
            riskItems.add("标题不能为空");
        } else if (title.length() < MIN_TITLE_LENGTH) {
            riskItems.add("标题长度不足" + MIN_TITLE_LENGTH + "个字符");
        } else if (title.length() > MAX_TITLE_LENGTH) {
            riskItems.add("标题长度超过" + MAX_TITLE_LENGTH + "个字符");
        }

        if (intro == null || intro.trim().isEmpty()) {
            riskItems.add("简介不能为空");
        }

        String combinedText = (title != null ? title : "") + " " + (intro != null ? intro : "");
        KeywordCheckResult keywordResult = checkKeywords(combinedText);
        if (!keywordResult.getMatchedKeywords().isEmpty()) {
            riskItems.addAll(keywordResult.getMatchedKeywords());
            if ("HIGH".equals(keywordResult.getRiskLevel())) {
                riskLevel = "HIGH";
            } else if ("MEDIUM".equals(keywordResult.getRiskLevel()) && !"HIGH".equals(riskLevel)) {
                riskLevel = "MEDIUM";
            } else if ("LOW".equals(keywordResult.getRiskLevel()) && !"HIGH".equals(riskLevel) && !"MEDIUM".equals(riskLevel)) {
                riskLevel = "LOW";
            }
        }

        List<String> externalLinks = extractExternalLinks(combinedText);
        if (!externalLinks.isEmpty()) {
            riskItems.add("包含外部链接");
            if (!"HIGH".equals(riskLevel)) {
                riskLevel = "MEDIUM";
            }
        }

        List<String> phoneNumbers = extractPhoneNumbers(combinedText);
        if (!phoneNumbers.isEmpty()) {
            riskItems.add("包含手机号码");
            if (!"HIGH".equals(riskLevel)) {
                riskLevel = "MEDIUM";
            }
        }

        if (!riskItems.isEmpty()) {
            String suggestion = "HIGH".equals(riskLevel)
                    ? "内容存在高风险违规项，请修改后重新提交"
                    : "内容存在风险项，建议修改后提交";
            return ContentCheckResultVO.reject(riskLevel, riskItems, suggestion);
        }

        return ContentCheckResultVO.pass();
    }

    @Override
    public ContentCheckResultVO checkChapterContent(String title, String content) {
        List<String> riskItems = new ArrayList<>();
        String riskLevel = "NONE";

        if (content == null || content.trim().isEmpty()) {
            riskItems.add("章节内容不能为空");
        } else {
            int wordCount = content.replaceAll("<[^>]*>", "").trim().length();
            if (wordCount < MIN_CHAPTER_WORDS) {
                riskItems.add("章节字数不足" + MIN_CHAPTER_WORDS + "字，当前" + wordCount + "字");
            }
            if (wordCount > MAX_CHAPTER_WORDS) {
                riskItems.add("章节字数超过" + MAX_CHAPTER_WORDS + "字限制");
            }
        }

        String combinedText = (title != null ? title : "") + " " + (content != null ? content : "");
        KeywordCheckResult keywordResult = checkKeywords(combinedText);
        if (!keywordResult.getMatchedKeywords().isEmpty()) {
            riskItems.addAll(keywordResult.getMatchedKeywords());
            if ("HIGH".equals(keywordResult.getRiskLevel())) {
                riskLevel = "HIGH";
            } else if ("MEDIUM".equals(keywordResult.getRiskLevel()) && !"HIGH".equals(riskLevel)) {
                riskLevel = "MEDIUM";
            } else if ("LOW".equals(keywordResult.getRiskLevel()) && !"HIGH".equals(riskLevel) && !"MEDIUM".equals(riskLevel)) {
                riskLevel = "LOW";
            }
        }

        List<String> externalLinks = extractExternalLinks(combinedText);
        if (!externalLinks.isEmpty()) {
            riskItems.add("章节内容包含外部链接");
            if (!"HIGH".equals(riskLevel)) {
                riskLevel = "MEDIUM";
            }
        }

        if (!riskItems.isEmpty()) {
            String suggestion = "HIGH".equals(riskLevel)
                    ? "章节内容存在高风险违规项，禁止发布"
                    : "章节内容存在风险项，建议修改后提交";
            return ContentCheckResultVO.reject(riskLevel, riskItems, suggestion);
        }

        return ContentCheckResultVO.pass();
    }

    @Override
    public ContentCheckResultVO checkUserContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return ContentCheckResultVO.pass();
        }

        List<String> riskItems = new ArrayList<>();
        String riskLevel = "NONE";

        KeywordCheckResult keywordResult = checkKeywords(content);
        if (!keywordResult.getMatchedKeywords().isEmpty()) {
            riskItems.addAll(keywordResult.getMatchedKeywords());
            riskLevel = keywordResult.getRiskLevel();
        }

        if (!riskItems.isEmpty()) {
            return ContentCheckResultVO.reject(riskLevel, riskItems, "内容存在风险项");
        }

        return ContentCheckResultVO.pass();
    }

    private KeywordCheckResult checkKeywords(String text) {
        List<String> matched = new ArrayList<>();
        String riskLevel = "NONE";

        if (text == null) return new KeywordCheckResult(matched, riskLevel);

        String lowerText = text.toLowerCase();

        for (String keyword : HIGH_RISK_KEYWORDS) {
            if (lowerText.contains(keyword)) {
                matched.add("高风险关键词: " + keyword);
                riskLevel = "HIGH";
            }
        }

        for (String keyword : POLITICAL_KEYWORDS) {
            if (lowerText.contains(keyword)) {
                matched.add("敏感关键词: " + keyword);
                riskLevel = "HIGH";
            }
        }

        for (String keyword : MEDIUM_RISK_KEYWORDS) {
            if (lowerText.contains(keyword)) {
                matched.add("中风险关键词: " + keyword);
                if (!"HIGH".equals(riskLevel)) {
                    riskLevel = "MEDIUM";
                }
            }
        }

        return new KeywordCheckResult(matched, riskLevel);
    }

    private List<String> extractExternalLinks(String text) {
        List<String> links = new ArrayList<>();
        if (text == null) return links;
        java.util.regex.Matcher matcher = URL_PATTERN.matcher(text);
        while (matcher.find()) {
            links.add(matcher.group());
        }
        return links;
    }

    private List<String> extractPhoneNumbers(String text) {
        List<String> phones = new ArrayList<>();
        if (text == null) return phones;
        java.util.regex.Matcher matcher = PHONE_PATTERN.matcher(text);
        while (matcher.find()) {
            phones.add(matcher.group());
        }
        return phones;
    }

    private static class KeywordCheckResult {
        private final List<String> matchedKeywords;
        private final String riskLevel;

        public KeywordCheckResult(List<String> matchedKeywords, String riskLevel) {
            this.matchedKeywords = matchedKeywords;
            this.riskLevel = riskLevel;
        }

        public List<String> getMatchedKeywords() {
            return matchedKeywords;
        }

        public String getRiskLevel() {
            return riskLevel;
        }
    }
}
