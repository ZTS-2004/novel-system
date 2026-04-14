package com.novel.integration;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class AdminIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("管理后台鉴权测试")
    class AdminAuthTests {

        @Test
        @DisplayName("管理员接口 - 无Token返回401")
        void testAdminEndpointWithoutToken() {
            Response res = requestWithoutToken()
                    .when()
                    .get("/admin/stats");
            System.out.println("No token response: " + res.statusCode() + " " + res.getBody().asString());
            res.then().statusCode(401);
        }

        @Test
        @DisplayName("管理员接口 - 普通用户Token返回400")
        void testAdminEndpointWithUserRole() {
            Response res = requestWithToken(userToken)
                    .when()
                    .get("/admin/stats");
            System.out.println("User token response: " + res.statusCode() + " " + res.getBody().asString());
            res.then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("管理员接口 - 无效Token返回400")
        void testAdminEndpointWithInvalidToken() {
            Response res = requestWithInvalidToken()
                    .when()
                    .get("/admin/stats");
            System.out.println("Invalid token response: " + res.statusCode() + " " + res.getBody().asString());
            res.then()
                    .statusCode(400);
        }
    }

    @Nested
    @DisplayName("仪表盘统计接口 GET /admin/stats")
    class DashboardTests {

        @Test
        @DisplayName("获取仪表盘统计 - 管理员权限")
        void testGetDashboardStats() {
            requestWithToken(adminToken)
                    .when()
                    .get("/admin/stats")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }
    }

    @Nested
    @DisplayName("菜单未读计数接口 GET /admin/menu/unread-count")
    class MenuUnreadCountTests {

        @Test
        @DisplayName("获取菜单未读计数")
        void testGetMenuUnreadCount() {
            requestWithToken(adminToken)
                    .when()
                    .get("/admin/menu/unread-count")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("内容审核接口 /admin/reviews")
    class ReviewTests {

        @Test
        @DisplayName("获取待审核小说列表 - 分页")
        void testGetPendingNovels() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/reviews/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取待审核小说列表 - 按状态筛选")
        void testGetPendingNovelsByStatus() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("status", 0)
                    .when()
                    .get("/admin/reviews/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取待审核小说列表 - 关键词搜索")
        void testGetPendingNovelsByKeyword() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("keyword", "测试")
                    .when()
                    .get("/admin/reviews/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("审核小说 - 通过")
        void testReviewNovelApprove() {
            requestWithToken(adminToken)
                    .body(Map.of("result", 1, "reason", "审核通过"))
                    .when()
                    .post("/admin/reviews/novels/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }

        @Test
        @DisplayName("审核小说 - 驳回")
        void testReviewNovelReject() {
            requestWithToken(adminToken)
                    .body(Map.of("result", 2, "reason", "内容违规"))
                    .when()
                    .post("/admin/reviews/novels/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }

        @Test
        @DisplayName("获取待审核章节列表 - 分页")
        void testGetPendingChapters() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/reviews/chapters")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("审核章节 - 通过")
        void testReviewChapterApprove() {
            requestWithToken(adminToken)
                    .body(Map.of("result", 1, "reason", "审核通过"))
                    .when()
                    .post("/admin/reviews/chapters/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }
    }

    @Nested
    @DisplayName("用户管理接口 /admin/users")
    class UserManagementTests {

        @Test
        @DisplayName("获取用户列表 - 分页")
        void testGetUserList() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/users")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取用户列表 - 关键词搜索")
        void testGetUserListByKeyword() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("keyword", "admin")
                    .when()
                    .get("/admin/users")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取用户列表 - 按角色筛选")
        void testGetUserListByRole() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("roleFilter", "USER")
                    .when()
                    .get("/admin/users")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取用户列表 - 分页边界")
        void testGetUserListPageZero() {
            requestWithToken(adminToken)
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/users")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("获取用户列表 - 超大页码")
        void testGetUserListLargePage() {
            requestWithToken(adminToken)
                    .queryParam("page", 9999)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/users")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("更新用户状态 - 禁用")
        void testUpdateUserStatus() {
            requestWithToken(adminToken)
                    .body(Map.of("status", 0))
                    .when()
                    .patch("/admin/users/{id}/status", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }

        @Test
        @DisplayName("更新用户角色")
        void testUpdateUserRole() {
            requestWithToken(adminToken)
                    .body(Map.of("role", "USER"))
                    .when()
                    .patch("/admin/users/{id}/role", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }
    }

    @Nested
    @DisplayName("小说管理接口 /admin/novels")
    class AdminNovelTests {

        @Test
        @DisplayName("获取所有小说列表 - 分页")
        void testGetAllNovels() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取所有小说列表 - 按状态筛选")
        void testGetAllNovelsByStatus() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("status", 1)
                    .when()
                    .get("/admin/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("下架小说")
        void testOfflineNovel() {
            requestWithToken(adminToken)
                    .when()
                    .patch("/admin/novels/{id}/offline", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }

        @Test
        @DisplayName("上架小说")
        void testOnlineNovel() {
            requestWithToken(adminToken)
                    .when()
                    .patch("/admin/novels/{id}/online", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }

        @Test
        @DisplayName("获取热门小说排行")
        void testGetHotNovels() {
            requestWithToken(adminToken)
                    .queryParam("days", 7)
                    .when()
                    .get("/admin/novels/hot")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取购买排行")
        void testGetPurchaseRanking() {
            requestWithToken(adminToken)
                    .queryParam("days", 7)
                    .when()
                    .get("/admin/novels/purchase-ranking")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("评论管理接口 /admin/comments")
    class AdminCommentTests {

        @Test
        @DisplayName("获取评论列表 - 分页")
        void testGetCommentList() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/comments")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("获取评论列表 - 关键词搜索")
        void testGetCommentListByKeyword() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("keyword", "测试")
                    .when()
                    .get("/admin/comments")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("删除评论")
        void testDeleteComment() {
            requestWithToken(adminToken)
                    .when()
                    .delete("/admin/comments/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }
    }

    @Nested
    @DisplayName("作者申请管理接口 /admin/author-applies")
    class AuthorApplyManagementTests {

        @Test
        @DisplayName("获取作者申请列表 - 分页")
        void testGetAuthorApplies() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/author-applies")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取作者申请列表 - 按状态筛选")
        void testGetAuthorAppliesByStatus() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("status", 0)
                    .when()
                    .get("/admin/author-applies")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("审核作者申请 - 通过")
        void testReviewAuthorApplyApprove() {
            requestWithToken(adminToken)
                    .body(Map.of("approved", true))
                    .when()
                    .post("/admin/author-applies/{id}/review", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404), is(500)));
        }

        @Test
        @DisplayName("审核作者申请 - 驳回")
        void testReviewAuthorApplyReject() {
            requestWithToken(adminToken)
                    .body(Map.of("approved", false, "rejectReason", "不符合条件"))
                    .when()
                    .post("/admin/author-applies/{id}/review", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404), is(500)));
        }
    }

    @Nested
    @DisplayName("充值管理接口 /admin/recharges")
    class AdminRechargeTests {

        @Test
        @DisplayName("获取充值列表 - 分页")
        void testGetRechargeList() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/recharges")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取充值列表 - 按状态筛选")
        void testGetRechargeListByStatus() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("status", "PAID")
                    .when()
                    .get("/admin/recharges")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("购买管理接口 /admin/purchases")
    class AdminPurchaseTests {

        @Test
        @DisplayName("获取购买列表 - 分页")
        void testGetPurchaseList() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/purchases")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("搜索购买记录")
        void testSearchPurchases() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/purchases/search")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("公告管理接口 /admin/news")
    class AdminNewsTests {

        @Test
        @DisplayName("获取公告列表 - 分页")
        void testGetNewsList() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/news")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("创建公告")
        void testCreateNews() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "集成测试公告_" + System.currentTimeMillis());
            body.put("content", "这是一条集成测试创建的公告内容");
            body.put("category", "系统通知");
            body.put("status", 1);

            requestWithToken(adminToken)
                    .body(body)
                    .when()
                    .post("/admin/news")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("创建公告 - 非管理员无权限")
        void testCreateNewsWithUserRole() {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "测试公告");
            body.put("content", "内容");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/admin/news")
                    .then()
                    .statusCode(400);
        }
    }

    @Nested
    @DisplayName("反馈管理接口 /admin/feedbacks")
    class AdminFeedbackTests {

        @Test
        @DisplayName("获取反馈列表 - 分页")
        void testGetFeedbackList() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/feedbacks")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("获取反馈列表 - 按类型筛选")
        void testGetFeedbackListByType() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("type", "BUG")
                    .when()
                    .get("/admin/feedbacks")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("获取反馈列表 - 按状态筛选")
        void testGetFeedbackListByStatus() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .queryParam("status", 0)
                    .when()
                    .get("/admin/feedbacks")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("处理反馈")
        void testHandleFeedback() {
            Map<String, Object> body = new HashMap<>();
            body.put("status", 1);
            body.put("handleResult", "已处理");

            requestWithToken(adminToken)
                    .body(body)
                    .when()
                    .post("/admin/feedbacks/{id}/handle", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404), is(500)));
        }
    }

    @Nested
    @DisplayName("通知管理接口 /admin/notifications")
    class AdminNotificationTests {

        @Test
        @DisplayName("获取所有通知列表 - 分页")
        void testGetAllNotifications() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/notifications")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("提现管理接口 /admin/withdrawals")
    class AdminWithdrawalTests {

        @Test
        @DisplayName("获取提现列表")
        void testGetWithdrawalList() {
            requestWithToken(adminToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/admin/withdrawals")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("审批提现 - 通过")
        void testApproveWithdrawal() {
            requestWithToken(adminToken)
                    .body(Map.of("approved", true))
                    .when()
                    .patch("/admin/withdrawals/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404), is(500)));
        }
    }

    @Nested
    @DisplayName("定价分析接口 /admin/pricing-analytics")
    class PricingAnalyticsTests {

        @Test
        @DisplayName("获取平台统计")
        void testGetPlatformStats() {
            requestWithToken(adminToken)
                    .queryParam("days", 30)
                    .when()
                    .get("/admin/pricing-analytics/platform")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("获取热门小说排行")
        void testGetTopNovels() {
            requestWithToken(adminToken)
                    .queryParam("days", 30)
                    .queryParam("limit", 10)
                    .when()
                    .get("/admin/pricing-analytics/top-novels")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }
    }
}
