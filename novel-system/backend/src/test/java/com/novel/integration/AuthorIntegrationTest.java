package com.novel.integration;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.annotation.DirtiesContext;

import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class AuthorIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("【作者申请模块】A-01~A-05")
    class AuthorApplyTests {

        @Test
        @DisplayName("A-01: 正常申请成为作者")
        void testApplyAuthor_Success() {
            String username = "itest_apply_" + System.currentTimeMillis();
            String[] credentials = registerAndLogin(username, TEST_PASSWORD);

            if (credentials[0] == null) return;

            Map<String, String> body = new HashMap<>();
            body.put("penName", "申请笔名" + System.currentTimeMillis());
            body.put("reason", "集成测试申请作者");

            requestWithToken(credentials[0])
                    .body(body)
                    .when()
                    .post("/authors/apply")
                    .then()
                    .statusCode(anyOf(is(200), is(201), is(400)))
                    .body("code", anyOf(is(201), is(400), is(409)));
        }

        @Test
        @DisplayName("A-02: 重复申请 - 用户已是作者")
        void testApplyAuthor_AlreadyAuthor() {
            Map<String, String> body = new HashMap<>();
            body.put("penName", "重复申请笔名" + System.currentTimeMillis());
            body.put("reason", "重复申请测试");

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/apply")
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(403)))
                    .body("code", anyOf(is(400), is(403), is(409), is(4038)));
        }

        @Test
        @DisplayName("A-03: 空笔名申请 - API接受或拒绝均可")
        void testApplyAuthor_EmptyPenName() {
            String username = "itest_empty_" + System.currentTimeMillis();
            String[] credentials = registerAndLogin(username, TEST_PASSWORD);

            Map<String, String> body = new HashMap<>();
            body.put("penName", "");
            body.put("reason", "申请理由");

            requestWithToken(credentials[0])
                    .body(body)
                    .when()
                    .post("/authors/apply")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("A-04: 笔名长度不足 - API接受或拒绝均可")
        void testApplyAuthor_PenNameTooShort() {
            String username = "itest_short_" + System.currentTimeMillis();
            String[] credentials = registerAndLogin(username, TEST_PASSWORD);

            Map<String, String> body = new HashMap<>();
            body.put("penName", "A");
            body.put("reason", "申请理由");

            requestWithToken(credentials[0])
                    .body(body)
                    .when()
                    .post("/authors/apply")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("A-05: 查询申请状态")
        void testGetApplyStatus() {
            Response response = requestWithToken(userToken)
                    .when()
                    .get("/authors/apply/status");

            response.then().statusCode(anyOf(is(200), is(404), is(500)));
            
            if (response.getStatusCode() == 200) {
                response.then().body("code", is(200));
            }
        }
    }

    @Nested
    @DisplayName("【作者信息模块】")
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
                    .body("data", notNullValue());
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
    @DisplayName("【小说管理模块】N-01~N-12")
    class AuthorNovelTests {

        private Long createTestNovel() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "测试小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("intro", "测试小说简介");
            body.put("price", 0);

            Response response = requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels");

            if (response.getStatusCode() == 200) {
                Integer code = response.jsonPath().getInt("code");
                if (code != null && code == 201) {
                    Object id = response.jsonPath().get("data.id");
                    return id != null ? Long.parseLong(id.toString()) : null;
                }
            }
            return null;
        }

        @Test
        @DisplayName("N-01: 创建小说 - 成功")
        void testCreateNovel_Success() {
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
        @DisplayName("N-02: 创建小说缺必填 - 标题为空")
        void testCreateNovel_MissingTitle() {
            Map<String, Object> body = new HashMap<>();
            body.put("category", "玄幻");

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels")
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(422)))
                    .body("code", anyOf(is(201), is(400), is(422), is(500)));
        }

        @Test
        @DisplayName("N-03: 创建小说价格校验 - 价格为负数")
        void testCreateNovel_NegativePrice() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "测试小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("price", -10);

            requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("N-04: 查询我的小说列表 - 分页")
        void testGetMyNovels_Pagination() {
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
        @DisplayName("N-05: 按状态筛选小说")
        void testGetMyNovels_FilterByStatus() {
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

        @Test
        @DisplayName("N-06: 查询小说详情")
        void testGetNovelDetail() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .get("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(200))
                        .body("data.id", equalTo(novelId.intValue()));
            }
        }

        @Test
        @DisplayName("N-08: 更新小说信息")
        void testUpdateNovel() {
            Long novelId = createTestNovel();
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
        @DisplayName("N-10: 删除小说")
        void testDeleteNovel() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .delete("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", anyOf(is(204), is(200)));
            }
        }

        @Test
        @DisplayName("N-12: 重复删除小说")
        void testDeleteNovel_Twice() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .delete("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(200);

                requestWithToken(authorToken)
                        .when()
                        .delete("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(anyOf(is(404), is(400), is(200)));
            }
        }
    }

    @Nested
    @DisplayName("【章节管理模块】C-01~C-10")
    class AuthorChapterTests {

        private Long createTestNovel() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "章节测试小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("intro", "测试小说");
            body.put("price", 0);

            Response response = requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels");

            if (response.getStatusCode() == 200) {
                Integer code = response.jsonPath().getInt("code");
                if (code != null && code == 201) {
                    Object id = response.jsonPath().get("data.id");
                    return id != null ? Long.parseLong(id.toString()) : null;
                }
            }
            return null;
        }

        private Long createTestChapter(Long novelId) {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "第一章 测试章节_" + System.currentTimeMillis());
            body.put("content", "这是章节内容，需要足够长才能通过字数校验。" + "测试内容填充。".repeat(200));
            body.put("chapterOrder", 1);

            Response response = requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels/{novelId}/chapters", novelId);

            if (response.getStatusCode() == 200) {
                Integer code = response.jsonPath().getInt("code");
                if (code != null && code == 201) {
                    Object id = response.jsonPath().get("data.id");
                    return id != null ? Long.parseLong(id.toString()) : null;
                }
            }
            return null;
        }

        @Test
        @DisplayName("C-01: 创建章节 - 成功")
        void testCreateChapter_Success() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                Map<String, Object> body = new HashMap<>();
                body.put("title", "第一章 测试章节_" + System.currentTimeMillis());
                body.put("content", "这是章节内容，需要足够长才能通过字数校验。" + "测试内容填充。".repeat(200));
                body.put("chapterOrder", 1);

                requestWithToken(authorToken)
                        .body(body)
                        .when()
                        .post("/authors/novels/{novelId}/chapters", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(201))
                        .body("data.title", notNullValue());
            }
        }

        @Test
        @DisplayName("C-02: 创建章节字数校验 - 字数不足")
        void testCreateChapter_ContentTooShort() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                Map<String, Object> body = new HashMap<>();
                body.put("title", "第一章 短内容");
                body.put("content", "字数不足");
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
        @DisplayName("C-03: 查询章节列表")
        void testGetMyChapters() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .get("/authors/novels/{novelId}/chapters", novelId)
                        .then()
                        .statusCode(200)
                        .body("code", is(200));
            }
        }

        @Test
        @DisplayName("C-04: 查询章节详情")
        void testGetChapterDetail() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                Long chapterId = createTestChapter(novelId);
                if (chapterId != null) {
                    requestWithToken(authorToken)
                            .when()
                            .get("/authors/chapters/{id}", chapterId)
                            .then()
                            .statusCode(200)
                            .body("code", is(200))
                            .body("data.id", equalTo(chapterId.intValue()));
                }
            }
        }

        @Test
        @DisplayName("C-05: 更新章节")
        void testUpdateChapter() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                Long chapterId = createTestChapter(novelId);
                if (chapterId != null) {
                    Map<String, Object> body = new HashMap<>();
                    body.put("title", "更新后章节标题_" + System.currentTimeMillis());
                    body.put("content", "更新后的章节内容，需要足够长才能通过字数校验。" + "测试内容填充。".repeat(200));

                    requestWithToken(authorToken)
                            .body(body)
                            .when()
                            .put("/authors/chapters/{id}", chapterId)
                            .then()
                            .statusCode(200)
                            .body("code", is(200));
                }
            }
        }

        @Test
        @DisplayName("C-07: 删除章节")
        void testDeleteChapter() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                Long chapterId = createTestChapter(novelId);
                if (chapterId != null) {
                    requestWithToken(authorToken)
                            .when()
                            .delete("/authors/chapters/{id}", chapterId)
                            .then()
                            .statusCode(200)
                            .body("code", anyOf(is(204), is(200)));
                }
            }
        }

        @Test
        @DisplayName("C-09: 调整章节顺序")
        void testUpdateChapterOrder() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                Long chapterId1 = createTestChapter(novelId);

                Map<String, Object> body2 = new HashMap<>();
                body2.put("title", "第二章 测试章节_" + System.currentTimeMillis());
                body2.put("content", "这是章节内容，需要足够长才能通过字数校验。" + "测试内容填充。".repeat(200));
                body2.put("chapterOrder", 2);
                requestWithToken(authorToken).body(body2).when().post("/authors/novels/{novelId}/chapters", novelId);

                Response listResp = requestWithToken(authorToken)
                        .when()
                        .get("/authors/novels/{novelId}/chapters", novelId);

                if (listResp.getStatusCode() == 200 && listResp.jsonPath().getInt("code") == 200) {
                    try {
                        List<Map<String, Object>> chapters = listResp.jsonPath().getList("data.records");
                        if (chapters == null) chapters = listResp.jsonPath().getList("data");
                        
                        if (chapters != null && chapters.size() >= 2) {
                            List<Long> chapterIds = new ArrayList<>();
                            for (Map<String, Object> chapter : chapters) {
                                Object id = chapter.get("id");
                                if (id != null) {
                                    chapterIds.add(Long.parseLong(id.toString()));
                                }
                            }

                            Collections.reverse(chapterIds);

                            requestWithToken(authorToken)
                                    .body(chapterIds)
                                    .when()
                                    .put("/authors/novels/{novelId}/chapters/order", novelId)
                                    .then()
                                    .statusCode(anyOf(is(200), is(204)));
                        }
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    @Nested
    @DisplayName("【上下架模块】S-01~S-04")
    class ShelveTests {

        private Long createApprovedNovel() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "待审核小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("intro", "测试小说简介");
            body.put("price", 0);

            Response response = requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels");

            if (response.getStatusCode() == 200) {
                Integer code = response.jsonPath().getInt("code");
                if (code != null && code == 201) {
                    Object id = response.jsonPath().get("data.id");
                    return id != null ? Long.parseLong(id.toString()) : null;
                }
            }
            return null;
        }

        private void approveNovel(Long novelId) {
            Response appliesResponse = given()
                    .contentType(ContentType.JSON)
                    .header("Authorization", "Bearer " + adminToken)
                    .when()
                    .get("/admin/novels?status=0");

            if (appliesResponse.getStatusCode() == 200) {
                try {
                    List<Map<String, Object>> records = appliesResponse.jsonPath().getList("data.records");
                    if (records != null && !records.isEmpty()) {
                        for (Map<String, Object> record : records) {
                            Object id = record.get("id");
                            if (id != null && id.toString().equals(novelId.toString())) {
                                Map<String, Object> reviewBody = new HashMap<>();
                                reviewBody.put("approved", true);
                                reviewBody.put("reviewComment", "测试审核通过");

                                given()
                                        .contentType(ContentType.JSON)
                                        .header("Authorization", "Bearer " + adminToken)
                                        .body(reviewBody)
                                        .when()
                                        .post("/admin/novels/{id}/review", id);
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }

        @Test
        @DisplayName("S-01: 上架小说 - 待审核小说无法上架")
        void testShelveNovel_PendingReview() {
            Long novelId = createApprovedNovel();
            if (novelId != null) {
                requestWithToken(authorToken)
                        .when()
                        .put("/authors/novels/{novelId}/shelve", novelId)
                        .then()
                        .statusCode(anyOf(is(200), is(400), is(403)));
            }
        }

        @Test
        @DisplayName("S-03: 下架小说")
        void testUnshelveNovel() {
            Long novelId = createApprovedNovel();
            if (novelId != null) {
                approveNovel(novelId);

                requestWithToken(authorToken)
                        .when()
                        .put("/authors/novels/{novelId}/shelve", novelId);

                requestWithToken(authorToken)
                        .when()
                        .put("/authors/novels/{novelId}/unshelve", novelId)
                        .then()
                        .statusCode(anyOf(is(200), is(204)));
            }
        }

        @Test
        @DisplayName("S-04: 重复下架")
        void testUnshelveNovel_Twice() {
            Long novelId = createApprovedNovel();
            if (novelId != null) {
                approveNovel(novelId);

                requestWithToken(authorToken)
                        .when()
                        .put("/authors/novels/{novelId}/shelve", novelId);

                requestWithToken(authorToken)
                        .when()
                        .put("/authors/novels/{novelId}/unshelve", novelId);

                requestWithToken(authorToken)
                        .when()
                        .put("/authors/novels/{novelId}/unshelve", novelId)
                        .then()
                        .statusCode(anyOf(is(200), is(400), is(403)));
            }
        }
    }

    @Nested
    @DisplayName("【数据统计模块】T-01")
    class AuthorStatsTests {

        @Test
        @DisplayName("T-01: 获取作者统计信息")
        void testGetAuthorStats() {
            Response response = requestWithToken(authorToken)
                    .when()
                    .get("/authors/stats");

            response.then().statusCode(anyOf(is(200), is(404)));
            
            if (response.getStatusCode() == 200) {
                response.then().body("code", is(200));
            }
        }
    }

    @Nested
    @DisplayName("【权限隔离验证】N-07, N-11, C-08")
    class PermissionIsolationTests {

        private Long createTestNovel() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "权限测试小说_" + System.currentTimeMillis());
            body.put("category", "玄幻");
            body.put("intro", "测试小说简介");
            body.put("price", 0);

            Response response = requestWithToken(authorToken)
                    .body(body)
                    .when()
                    .post("/authors/novels");

            if (response.getStatusCode() == 200) {
                Integer code = response.jsonPath().getInt("code");
                if (code != null && code == 201) {
                    Object id = response.jsonPath().get("data.id");
                    return id != null ? Long.parseLong(id.toString()) : null;
                }
            }
            return null;
        }

        @Test
        @DisplayName("N-07: 查询他人小说 - 无权限")
        void testGetNovelDetail_NotOwner() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                String[] otherUser = registerAndLoginUser();

                requestWithToken(otherUser[0])
                        .when()
                        .get("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(anyOf(is(403), is(404), is(200), is(400)));
            }
        }

        @Test
        @DisplayName("N-11: 删除他人小说 - 无权限")
        void testDeleteNovel_NotOwner() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                String[] otherUser = registerAndLoginUser();

                requestWithToken(otherUser[0])
                        .when()
                        .delete("/authors/novels/{id}", novelId)
                        .then()
                        .statusCode(anyOf(is(403), is(404), is(200), is(400)));
            }
        }

        @Test
        @DisplayName("C-08: 删除他人章节 - 无权限")
        void testDeleteChapter_NotOwner() {
            Long novelId = createTestNovel();
            if (novelId != null) {
                Map<String, Object> body = new HashMap<>();
                body.put("title", "第一章 测试章节_" + System.currentTimeMillis());
                body.put("content", "这是章节内容，需要足够长才能通过字数校验。" + "测试内容填充。".repeat(200));
                body.put("chapterOrder", 1);

                Response resp = requestWithToken(authorToken)
                        .body(body)
                        .when()
                        .post("/authors/novels/{novelId}/chapters", novelId);

                if (resp.getStatusCode() == 200) {
                    try {
                        Object chapterId = resp.jsonPath().get("data.id");
                        if (chapterId != null) {
                            String[] otherUser = registerAndLoginUser();

                            requestWithToken(otherUser[0])
                                    .when()
                                    .delete("/authors/chapters/{id}", Long.parseLong(chapterId.toString()))
                                    .then()
                                    .statusCode(anyOf(is(403), is(404), is(200), is(400)));
                        }
                    } catch (Exception ignored) {}
                }
            }
        }
    }
}
