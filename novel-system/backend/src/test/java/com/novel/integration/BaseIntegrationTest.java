package com.novel.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static io.restassured.parsing.Parser.JSON;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class BaseIntegrationTest {

    @LocalServerPort
    private int port;

    protected String BASE_URL;
    protected static final String ADMIN_USERNAME = "admin";
    protected static final String ADMIN_PASSWORD = "admin123";
    protected static final String TEST_USERNAME_PREFIX = "itest_user_";
    protected static final String TEST_PASSWORD = "123456";

    protected String adminToken;
    protected String userToken;
    protected Long userUserId;
    protected String authorToken;
    protected Long authorUserId;

    private static final AtomicInteger userCounter = new AtomicInteger(0);
    private static boolean initialized = false;
    private static String staticAdminToken;
    private static String staticAuthorToken;
    private static Long staticAuthorUserId;
    private static String staticUserToken;
    private static Long staticUserUserId;

    @BeforeEach
    void setUp() {
        BASE_URL = "http://localhost:" + port + "/api";
        RestAssured.baseURI = BASE_URL;
        RestAssured.defaultParser = JSON;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        if (!initialized) {
            staticAdminToken = loginAs(ADMIN_USERNAME, ADMIN_PASSWORD);
            staticAuthorToken = loginAs("author1", TEST_PASSWORD);
            staticAuthorUserId = getUserIdFromToken(staticAuthorToken);
            staticUserToken = loginAs("reader1", TEST_PASSWORD);
            staticUserUserId = getUserIdFromToken(staticUserToken);
            initialized = true;
        }
        adminToken = staticAdminToken;
        authorToken = staticAuthorToken;
        authorUserId = staticAuthorUserId;
        userToken = staticUserToken;
        userUserId = staticUserUserId;
    }

    protected String loginAs(String username, String password) {
        Map<String, String> loginBody = new HashMap<>();
        loginBody.put("username", username);
        loginBody.put("password", password);

        Response response = given()
                .contentType(ContentType.JSON)
                .body(loginBody)
                .when()
                .post("/users/login");

        if (response.getStatusCode() == 200 && response.jsonPath().getInt("code") == 200) {
            return response.jsonPath().getString("data.token");
        }

        response = given()
                .contentType(ContentType.JSON)
                .body(loginBody)
                .when()
                .post("/admin/login");

        if (response.getStatusCode() == 200 && response.jsonPath().getInt("code") == 200) {
            return response.jsonPath().getString("data.token");
        }
        return null;
    }

    protected Long getUserIdFromToken(String token) {
        if (token == null) return 0L;
        try {
            Map<String, String> loginBody = new HashMap<>();
            loginBody.put("username", ADMIN_USERNAME);
            loginBody.put("password", ADMIN_PASSWORD);
            
            Response response = given()
                    .contentType(ContentType.JSON)
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/authors/me");

            if (response.getStatusCode() == 200) {
                Object id = response.jsonPath().get("data.id");
                return id != null ? Long.parseLong(id.toString()) : 0L;
            }
        } catch (Exception ignored) {}
        
        if ("author1".equals(getUsernameFromToken(token))) return 2L;
        if ("reader1".equals(getUsernameFromToken(token))) return 3L;
        if ("admin".equals(getUsernameFromToken(token))) return 1L;
        return 0L;
    }

    protected String getUsernameFromToken(String token) {
        if (token == null) return null;
        try {
            Response response = given()
                    .contentType(ContentType.JSON)
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .get("/authors/me");

            if (response.getStatusCode() == 200) {
                return response.jsonPath().getString("data.username");
            }
        } catch (Exception ignored) {}
        return null;
    }

    protected String[] registerAndLoginUser() {
        String username = TEST_USERNAME_PREFIX + "reader_" + System.currentTimeMillis() + "_" + userCounter.getAndIncrement();
        return registerAndLogin(username, TEST_PASSWORD);
    }

    protected String[] registerAndLoginAuthor() {
        String username = TEST_USERNAME_PREFIX + "author_" + System.currentTimeMillis() + "_" + userCounter.getAndIncrement();
        String[] credentials = registerAndLogin(username, TEST_PASSWORD);

        if (credentials[0] != null) {
            Long userId = Long.parseLong(credentials[1]);
            Map<String, String> applyBody = new HashMap<>();
            applyBody.put("penName", "测试作者" + System.currentTimeMillis());
            applyBody.put("reason", "集成测试自动申请");

            given()
                    .contentType(ContentType.JSON)
                    .header("Authorization", "Bearer " + credentials[0])
                    .body(applyBody)
                    .when()
                    .post("/authors/apply");

            if (adminToken != null) {
                Response appliesResponse = given()
                        .contentType(ContentType.JSON)
                        .header("Authorization", "Bearer " + adminToken)
                        .when()
                        .get("/admin/author-applies?status=0");

                if (appliesResponse.getStatusCode() == 200) {
                    try {
                        java.util.List<Map<String, Object>> records = appliesResponse.jsonPath().getList("data.records");
                        if (records != null && !records.isEmpty()) {
                            for (Map<String, Object> record : records) {
                                Object applyUserId = record.get("userId");
                                if (applyUserId != null && applyUserId.toString().equals(userId.toString())) {
                                    Object applyId = record.get("id");
                                    if (applyId != null) {
                                        Map<String, Object> reviewBody = new HashMap<>();
                                        reviewBody.put("approved", true);
                                        given()
                                                .contentType(ContentType.JSON)
                                                .header("Authorization", "Bearer " + adminToken)
                                                .body(reviewBody)
                                                .when()
                                                .post("/admin/author-applies/{id}/review", applyId);
                                    }
                                    break;
                                }
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        return credentials;
    }

    protected String[] registerAndLogin(String username, String password) {
        Map<String, String> registerBody = new HashMap<>();
        registerBody.put("username", username);
        registerBody.put("password", password);

        given()
                .contentType(ContentType.JSON)
                .body(registerBody)
                .when()
                .post("/users/register");

        Response loginResponse = given()
                .contentType(ContentType.JSON)
                .body(registerBody)
                .when()
                .post("/users/login");

        if (loginResponse.getStatusCode() == 200 && loginResponse.jsonPath().getInt("code") == 200) {
            String token = loginResponse.jsonPath().getString("data.token");
            Object userIdObj = loginResponse.jsonPath().get("data.user.id");
            String userId = userIdObj != null ? userIdObj.toString() : "0";
            return new String[]{token, userId};
        }
        return new String[]{null, "0"};
    }

    protected RequestSpecification requestWithToken(String token) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON);
    }

    protected RequestSpecification requestWithoutToken() {
        return given()
                .contentType(ContentType.JSON);
    }

    protected RequestSpecification requestWithInvalidToken() {
        return given()
                .header("Authorization", "Bearer invalid.token.here")
                .contentType(ContentType.JSON);
    }

    protected Long getFirstNovelId() {
        Response response = given()
                .when()
                .get("/novels?page=1&size=1");

        if (response.getStatusCode() == 200 && response.jsonPath().getInt("code") == 200) {
            java.util.List<Map<String, Object>> records = response.jsonPath().getList("data.records");
            if (records != null && !records.isEmpty()) {
                Object id = records.get(0).get("id");
                return id != null ? Long.parseLong(id.toString()) : 1L;
            }
        }
        return 1L;
    }

    protected Long getFirstChapterId(Long novelId) {
        Response response = given()
                .when()
                .get("/chapters?novelId=" + novelId + "&page=1&size=1");

        if (response.getStatusCode() == 200 && response.jsonPath().getInt("code") == 200) {
            java.util.List<Map<String, Object>> records = response.jsonPath().getList("data.records");
            if (records != null && !records.isEmpty()) {
                Object id = records.get(0).get("id");
                return id != null ? Long.parseLong(id.toString()) : 1L;
            }
        }
        return 1L;
    }
}
