package com.novel.integration;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class PaymentIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("钱包接口 /users/me/wallet")
    class WalletTests {

        @Test
        @DisplayName("查询余额 - 需要登录")
        void testGetBalance() {
            requestWithToken(userToken)
                    .when()
                    .get("/users/me/wallet/balance")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data", notNullValue());
        }

        @Test
        @DisplayName("查询余额 - 未登录返回401")
        void testGetBalanceWithoutToken() {
            requestWithoutToken()
                    .when()
                    .get("/users/me/wallet/balance")
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("查询余额详情")
        void testGetBalanceDetail() {
            requestWithToken(userToken)
                    .when()
                    .get("/users/me/wallet/balance/detail")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("充值 - 成功")
        void testRechargeSuccess() {
            Map<String, Object> body = new HashMap<>();
            body.put("amount", 10);

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/users/me/wallet/recharge")
                    .then()
                    .statusCode(200)
                    .body("code", is(201));
        }

        @Test
        @DisplayName("充值 - 金额为空校验")
        void testRechargeEmptyAmount() {
            Map<String, Object> body = new HashMap<>();

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/users/me/wallet/recharge")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("充值 - 未登录返回401")
        void testRechargeWithoutToken() {
            Map<String, Object> body = new HashMap<>();
            body.put("amount", 10);

            requestWithoutToken()
                    .body(body)
                    .when()
                    .post("/users/me/wallet/recharge")
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("确认充值 - 无效订单号")
        void testConfirmRechargeInvalidOrder() {
            requestWithToken(userToken)
                    .when()
                    .post("/users/me/wallet/recharge/{orderNo}/confirm", "INVALID_ORDER_NO")
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }

        @Test
        @DisplayName("充值记录列表 - 分页")
        void testGetRechargeList() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/wallet/recharges")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("充值记录列表 - 分页边界page=0")
        void testGetRechargeListPageZero() {
            requestWithToken(userToken)
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/wallet/recharges")
                    .then()
                    .statusCode(200);
        }
    }

    @Nested
    @DisplayName("购买接口 /users/me/purchases")
    class PurchaseTests {

        @Test
        @DisplayName("购买章节 - 需要登录")
        void testPurchaseWithToken() {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            Map<String, Object> body = new HashMap<>();
            body.put("novelId", novelId);
            body.put("chapterId", chapterId);
            body.put("purchaseType", 1);

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/users/me/purchases")
                    .then()
                    .statusCode(anyOf(is(200), is(400)));
        }

        @Test
        @DisplayName("购买章节 - 未登录返回401")
        void testPurchaseWithoutToken() {
            Map<String, Object> body = new HashMap<>();
            body.put("novelId", 1);
            body.put("chapterId", 1);

            requestWithoutToken()
                    .body(body)
                    .when()
                    .post("/users/me/purchases")
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("购买章节 - novelId为空校验")
        void testPurchaseMissingNovelId() {
            Map<String, Object> body = new HashMap<>();
            body.put("chapterId", 1);

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .post("/users/me/purchases")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("获取已购小说列表")
        void testGetPurchasedNovels() {
            requestWithToken(userToken)
                    .when()
                    .get("/users/me/purchases")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取购买历史 - 分页")
        void testGetPurchaseHistory() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/purchases/history")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取已购章节ID列表")
        void testGetPurchasedChapterIds() {
            Long novelId = getFirstNovelId();

            requestWithToken(userToken)
                    .when()
                    .get("/users/me/purchases/chapters/{novelId}", novelId)
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }
    }

    @Nested
    @DisplayName("订单接口 /users/me/orders")
    class OrderTests {

        @Test
        @DisplayName("获取用户订单列表 - 分页")
        void testGetUserOrders() {
            requestWithToken(userToken)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/orders")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取用户订单列表 - 按状态筛选")
        void testGetUserOrdersByStatus() {
            requestWithToken(userToken)
                    .queryParam("status", 1)
                    .queryParam("page", 1)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/orders")
                    .then()
                    .statusCode(200)
                    .body("code", is(200));
        }

        @Test
        @DisplayName("获取用户订单列表 - 分页边界")
        void testGetUserOrdersPageZero() {
            requestWithToken(userToken)
                    .queryParam("page", 0)
                    .queryParam("size", 10)
                    .when()
                    .get("/users/me/orders")
                    .then()
                    .statusCode(200);
        }

        @Test
        @DisplayName("获取订单详情 - 无效订单号")
        void testGetOrderDetailInvalid() {
            requestWithToken(userToken)
                    .when()
                    .get("/users/me/orders/{orderNo}", "INVALID_ORDER_12345")
                    .then()
                    .statusCode(anyOf(is(200), is(400), is(404)));
        }

        @Test
        @DisplayName("获取订单列表 - 未登录返回401")
        void testGetUserOrdersWithoutToken() {
            requestWithoutToken()
                    .when()
                    .get("/users/me/orders")
                    .then()
                    .statusCode(401);
        }
    }

    @Nested
    @DisplayName("并发支付扣费测试")
    class ConcurrentPaymentTests {

        @Test
        @DisplayName("并发充值 - 多线程同时充值")
        void testConcurrentRecharge() throws InterruptedException {
            int threadCount = 5;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount = new AtomicInteger(0);

            for (int i = 0; i < threadCount; i++) {
                final int index = i;
                executor.submit(() -> {
                    try {
                        Map<String, Object> body = new HashMap<>();
                        body.put("amount", 10);

                        Response response = requestWithToken(userToken)
                                .body(body)
                                .when()
                                .post("/users/me/wallet/recharge");

                        if (response.getStatusCode() == 200 && response.jsonPath().getInt("code") == 201) {
                            successCount.incrementAndGet();
                        } else {
                            failCount.incrementAndGet();
                        }
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(30, TimeUnit.SECONDS);
            executor.shutdown();

            System.out.println("并发充值结果: 成功=" + successCount.get() + ", 失败=" + failCount.get());
        }

        @Test
        @DisplayName("并发购买 - 多线程同时购买同一章节")
        void testConcurrentPurchase() throws InterruptedException {
            Long novelId = getFirstNovelId();
            Long chapterId = getFirstChapterId(novelId);

            int threadCount = 3;
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            CountDownLatch latch = new CountDownLatch(threadCount);
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount = new AtomicInteger(0);

            for (int i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    try {
                        Map<String, Object> body = new HashMap<>();
                        body.put("novelId", novelId);
                        body.put("chapterId", chapterId);
                        body.put("purchaseType", 1);

                        Response response = requestWithToken(userToken)
                                .body(body)
                                .when()
                                .post("/users/me/purchases");

                        int code = response.jsonPath().getInt("code");
                        if (code == 201) {
                            successCount.incrementAndGet();
                        } else {
                            failCount.incrementAndGet();
                        }
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    } finally {
                        latch.countDown();
                    }
                });
            }

            latch.await(30, TimeUnit.SECONDS);
            executor.shutdown();

            System.out.println("并发购买结果: 成功=" + successCount.get() + ", 失败=" + failCount.get());
        }
    }
}
