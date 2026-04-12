package com.novel.integration;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class AiCustomerIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("AI对话接口 POST /ai/chat")
    class AiChatTests {

        @Test
        @DisplayName("AI对话 - 发送消息")
        void testAiChat() {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "你好，请问有什么热门小说推荐？");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/ai/chat")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("AI对话 - 带sessionId")
        void testAiChatWithSessionId() {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "推荐一些玄幻小说");
            body.put("sessionId", UUID.randomUUID().toString());

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/ai/chat")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("AI对话 - 消息为空")
        void testAiChatEmptyMessage() {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/ai/chat")
                    .then()
                    .statusCode(200)
                    .body("code", is(500));
        }

        @Test
        @DisplayName("AI对话 - 请求体为空")
        void testAiChatEmptyBody() {
            given()
                    .contentType(ContentType.JSON)
                    .body("{}")
                    .when()
                    .post("/ai/chat")
                    .then()
                    .statusCode(200)
                    .body("code", is(500));
        }
    }

    @Nested
    @DisplayName("AI扩写接口 POST /ai/expand")
    class AiExpandTests {

        @Test
        @DisplayName("AI扩写 - 发送请求")
        void testAiExpand() {
            Map<String, Object> body = new HashMap<>();
            body.put("context", "少年站在山巅，望着远方的云海...");
            body.put("prompt", "续写");
            body.put("length", 500);

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/ai/expand")
                    .then()
                    .statusCode(200);
        }

        @Test
        @DisplayName("AI扩写 - 前文内容为空")
        void testAiExpandEmptyContext() {
            Map<String, Object> body = new HashMap<>();
            body.put("context", "");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/ai/expand")
                    .then()
                    .statusCode(200)
                    .body("code", is(500));
        }

        @Test
        @DisplayName("AI扩写 - 请求体为空")
        void testAiExpandEmptyBody() {
            given()
                    .contentType(ContentType.JSON)
                    .body("{}")
                    .when()
                    .post("/ai/expand")
                    .then()
                    .statusCode(200)
                    .body("code", is(500));
        }
    }

    @Nested
    @DisplayName("AI配置接口 /ai/config")
    class AiConfigTests {

        @Test
        @DisplayName("获取AI配置列表 - 公开接口")
        void testGetAiConfigList() {
            given()
                    .when()
                    .get("/ai/config")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取默认AI配置 - 公开接口")
        void testGetDefaultAiConfig() {
            given()
                    .when()
                    .get("/ai/config/default")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("保存AI配置 - 需要管理员权限")
        void testSaveAiConfig() {
            Map<String, Object> body = new HashMap<>();
            body.put("name", "测试配置");
            body.put("provider", "openai");
            body.put("apiKey", "test-key");
            body.put("model", "gpt-3.5-turbo");

            requestWithToken(adminToken)
                    .body(body)
                    .when()
                    .post("/ai/config")
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(500)));
        }

        @Test
        @DisplayName("保存AI配置 - 非管理员无权限")
        void testSaveAiConfigWithUserRole() {
            Map<String, Object> body = new HashMap<>();
            body.put("name", "测试配置");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/ai/config")
                    .then()
                    .statusCode(403);
        }

        @Test
        @DisplayName("删除AI配置 - 需要管理员权限")
        void testDeleteAiConfig() {
            requestWithToken(adminToken)
                    .when()
                    .delete("/ai/config/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }
    }

    @Nested
    @DisplayName("客服对话接口 /customer")
    class CustomerServiceTests {

        @Test
        @DisplayName("开始客服会话")
        void testStartSession() {
            requestWithToken(userToken)
                    .when()
                    .post("/customer/session/start")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("客服对话 - 发送消息")
        void testCustomerChat() {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "请问如何充值？");
            body.put("sessionId", UUID.randomUUID().toString());

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/customer/chat")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("客服对话 - 未登录也可使用")
        void testCustomerChatWithoutToken() {
            Map<String, Object> body = new HashMap<>();
            body.put("message", "请问如何注册？");
            body.put("sessionId", UUID.randomUUID().toString());

            requestWithoutToken()
                    .body(body)
                    .when()
                    .post("/customer/chat")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取快捷回复列表 - 公开接口")
        void testGetQuickReplies() {
            given()
                    .when()
                    .get("/customer/quick-replies")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取快捷回复列表 - 关键词搜索")
        void testGetQuickRepliesWithKeyword() {
            given()
                    .queryParam("keyword", "充值")
                    .when()
                    .get("/customer/quick-replies")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取会话列表")
        void testGetConversations() {
            requestWithToken(userToken)
                    .when()
                    .get("/customer/conversations")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("关闭会话")
        void testCloseSession() {
            requestWithToken(userToken)
                    .queryParam("sessionId", "non-existent-session")
                    .when()
                    .post("/customer/close")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("转人工客服")
        void testTransferToAgent() {
            requestWithToken(userToken)
                    .queryParam("sessionId", "non-existent-session")
                    .queryParam("reason", "需要人工帮助")
                    .when()
                    .post("/customer/transfer")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("评价对话")
        void testRateConversation() {
            requestWithToken(userToken)
                    .queryParam("sessionId", "non-existent-session")
                    .queryParam("rating", 5)
                    .when()
                    .post("/customer/rate")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }
    }

    @Nested
    @DisplayName("通知接口 /notifications")
    class NotificationTests {

        @Test
        @DisplayName("获取公开通知列表 - 分页")
        void testGetPublishedNotifications() {
            given()
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/notifications/published")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取活跃通知列表")
        void testGetActiveNotifications() {
            given()
                    .when()
                    .get("/notifications/active")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取通知详情 - 不存在的ID")
        void testGetNotificationDetailNotFound() {
            given()
                    .when()
                    .get("/notifications/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(404)));
        }

        @Test
        @DisplayName("获取用户通知列表 - 需要登录")
        void testGetUserNotifications() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/notifications")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取未读通知数量 - 需要登录")
        void testGetUnreadCount() {
            requestWithToken(userToken)
                    .when()
                    .get("/users/me/notifications/unread-count")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("标记全部已读 - 需要登录")
        void testMarkAllAsRead() {
            requestWithToken(userToken)
                    .when()
                    .patch("/users/me/notifications/read-all")
                    .then()
                    .statusCode(200);
        }
    }

    @Nested
    @DisplayName("新闻接口 /news")
    class NewsTests {

        @Test
        @DisplayName("获取新闻列表 - 分页")
        void testGetNewsList() {
            given()
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/news")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取轮播新闻")
        void testGetCarouselNews() {
            given()
                    .queryParam("page", 1)
                    .queryParam("size", 5)
                    .when()
                    .get("/news/carousel")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }
}
