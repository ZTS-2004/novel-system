package com.novel.integration;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class NovelIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("小说列表接口 GET /novels")
    class NovelListTests {

        @Test
        @DisplayName("获取小说列表 - 默认分页")
        void testGetNovelListDefault() {
            given()
                    .when()
                    .get("/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.records", notNullValue())
                    .body("data.total", greaterThanOrEqualTo(0));
        }

        @Test
        @DisplayName("获取小说列表 - 自定义分页参数")
        void testGetNovelListWithPagination() {
            given()
                    .queryParam("page", 1)
                    .queryParam("size", 5)
                    .when()
                    .get("/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.records", notNullValue());
        }

        @Test
        @DisplayName("获取小说列表 - 按分类筛选")
        void testGetNovelListByCategory() {
            given()
                    .queryParam("category", "玄幻")
                    .when()
                    .get("/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取小说列表 - 分页边界page=0")
        void testGetNovelListPageZero() {
            given()
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .when()
                    .get("/novels")
                    .then()
                    .statusCode(200);
        }

        @Test
        @DisplayName("获取小说列表 - 超大页码page=9999")
        void testGetNovelListLargePage() {
            given()
                    .queryParam("page", 9999)
                    .queryParam("size", 10)
                    .when()
                    .get("/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.records", hasSize(lessThanOrEqualTo(10)));
        }

        @Test
        @DisplayName("获取小说列表 - 带Token获取个性化数据")
        void testGetNovelListWithToken() {
            requestWithToken(userToken)
                    .when()
                    .get("/novels")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("小说详情接口 GET /novels/{id}")
    class NovelDetailTests {

        @Test
        @DisplayName("获取小说详情 - 成功")
        void testGetNovelDetailSuccess() {
            Long novelId = getFirstNovelId();

            given()
                    .when()
                    .get("/novels/{id}", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.id", is(novelId.intValue()))
                    .body("data.title", notNullValue());
        }

        @Test
        @DisplayName("获取小说详情 - 不存在的ID")
        void testGetNovelDetailNotFound() {
            given()
                    .when()
                    .get("/novels/{id}", 999999L)
                    .then()
                    .statusCode(anyOf(is(400), is(404)));
        }

        @Test
        @DisplayName("获取小说详情 - 带Token")
        void testGetNovelDetailWithToken() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .when()
                    .get("/novels/{id}", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("检查上架条件 GET /novels/{id}/check-shelve")
    class CheckShelveTests {

        @Test
        @DisplayName("检查上架条件 - 成功")
        void testCheckShelveSuccess() {
            Long novelId = getFirstNovelId();

            given()
                    .when()
                    .get("/novels/{id}/check-shelve", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.canShelve", notNullValue());
        }
    }

    @Nested
    @DisplayName("热门小说接口 GET /novels/hot")
    class HotNovelsTests {

        @Test
        @DisplayName("获取热门小说 - 默认limit")
        void testGetHotNovelsDefault() {
            given()
                    .when()
                    .get("/novels/hot")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", notNullValue());
        }

        @Test
        @DisplayName("获取热门小说 - 自定义limit")
        void testGetHotNovelsWithLimit() {
            given()
                    .queryParam("limit", 5)
                    .when()
                    .get("/novels/hot")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", hasSize(lessThanOrEqualTo(5)));
        }
    }

    @Nested
    @DisplayName("最新小说接口 GET /novels/new")
    class NewNovelsTests {

        @Test
        @DisplayName("获取最新小说")
        void testGetNewNovels() {
            given()
                    .queryParam("limit", 10)
                    .when()
                    .get("/novels/new")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", notNullValue());
        }
    }

    @Nested
    @DisplayName("最近更新接口 GET /novels/recent")
    class RecentUpdateTests {

        @Test
        @DisplayName("获取最近更新列表")
        void testGetRecentUpdates() {
            given()
                    .queryParam("limit", 10)
                    .when()
                    .get("/novels/recent")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", notNullValue());
        }
    }

    @Nested
    @DisplayName("分类接口 GET /categories")
    class CategoryTests {

        @Test
        @DisplayName("获取小说分类列表")
        void testGetCategories() {
            given()
                    .when()
                    .get("/categories")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", notNullValue());
        }
    }

    @Nested
    @DisplayName("搜索接口 GET /search")
    class SearchTests {

        @Test
        @DisplayName("搜索小说 - 有关键词")
        void testSearchWithKeyword() {
            given()
                    .queryParam("keyword", "修仙")
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/search")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("搜索小说 - 空关键词")
        void testSearchEmptyKeyword() {
            given()
                    .queryParam("keyword", "")
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/search")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("搜索小说 - 无匹配结果")
        void testSearchNoResults() {
            given()
                    .queryParam("keyword", "zzz_no_match_zzz_" + System.currentTimeMillis())
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/search")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.total", is(0));
        }

        @Test
        @DisplayName("搜索小说 - 分页边界page=0")
        void testSearchPageZero() {
            given()
                    .queryParam("keyword", "修仙")
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .when()
                    .get("/search")
                    .then()
                    .statusCode(200);
        }
    }

    @Nested
    @DisplayName("推荐接口")
    class RecommendTests {

        @Test
        @DisplayName("获取用户推荐 - 需要Token")
        void testGetRecommendationsWithToken() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 5)
                    .when()
                    .get("/users/me/recommendations")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取相似小说")
        void testGetSimilarNovels() {
            Long novelId = getFirstNovelId();

            given()
                    .queryParam("limit", 5)
                    .when()
                    .get("/novels/{novelId}/similar", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取热门推荐")
        void testGetHotRecommendations() {
            given()
                    .queryParam("limit", 5)
                    .when()
                    .get("/recommendations/hot")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }
}
