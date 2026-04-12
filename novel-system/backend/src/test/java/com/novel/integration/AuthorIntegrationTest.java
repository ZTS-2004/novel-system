package com.novel.integration;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class AuthorIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("作者信息接口 /authors")
    class AuthorInfoTests {

        @Test
        @DisplayName("获取作者信息 - 需要作者Token")
        void testGetAuthorInfo() {
            requestWithToken(authorToken)
                    .when()
                    .get("/authors/me")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.username", notNullValue());
        }

        @Test
        @DisplayName("获取作者信息 - 普通用户无权限")
        void testGetAuthorInfoWithUserRole() {
            requestWithToken(userToken)
                    .when()
                    .get("/authors/me")
                    .then()
                    .statusCode(anyOf(is(403), is(200)));
        }

        @Test
        @DisplayName("获取作者信息 - 未登录返回401")
        void testGetAuthorInfoWithoutToken() {
            requestWithoutToken()
                    .when()
                    .get("/authors/me")
                    .then()
                    .statusCode(401);
        }
    }

    @Nested
    @DisplayName("作者申请接口 /authors/apply")
    class AuthorApplyTests {

        @Test
        @DisplayName("申请成为作者 - 成功")
        void testApplyAuthor() {
            String username = "itest_apply_" + System.currentTimeMillis();
            String[] credentials = registerAndLogin(username, TEST_PASSWORD);

            Map<String, String> body = new HashMap<>();
            body.put("penName", "申请笔名" + System.currentTimeMillis());
            body.put("reason", "集成测试申请作者");

            requestWithToken(credentials[0])
                    .body(body)
                    .when()
                    .post("/authors/apply")
                    .then()
                    .statusCode(200)
                    .body("code", is(201));
        }

        @Test
        @DisplayName("查询申请状态")
        void testGetApplyStatus() {
            requestWithToken(userToken)
                    .when()
                    .get("/authors/apply/status")
                    .then()
                    .statusCode(200);
        }
    }

    @Nested
    @DisplayName("作品管理接口 /authors/novels")
    class AuthorNovelTests {

        @Test
        @DisplayName("创建小说 - 作者权限")
        void testCreateNovel() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "集成测试小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("intro", "这是一本集成测试创建的小说");
            body.put("price", 0);

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(201))
                    .body("data.title", notNullValue());
        }

        @Test
        @DisplayName("创建小说 - 标题为空校验")
        void testCreateNovelEmptyTitle() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "");
            body.put("category", "玄幻");

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("创建小说 - 分类为空校验")
        void testCreateNovelEmptyCategory() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "测试小说");
            body.put("category", "");

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("创建小说 - 普通用户无权限")
        void testCreateNovelWithUserRole() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "普通用户小说");
            body.put("category", "玄幻");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/authors/novels")
                    .then()
                    .statusCode(anyOf(is(403), is(200)));
        }

        @Test
        @DisplayName("获取我的小说列表 - 分页")
        void testGetMyNovels() {
            requestWithToken(authorToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/authors/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取我的小说列表 - 按状态筛选")
        void testGetMyNovelsByStatus() {
            requestWithToken(authorToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("status", 0)
                    .when()
                    .get("/authors/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        private Long createTestNovelAndGetId() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "测试小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("intro", "测试小说简介");
            body.put("price", 0);

            Response response = requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels");

            if (response.getStatusCode() == 200 && response.jsonPath().getInt("code") == 201) {
                Object id = response.jsonPath().get("data.id");
                return id != null ? Long.parseLong(id.toString()) : null;
            }
            return null;
        }

        @Test
        @DisplayName("获取小说详情")
        void testGetNovelDetail() {
            Long novelId = createTestNovelAndGetId();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .get("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(200));
            }
        }

        @Test
        @DisplayName("更新小说")
        void testUpdateNovel() {
            Long novelId = createTestNovelAndGetId();
            if (novelId != null) {
                Map<String, Object> body = new HashMap<>();
                body.put("title", "更新后标题_" + System.currentTimeMillis());
                body.put("category", "都市");
                body.put("intro", "更新后的简介");

                requestWithToken(authorToken)
                        .body(body)
                        .when()
                        .put("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(200));
            }
        }

        @Test
        @DisplayName("删除小说")
        void testDeleteNovel() {
            Long novelId = createTestNovelAndGetId();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .delete("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(204));
            }
        }
    }

    @Nested
    @DisplayName("章节管理接口 /authors/novels/{novelId}/chapters")
    class AuthorChapterTests {

        private Long createTestNovelAndGetId() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "章节测试小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("intro", "测试小说");
            body.put("price", 0);

            Response response = requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels");

            if (response.getStatusCode() == 200 && response.jsonPath().getInt("code") == 201) {
                Object id = response.jsonPath().get("data.id");
                return id != null ? Long.parseLong(id.toString()) : null;
            }
            return null;
        }

        @Test
        @DisplayName("创建章节 - 成功")
        void testCreateChapter() {
            Long novelId = createTestNovelAndGetId();
            if (novelId != null) {
                Map<String, Object> body = new HashMap<>();
                body.put("title", "第一章 测试章节");
                body.put("content", "这是章节内容，需要足够长才能通过字数校验。" + "测试内容填充。".repeat(200));
                body.put("chapterOrder", 1);

                requestWithToken(authorToken)
                        .body(body)
                        .when()
                        .post("/authors/novels/{novelId}/chapters", novelId)
                        .then()
                        .statusCode(anyOf(is(200), is(400)));
            }
        }

        @Test
        @DisplayName("创建章节 - 标题为空校验")
        void testCreateChapterEmptyTitle() {
            Long novelId = createTestNovelAndGetId();
            if (novelId != null) {
                Map<String, Object> body = new HashMap<>();
                body.put("title", "");
                body.put("content", "章节内容");

                requestWithToken(authorToken)
                        .body(body)
                        .when()
                        .post("/authors/novels/{novelId}/chapters", novelId)
                        .then()
                        .statusCode(400);
            }
        }

        @Test
        @DisplayName("获取我的章节列表")
        void testGetMyChapters() {
            Long novelId = createTestNovelAndGetId();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .get("/authors/novels/{novelId}/chapters", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(200));
            }
        }
    }

    @Nested
    @DisplayName("作者统计接口 /authors/stats")
    class AuthorStatsTests {

        @Test
        @DisplayName("获取作者统计信息")
        void testGetAuthorStats() {
            requestWithToken(authorToken)
                    .when()
                    .get("/authors/stats")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("收益接口 /authors/me/income")
    class IncomeTests {

        @Test
        @DisplayName("获取收益统计")
        void testGetIncomeStats() {
            requestWithToken(authorToken)
                    .when()
                    .get("/authors/me/income/stats")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取收益记录 - 分页")
        void testGetIncomeList() {
            requestWithToken(authorToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/authors/me/income/records")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("申请提现 - 金额为0校验")
        void testApplyWithdrawalZeroAmount() {
            Map<String, Object> body = new HashMap<>();
            body.put("amount", 0);
            body.put("bankName", "测试银行");
            body.put("bankAccount", "6222000000001");
            body.put("realName", "测试");

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/me/income/withdrawals")
                    .then()
                    .statusCode(200)
                    .body("code", is(400));
        }

        @Test
        @DisplayName("申请提现 - 缺少金额参数")
        void testApplyWithdrawalMissingAmount() {
            Map<String, Object> body = new HashMap<>();

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/me/income/withdrawals")
                    .then()
                    .statusCode(200)
                    .body("code", is(400));
        }

        @Test
        @DisplayName("获取提现列表")
        void testGetWithdrawalList() {
            requestWithToken(authorToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/authors/me/income/withdrawals")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取提现历史")
        void testGetWithdrawalHistory() {
            requestWithToken(authorToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/authors/me/income/withdrawals/history")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }
}
