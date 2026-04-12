package com.novel.integration;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class CommunityIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("评论接口 /novels/{novelId}/comments")
    class CommentTests {

        @Test
        @DisplayName("发表评论 - 需要登录")
        void testAddCommentWithToken() {
            Long novelId = getFirstNovelId();
            Map<String, Object> body = new HashMap<>();
            body.put("content", "集成测试评论_" + System.currentTimeMillis());

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/novels/{novelId}/comments", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(201));
        }

        @Test
        @DisplayName("发表评论 - 未登录返回401")
        void testAddCommentWithoutToken() {
            Long novelId = getFirstNovelId();
            Map<String, Object> body = new HashMap<>();
            body.put("content", "未登录评论");

            requestWithoutToken()
                    .body(body)
                    .when()
                    .post("/novels/{novelId}/comments", novelId)
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("发表评论 - 内容为空校验")
        void testAddCommentEmptyContent() {
            Long novelId = getFirstNovelId();
            Map<String, Object> body = new HashMap<>();
            body.put("content", "");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/novels/{novelId}/comments", novelId)
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("发表回复评论")
        void testAddReplyComment() {
            Long novelId = getFirstNovelId();

            Map<String, Object> addBody = new HashMap<>();
            addBody.put("content", "父评论_" + System.currentTimeMillis());
            Response addResponse = requestWithToken(userToken)
                    .body(addBody)
                    .when()
                    .post("/novels/{novelId}/comments", novelId);

            if (addResponse.getStatusCode() == 200 && addResponse.jsonPath().getInt("code") == 201) {
                Map<String, Object> replyBody = new HashMap<>();
                replyBody.put("content", "回复评论_" + System.currentTimeMillis());
                replyBody.put("parentId", 1);

                requestWithToken(userToken)
                        .body(replyBody)
                        .when()
                        .post("/novels/{novelId}/comments", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(201));
            }
        }

        @Test
        @DisplayName("获取评论列表 - 分页")
        void testGetCommentsWithPagination() {
            Long novelId = getFirstNovelId();

            given()
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("sort", "desc")
                    .when()
                    .get("/novels/{novelId}/comments", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取评论列表 - 分页边界page=0")
        void testGetCommentsPageZero() {
            Long novelId = getFirstNovelId();

            given()
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .when()
                    .get("/novels/{novelId}/comments", novelId)
                    .then()
                    .statusCode(200);
        }

        @Test
        @DisplayName("获取评论列表 - 超大页码")
        void testGetCommentsLargePage() {
            Long novelId = getFirstNovelId();

            given()
                    .queryParam("page", 9999)
                    .queryParam("size", 10)
                    .when()
                    .get("/novels/{novelId}/comments", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("点赞评论 - 需要登录")
        void testLikeComment() {
            requestWithToken(userToken)
                    .when()
                    .post("/novels/{novelId}/comments/{commentId}/like", 1, 1)
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("点赞评论 - 未登录返回401")
        void testLikeCommentWithoutToken() {
            requestWithoutToken()
                    .when()
                    .post("/novels/{novelId}/comments/{commentId}/like", 1, 1)
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("取消点赞 - 需要登录")
        void testUnlikeComment() {
            requestWithToken(userToken)
                    .when()
                    .delete("/novels/{novelId}/comments/{commentId}/like", 1, 1)
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("删除评论 - 需要登录")
        void testDeleteComment() {
            requestWithToken(userToken)
                    .when()
                    .delete("/novels/{novelId}/comments/{commentId}", 1, 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("获取评论回复列表")
        void testGetCommentReplies() {
            Long novelId = getFirstNovelId();

            given()
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/novels/{novelId}/comments/{commentId}/replies", novelId, 1)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("收藏接口 /users/me/favorites")
    class FavoriteTests {

        @Test
        @DisplayName("添加收藏 - 需要登录")
        void testAddFavorite() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .when()
                    .post("/users/me/favorites/{novelId}", novelId)
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("添加收藏 - 未登录返回401")
        void testAddFavoriteWithoutToken() {
            Long novelId = getFirstNovelId();

            requestWithoutToken()
                    .when()
                    .post("/users/me/favorites/{novelId}", novelId)
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("取消收藏 - 需要登录")
        void testRemoveFavorite() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .when()
                    .delete("/users/me/favorites/{novelId}", novelId)
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("检查收藏状态")
        void testCheckFavoriteStatus() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .when()
                    .get("/users/me/favorites/{novelId}/status", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", notNullValue());
        }

        @Test
        @DisplayName("获取收藏列表 - 分页")
        void testGetFavorites() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/favorites")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取收藏列表 - 分页边界")
        void testGetFavoritesPageZero() {
            requestWithToken(userToken)
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/favorites")
                    .then()
                    .statusCode(200);
        }
    }

    @Nested
    @DisplayName("阅读历史接口 /users/me/history")
    class ReadingHistoryTests {

        @Test
        @DisplayName("保存阅读历史 - 需要登录")
        void testSaveReadingHistory() {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            Map<String, Object> body = new HashMap<>();
            body.put("novelId", novelId);
            body.put("chapterId", chapterId);
            body.put("chapterOrder", 1);
            body.put("progress", 50);

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/users/me/history")
                    .then()
                    .statusCode(200)
                    .body("code", is(201));
        }

        @Test
        @DisplayName("保存阅读历史 - 未登录返回401")
        void testSaveReadingHistoryWithoutToken() {
            Map<String, Object> body = new HashMap<>();
            body.put("novelId", 1);
            body.put("chapterId", 1);
            body.put("chapterOrder", 1);

            requestWithoutToken()
                    .body(body)
                    .when()
                    .post("/users/me/history")
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("保存阅读历史 - 缺少必要参数")
        void testSaveReadingHistoryMissingParams() {
            Map<String, Object> body = new HashMap<>();
            body.put("novelId", 1);

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/users/me/history")
                    .then()
                    .statusCode(200)
                    .body("code", is(400));
        }

        @Test
        @DisplayName("获取阅读历史 - 分页")
        void testGetReadingHistory() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/history")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取阅读进度")
        void testGetReadingProgress() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .when()
                    .get("/users/me/history/{novelId}", novelId)
                    .then()
                    .statusCode(200);
        }

        @Test
        @DisplayName("获取阅读统计")
        void testGetReadingStats() {
            requestWithToken(userToken)
                    .when()
                    .get("/users/me/stats")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("反馈接口 /feedbacks")
    class FeedbackTests {

        @Test
        @DisplayName("创建反馈 - 需要登录")
        void testCreateFeedback() {
            Map<String, Object> body = new HashMap<>();
            body.put("type", "BUG");
            body.put("targetId", 1);
            body.put("targetTitle", "测试目标");
            body.put("content", "集成测试反馈_" + System.currentTimeMillis());

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/feedbacks")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("创建反馈 - 内容为空校验")
        void testCreateFeedbackEmptyContent() {
            Map<String, Object> body = new HashMap<>();
            body.put("type", "BUG");
            body.put("targetId", 1);
            body.put("targetTitle", "测试目标");
            body.put("content", "");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/feedbacks")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("创建反馈 - 未登录返回401")
        void testCreateFeedbackWithoutToken() {
            Map<String, Object> body = new HashMap<>();
            body.put("type", "BUG");
            body.put("targetId", 1);
            body.put("targetTitle", "测试");
            body.put("content", "测试内容");

            requestWithoutToken()
                    .body(body)
                    .when()
                    .post("/feedbacks")
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("获取我的反馈列表")
        void testGetMyFeedbacks() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/feedbacks/my")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }
}
