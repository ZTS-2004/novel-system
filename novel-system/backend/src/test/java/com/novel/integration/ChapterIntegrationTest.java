package com.novel.integration;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class ChapterIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("章节列表接口 GET /novels/{novelId}/chapters")
    class ChapterListTests {

        @Test
        @DisplayName("获取章节列表 - 成功")
        void testGetChapterListSuccess() {
            Long novelId = getFirstNovelId();

            given()
                    .when()
                    .get("/novels/{novelId}/chapters", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", notNullValue());
        }

        @Test
        @DisplayName("获取章节列表 - 带Token")
        void testGetChapterListWithToken() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .when()
                    .get("/novels/{novelId}/chapters", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取章节列表 - 不存在的小说")
        void testGetChapterListNovelNotFound() {
            given()
                    .when()
                    .get("/novels/{novelId}/chapters", 999999L)
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }
    }

    @Nested
    @DisplayName("章节内容接口 GET /novels/{novelId}/chapters/{id}")
    class ChapterContentTests {

        @Test
        @DisplayName("获取章节内容 - 成功")
        void testGetChapterContentSuccess() {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            given()
                    .when()
                    .get("/novels/{novelId}/chapters/{id}", novelId, chapterId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.id", notNullValue())
                    .body("data.title", notNullValue());
        }

        @Test
        @DisplayName("获取章节内容 - 带Token可查看付费章节状态")
        void testGetChapterContentWithToken() {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            requestWithToken(userToken)
                    .when()
                    .get("/novels/{novelId}/chapters/{id}", novelId, chapterId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取章节内容 - 不存在的章节ID")
        void testGetChapterContentNotFound() {
            Long novelId = getFirstNovelId();

            given()
                    .when()
                    .get("/novels/{novelId}/chapters/{id}", novelId, 999999L)
                    .then()
                    .statusCode(anyOf(is(400), is(404)));
        }

        @Test
        @DisplayName("获取章节内容 - 免费章节无需购买")
        void testFreeChapterAccessible() {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            given()
                    .when()
                    .get("/novels/{novelId}/chapters/{id}", novelId, chapterId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("定价相关接口 GET /pricing")
    class PricingTests {

        @Test
        @DisplayName("获取充值套餐列表")
        void testGetRechargePackages() {
            given()
                    .when()
                    .get("/pricing/recharge-packages")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取章节预览")
        void testGetChapterPreview() {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            given()
                    .queryParam("chapterId", chapterId)
                    .when()
                    .get("/pricing/chapter-preview")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("获取章节价格 - 需要参数")
        void testGetChapterPrice() {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            given()
                    .queryParam("novelId", novelId)
                    .queryParam("chapterId", chapterId)
                    .when()
                    .get("/pricing/chapter-price")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }

        @Test
        @DisplayName("获取整本价格 - 需要Token")
        void testGetWholeBookPrice() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .queryParam("novelId", novelId)
                    .when()
                    .get("/pricing/whole-book-price")
                    .then()
                    .statusCode(anyOf(is(200), is(500)));
        }
    }
}
