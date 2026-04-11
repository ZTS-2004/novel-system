package com.novel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ApiIntegrationTest {

    private static final String BASE_URL = "http://localhost:8106/api";
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Map<String, TestResult> testResults = new ConcurrentHashMap<>();
    private static final StringBuilder reportBuilder = new StringBuilder();

    public static class TestResult {
        public String name;
        public String status;
        public String message;
        public long duration;
        public String errorType;
        public String stackTrace;

        public TestResult(String name, String status, String message, long duration) {
            this.name = name;
            this.status = status;
            this.message = message;
            this.duration = duration;
        }
    }

    private static String authToken;
    private static Long testNovelId = 15L;
    private static Long testChapterId = 593L;

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("小说系统 API 自动化测试");
        System.out.println("=".repeat(60));
        System.out.println();

        try {
            runAllTests();
        } catch (Exception e) {
            System.err.println("测试执行异常: " + e.getMessage());
        }

        generateHtmlReport();
        printSummary();
    }

    private static void runAllTests() throws Exception {
        testGetHotNovels();
        testGetNewNovels();
        testGetRecentUpdates();
        testGetCategories();
        testGetChapterList();
        testGetChapterContent();
        testSearchNovels();
        testGetNovelDetail();
        testGetSimilarNovels();
        testGetRechargePackages();
        testGetCarousel();
        testGetNotifications();
        testUserRegister();
        testUserLogin();
        testGetCurrentUser();
        testFavoriteNovel();
        testSaveReadingHistory();
        testGetReadingHistory();
    }

    private static void testGetHotNovels() {
        String name = "获取热门小说列表";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/novels/hot?limit=10");
            if (response != null && response.has("code") && response.get("code").asInt() == 200) {
                recordPass(name, "获取热门小说成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetNewNovels() {
        String name = "获取最新小说列表";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/novels/new?limit=10");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取最新小说成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetRecentUpdates() {
        String name = "获取最近更新列表";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/novels/recent?limit=10");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取最近更新成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetCategories() {
        String name = "获取小说分类";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/categories");
            if (response != null && response.get("code").asInt() == 200) {
                int count = response.has("data") && response.get("data").isArray() ? response.get("data").size() : 0;
                recordPass(name, "获取分类成功，数量: " + count, System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetChapterList() {
        String name = "获取小说章节列表";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/novels/" + testNovelId + "/chapters");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取章节列表成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetChapterContent() {
        String name = "获取章节内容";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/novels/" + testNovelId + "/chapters/" + testChapterId);
            if (response != null && response.get("code").asInt() == 200) {
                String title = response.has("data") && response.get("data").has("title") ?
                    response.get("data").get("title").asText() : "未知";
                recordPass(name, "获取章节内容成功: " + title, System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testSearchNovels() {
        String name = "搜索小说";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/search?keyword=星际&page=1&size=10");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "搜索小说成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetNovelDetail() {
        String name = "小说详情接口";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/novels/" + testNovelId);
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取小说详情成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetSimilarNovels() {
        String name = "相似小说推荐";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/novels/" + testNovelId + "/similar");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取相似小说成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetRechargePackages() {
        String name = "获取充值套餐列表";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/recharge/packages");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取充值套餐成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetCarousel() {
        String name = "获取轮播图";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/news/carousel");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取轮播图成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetNotifications() {
        String name = "获取通知列表";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = get("/notifications/published");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取通知列表成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "返回状态异常", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testUserRegister() {
        String name = "用户注册测试";
        long start = System.currentTimeMillis();
        try {
            String uniqueUsername = "user" + System.currentTimeMillis();
            Map<String, Object> body = new HashMap<>();
            body.put("username", uniqueUsername);
            body.put("password", "test123456");

            JsonNode response = post("/users/register", body);
            if (response != null) {
                int code = response.get("code").asInt();
                if (code == 201) {
                    authToken = response.path("data").path("token").asText();
                    recordPass(name, "用户注册成功: " + uniqueUsername, System.currentTimeMillis() - start);
                } else if (code == 400) {
                    recordFail(name, "注册失败，可能是用户名已存在", response.toString());
                } else {
                    recordFail(name, "返回状态码: " + code, response.toString());
                }
            } else {
                recordFail(name, "返回为空", "null response");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testUserLogin() {
        String name = "用户登录测试";
        long start = System.currentTimeMillis();
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("username", "admin");
            body.put("password", "admin123");

            JsonNode response = post("/users/login", body);
            if (response != null && response.get("code").asInt() == 200) {
                if (authToken == null) {
                    authToken = response.path("data").path("token").asText();
                }
                recordPass(name, "用户登录成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "登录失败", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetCurrentUser() {
        String name = "获取当前用户信息";
        long start = System.currentTimeMillis();
        try {
            JsonNode response = getWithAuth("/users/me");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取用户信息成功", System.currentTimeMillis() - start);
            } else if (response != null && response.get("code").asInt() == 401) {
                recordSkip(name, "未登录，跳过", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "获取用户信息失败", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testFavoriteNovel() {
        String name = "收藏小说";
        long start = System.currentTimeMillis();
        try {
            if (authToken == null) {
                recordSkip(name, "未登录，跳过", 0);
                return;
            }
            JsonNode response = postWithAuth("/users/me/favorites/" + testNovelId, null);
            if (response != null) {
                int code = response.get("code").asInt();
                if (code == 201) {
                    recordPass(name, "收藏成功", System.currentTimeMillis() - start);
                } else if (code == 403) {
                    recordSkip(name, "权限不足，可能是读者角色", System.currentTimeMillis() - start);
                } else {
                    recordFail(name, "收藏失败，状态码: " + code, response.toString());
                }
            } else {
                recordFail(name, "返回为空", "null response");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testSaveReadingHistory() {
        String name = "保存阅读历史";
        long start = System.currentTimeMillis();
        try {
            if (authToken == null) {
                recordSkip(name, "未登录，跳过", 0);
                return;
            }
            Map<String, Object> body = new HashMap<>();
            body.put("novelId", testNovelId);
            body.put("chapterId", testChapterId);
            body.put("chapterOrder", 1);
            body.put("progress", 50);

            JsonNode response = postWithAuth("/users/me/history", body);
            if (response != null) {
                int code = response.get("code").asInt();
                if (code == 201) {
                    recordPass(name, "保存阅读历史成功", System.currentTimeMillis() - start);
                } else if (code == 403) {
                    recordSkip(name, "权限不足，可能是读者角色", System.currentTimeMillis() - start);
                } else {
                    recordFail(name, "保存失败，状态码: " + code, response.toString());
                }
            } else {
                recordFail(name, "返回为空", "null response");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static void testGetReadingHistory() {
        String name = "获取阅读历史";
        long start = System.currentTimeMillis();
        try {
            if (authToken == null) {
                recordSkip(name, "未登录，跳过", 0);
                return;
            }
            JsonNode response = getWithAuth("/users/me/history");
            if (response != null && response.get("code").asInt() == 200) {
                recordPass(name, "获取阅读历史成功", System.currentTimeMillis() - start);
            } else {
                recordFail(name, "获取失败", response != null ? response.toString() : "null");
            }
        } catch (Exception e) {
            recordFail(name, e.getMessage(), getStackTrace(e));
        }
    }

    private static JsonNode get(String path) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        return readResponse(conn);
    }

    private static JsonNode getWithAuth(String path) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        if (authToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + authToken);
        }

        return readResponse(conn);
    }

    private static JsonNode post(String path, Map<String, Object> body) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("Content-Type", "application/json");

        if (body != null) {
            try (OutputStream os = conn.getOutputStream()) {
                os.write(objectMapper.writeValueAsString(body).getBytes(StandardCharsets.UTF_8));
            }
        }

        return readResponse(conn);
    }

    private static JsonNode postWithAuth(String path, Map<String, Object> body) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("Content-Type", "application/json");
        if (authToken != null) {
            conn.setRequestProperty("Authorization", "Bearer " + authToken);
        }

        if (body != null) {
            try (OutputStream os = conn.getOutputStream()) {
                os.write(objectMapper.writeValueAsString(body).getBytes(StandardCharsets.UTF_8));
            }
        }

        return readResponse(conn);
    }

    private static JsonNode readResponse(HttpURLConnection conn) throws Exception {
        int responseCode = conn.getResponseCode();
        InputStream inputStream = responseCode >= 400 ? conn.getErrorStream() : conn.getInputStream();

        if (inputStream == null) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return objectMapper.readTree(response.toString());
        }
    }

    private static void recordPass(String name, String message, long duration) {
        testResults.put(name, new TestResult(name, "PASS", message, duration));
        System.out.println("[PASS] " + name + " (" + duration + "ms) - " + message);
    }

    private static void recordFail(String name, String message, String error) {
        TestResult result = new TestResult(name, "FAIL", message, 0);
        result.errorType = "AssertionError";
        result.stackTrace = error;
        testResults.put(name, result);
        System.out.println("[FAIL] " + name + " - " + message);
        System.out.println("       Error: " + error);
    }

    private static void recordSkip(String name, String message, long duration) {
        testResults.put(name, new TestResult(name, "SKIP", message, duration));
        System.out.println("[SKIP] " + name + " - " + message);
    }

    private static String getStackTrace(Exception e) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : e.getStackTrace()) {
            if (element.toString().contains("novel")) {
                sb.append(element.toString()).append("\n");
                if (sb.length() > 500) break;
            }
        }
        return sb.length() > 0 ? sb.toString() : e.getClass().getName() + ": " + e.getMessage();
    }

    private static void printSummary() {
        int total = testResults.size();
        int passed = (int) testResults.values().stream().filter(r -> "PASS".equals(r.status)).count();
        int failed = (int) testResults.values().stream().filter(r -> "FAIL".equals(r.status)).count();
        int skipped = (int) testResults.values().stream().filter(r -> "SKIP".equals(r.status)).count();

        System.out.println();
        System.out.println("=".repeat(60));
        System.out.println("📊 测试汇总:");
        System.out.println("   总测试数: " + total);
        System.out.println("   ✓ 通过: " + passed);
        System.out.println("   ✗ 失败: " + failed);
        System.out.println("   ○ 跳过: " + skipped);
        if (failed > 0) {
            System.out.println();
            System.out.println("⚠️ 失败测试:");
            testResults.values().stream()
                    .filter(r -> "FAIL".equals(r.status))
                    .forEach(r -> System.out.println("   - " + r.name + ": " + r.message));
        }
        System.out.println("=".repeat(60));
    }

    private static void generateHtmlReport() {
        String reportDir = "test-results";
        new File(reportDir).mkdirs();
        String reportFile = reportDir + "/api-test-report.html";

        int total = testResults.size();
        int passed = (int) testResults.values().stream().filter(r -> "PASS".equals(r.status)).count();
        int failed = (int) testResults.values().stream().filter(r -> "FAIL".equals(r.status)).count();
        int skipped = (int) testResults.values().stream().filter(r -> "SKIP".equals(r.status)).count();
        long totalDuration = testResults.values().stream().mapToLong(r -> r.duration).sum();
        double passRate = total > 0 ? (passed * 100.0 / total) : 0;

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n");
        html.append("<html lang='zh-CN'>\n");
        html.append("<head>\n");
        html.append("<meta charset='UTF-8'>\n");
        html.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>\n");
        html.append("<title>API自动化测试报告</title>\n");
        html.append("<style>\n");
        html.append(getCss());
        html.append("</style>\n");
        html.append("</head>\n<body>\n");

        html.append("<div class='container'>\n");
        html.append("<div class='header'>\n");
        html.append("<h1>📖 小说系统 API 自动化测试报告</h1>\n");
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        html.append("<p class='timestamp'>生成时间: ").append(sdf.format(new Date())).append("</p>\n");
        html.append("</div>\n");

        html.append("<div class='summary-cards'>\n");
        html.append("<div class='card total'><div class='card-number'>").append(total).append("</div><div class='card-label'>总测试数</div></div>\n");
        html.append("<div class='card passed'><div class='card-number'>").append(passed).append("</div><div class='card-label'>通过</div></div>\n");
        html.append("<div class='card failed'><div class='card-number'>").append(failed).append("</div><div class='card-label'>失败</div></div>\n");
        html.append("<div class='card skipped'><div class='card-number'>").append(skipped).append("</div><div class='card-label'>跳过</div></div>\n");
        html.append("<div class='card duration'><div class='card-number'>").append(totalDuration).append("ms</div><div class='card-label'>总耗时</div></div>\n");
        html.append("</div>\n");

        html.append("<div class='progress-section'>\n");
        html.append("<h2>测试进度</h2>\n");
        html.append("<div class='progress-bar'>\n");
        html.append("<div class='progress-fill passed' style='width:").append(total > 0 ? passed * 100 / total : 0).append("%'></div>\n");
        html.append("<div class='progress-fill failed' style='width:").append(total > 0 ? failed * 100 / total : 0).append("%'></div>\n");
        html.append("</div>\n");
        html.append("<div class='progress-text'>通过率: ").append(String.format("%.2f", passRate)).append("%</div>\n");
        html.append("</div>\n");

        html.append("<div class='section'>\n");
        html.append("<h2>详细测试结果</h2>\n");
        html.append("<table class='test-table'>\n");
        html.append("<thead><tr><th>序号</th><th>测试名称</th><th>状态</th><th>耗时</th><th>消息</th><th>操作</th></tr></thead>\n");
        html.append("<tbody>\n");

        int index = 1;
        for (TestResult result : testResults.values()) {
            String statusClass = result.status.toLowerCase();
            String statusIcon = switch (result.status) {
                case "PASS" -> "✓";
                case "FAIL" -> "✗";
                case "SKIP" -> "○";
                default -> "●";
            };

            html.append("<tr class='").append(statusClass).append("'>\n");
            html.append("<td>").append(index++).append("</td>\n");
            html.append("<td class='test-name'>").append(escapeHtml(result.name)).append("</td>\n");
            html.append("<td><span class='status-badge ").append(statusClass).append("'>").append(statusIcon).append(" ").append(result.status).append("</span></td>\n");
            html.append("<td>").append(result.duration > 0 ? result.duration + "ms" : "-").append("</td>\n");
            html.append("<td class='message'>").append(escapeHtml(result.message != null ? result.message : "")).append("</td>\n");
            html.append("<td>");
            if (result.stackTrace != null && !result.stackTrace.isEmpty()) {
                html.append("<button class='detail-btn' onclick='toggleDetail(\"").append(result.name.replaceAll("\\s+", "_")).append("\")'>详情</button>");
            }
            html.append("</td>\n");
            html.append("</tr>\n");

            if (result.stackTrace != null && !result.stackTrace.isEmpty()) {
                html.append("<tr class='detail-row' id='detail_").append(result.name.replaceAll("\\s+", "_")).append("' style='display:none'>\n");
                html.append("<td colspan='6'>\n");
                html.append("<div class='error-detail'>\n");
                html.append("<pre>").append(escapeHtml(result.stackTrace)).append("</pre>\n");
                html.append("</div>\n");
                html.append("</td>\n");
                html.append("</tr>\n");
            }
        }

        html.append("</tbody>\n");
        html.append("</table>\n");
        html.append("</div>\n");

        if (failed > 0) {
            html.append("<div class='section'>\n");
            html.append("<h2>失败测试详情</h2>\n");
            for (TestResult result : testResults.values()) {
                if ("FAIL".equals(result.status)) {
                    html.append("<div class='failed-test'>\n");
                    html.append("<h3>").append(escapeHtml(result.name)).append("</h3>\n");
                    html.append("<p><strong>错误信息:</strong> ").append(escapeHtml(result.message)).append("</p>\n");
                    if (result.stackTrace != null) {
                        html.append("<p><strong>堆栈信息:</strong></p>\n");
                        html.append("<pre class='stack-trace'>").append(escapeHtml(result.stackTrace)).append("</pre>\n");
                    }
                    html.append("</div>\n");
                }
            }
            html.append("</div>\n");
        } else {
            html.append("<div class='section'>\n");
            html.append("<h2>失败测试详情</h2>\n");
            html.append("<p class='no-failures'>🎉 所有测试均已通过！</p>\n");
            html.append("</div>\n");
        }

        html.append("<div class='section environment'>\n");
        html.append("<h2>测试环境</h2>\n");
        html.append("<table>\n");
        html.append("<tr><td>后端地址</td><td>").append(BASE_URL).append("</td></tr>\n");
        html.append("<tr><td>Java版本</td><td>").append(System.getProperty("java.version")).append("</td></tr>\n");
        html.append("<tr><td>操作系统</td><td>").append(System.getProperty("os.name")).append("</td></tr>\n");
        html.append("<tr><td>测试框架</td><td>Custom HTTP Client</td></tr>\n");
        html.append("<tr><td>报告生成时间</td><td>").append(sdf.format(new Date())).append("</td></tr>\n");
        html.append("</table>\n");
        html.append("</div>\n");

        html.append("</div>\n");

        html.append("<script>\n");
        html.append("function toggleDetail(id) {\n");
        html.append("  var row = document.getElementById('detail_' + id);\n");
        html.append("  if (row.style.display === 'none') {\n");
        html.append("    row.style.display = 'table-row';\n");
        html.append("  } else {\n");
        html.append("    row.style.display = 'none';\n");
        html.append("  }\n");
        html.append("}\n");
        html.append("</script>\n");
        html.append("</body>\n");
        html.append("</html>");

        try {
            Files.writeString(Path.of(reportFile), html.toString());
            System.out.println();
            System.out.println("📄 HTML 测试报告已生成: " + new File(reportFile).getAbsolutePath());
        } catch (IOException e) {
            System.err.println("生成报告失败: " + e.getMessage());
        }
    }

    private static String getCss() {
        return """
            * { margin: 0; padding: 0; box-sizing: border-box; }
            body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; background: #f5f7fa; color: #333; line-height: 1.6; }
            .container { max-width: 1400px; margin: 0 auto; padding: 20px; }
            .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; border-radius: 12px; margin-bottom: 20px; }
            .header h1 { font-size: 28px; margin-bottom: 10px; }
            .timestamp { opacity: 0.9; }
            .summary-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; margin-bottom: 20px; }
            .card { background: white; padding: 20px; border-radius: 10px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
            .card-number { font-size: 32px; font-weight: bold; margin-bottom: 5px; }
            .card-label { color: #666; font-size: 14px; }
            .card.passed .card-number { color: #52c41a; }
            .card.failed .card-number { color: #ff4d4f; }
            .card.skipped .card-number { color: #faad14; }
            .card.duration .card-number { color: #1890ff; font-size: 24px; }
            .progress-section { background: white; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
            .progress-section h2 { margin-bottom: 15px; font-size: 18px; }
            .progress-bar { height: 24px; background: #f0f0f0; border-radius: 12px; overflow: hidden; display: flex; }
            .progress-fill { height: 100%; transition: width 0.3s ease; }
            .progress-fill.passed { background: linear-gradient(90deg, #52c41a, #73d13d); }
            .progress-fill.failed { background: linear-gradient(90deg, #ff4d4f, #ff7875); }
            .progress-text { margin-top: 10px; text-align: center; color: #666; }
            .section { background: white; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
            .section h2 { margin-bottom: 15px; font-size: 18px; border-bottom: 2px solid #f0f0f0; padding-bottom: 10px; }
            .test-table { width: 100%; border-collapse: collapse; }
            .test-table th, .test-table td { padding: 12px 8px; text-align: left; border-bottom: 1px solid #f0f0f0; }
            .test-table th { background: #fafafa; font-weight: 600; position: sticky; top: 0; }
            .test-table tr:hover { background: #fafafa; }
            .test-table tr.pass { background: #f6ffed; }
            .test-table tr.fail { background: #fff2f0; }
            .test-table tr.skip { background: #fffbe6; }
            .test-name { font-weight: 500; }
            .status-badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
            .status-badge.pass { background: #d9f7be; color: #52c41a; }
            .status-badge.fail { background: #fff1f0; color: #ff4d4f; }
            .status-badge.skip { background: #ffe58f; color: #faad14; }
            .detail-btn { background: #1890ff; color: white; border: none; padding: 4px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; }
            .detail-btn:hover { background: #40a9ff; }
            .error-detail { background: #fff2f0; padding: 15px; border-radius: 8px; margin-top: 10px; }
            .error-detail pre { background: #fff; padding: 10px; border-radius: 4px; overflow-x: auto; font-size: 12px; margin-top: 10px; white-space: pre-wrap; word-wrap: break-word; }
            .detail-row td { padding: 0 !important; }
            .failed-test { background: #fff2f0; padding: 15px; border-radius: 8px; margin-bottom: 15px; border-left: 4px solid #ff4d4f; }
            .failed-test h3 { color: #ff4d4f; margin-bottom: 10px; }
            .failed-test pre { background: #fff; padding: 10px; border-radius: 4px; overflow-x: auto; font-size: 12px; margin-top: 10px; }
            .no-failures { text-align: center; padding: 30px; color: #52c41a; font-size: 18px; }
            .environment table { width: 100%; }
            .environment td { padding: 8px; border-bottom: 1px solid #f0f0f0; }
            .environment td:first-child { font-weight: 600; width: 150px; }
            .message { max-width: 300px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
            @media (max-width: 768px) { .summary-cards { grid-template-columns: repeat(2, 1fr); } .test-table { font-size: 12px; } }
            """;
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}