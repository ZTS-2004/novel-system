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

class AuthIntegrationTest extends BaseIntegrationTest {

    @Nested
    @DisplayName("用户注册接口 POST /users/register")
    class RegisterTests {

        @Test
        @DisplayName("注册成功 - 返回201和token")
        void testRegisterSuccess() {
            String username = "itest_reg_" + System.currentTimeMillis();
            Map<String, String> body = new HashMap<>();
            body.put("username", username);
            body.put("password", "123456");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/register")
                    .then()
                    .statusCode(200)
                    .body("code", is(201))
                    .body("data.token", notNullValue())
                    .body("data.user.username", is(username));
        }

        @Test
        @DisplayName("注册失败 - 用户名已存在")
        void testRegisterDuplicateUsername() {
            Map<String, String> body = new HashMap<>();
            body.put("username", "admin");
            body.put("password", "123456");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/register")
                    .then()
                    .statusCode(400)
                    .body("code", is(1006));
        }

        @Test
        @DisplayName("注册失败 - 用户名为空")
        void testRegisterEmptyUsername() {
            Map<String, String> body = new HashMap<>();
            body.put("username", "");
            body.put("password", "123456");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/register")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("注册失败 - 密码过短")
        void testRegisterShortPassword() {
            Map<String, String> body = new HashMap<>();
            body.put("username", "itest_short_pwd_" + System.currentTimeMillis());
            body.put("password", "12");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/register")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("注册失败 - 请求体为空")
        void testRegisterEmptyBody() {
            given()
                    .contentType(ContentType.JSON)
                    .body("{}")
                    .when()
                    .post("/users/register")
                    .then()
                    .statusCode(400);
        }
    }

    @Nested
    @DisplayName("用户登录接口 POST /users/login")
    class LoginTests {

        @Test
        @DisplayName("登录成功 - 返回200和token")
        void testLoginSuccess() {
            Map<String, String> body = new HashMap<>();
            body.put("username", ADMIN_USERNAME);
            body.put("password", ADMIN_PASSWORD);

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/login")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.token", notNullValue())
                    .body("data.user.username", is(ADMIN_USERNAME));
        }

        @Test
        @DisplayName("登录失败 - 用户名不存在")
        void testLoginUserNotFound() {
            Map<String, String> body = new HashMap<>();
            body.put("username", "nonexistent_user_" + System.currentTimeMillis());
            body.put("password", "123456");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/login")
                    .then()
                    .statusCode(400)
                    .body("code", is(1005));
        }

        @Test
        @DisplayName("登录失败 - 密码错误")
        void testLoginWrongPassword() {
            Map<String, String> body = new HashMap<>();
            body.put("username", ADMIN_USERNAME);
            body.put("password", "wrongpassword");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/login")
                    .then()
                    .statusCode(400)
                    .body("code", is(1001));
        }

        @Test
        @DisplayName("登录失败 - 缺少用户名")
        void testLoginMissingUsername() {
            Map<String, String> body = new HashMap<>();
            body.put("password", "123456");

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/users/login")
                    .then()
                    .statusCode(400);
        }
    }

    @Nested
    @DisplayName("管理员登录接口 POST /admin/login")
    class AdminLoginTests {

        @Test
        @DisplayName("管理员登录成功")
        void testAdminLoginSuccess() {
            Map<String, String> body = new HashMap<>();
            body.put("username", ADMIN_USERNAME);
            body.put("password", ADMIN_PASSWORD);

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/admin/login")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.token", notNullValue());
        }

        @Test
        @DisplayName("管理员登录失败 - 普通用户无法登录管理后台")
        void testAdminLoginWithUserRole() {
            String username = "itest_noadmin_" + System.currentTimeMillis();
            Map<String, String> regBody = new HashMap<>();
            regBody.put("username", username);
            regBody.put("password", TEST_PASSWORD);
            given().contentType(ContentType.JSON).body(regBody).post("/users/register");

            Map<String, String> body = new HashMap<>();
            body.put("username", username);
            body.put("password", TEST_PASSWORD);

            given()
                    .contentType(ContentType.JSON)
                    .body(body)
                    .when()
                    .post("/admin/login")
                    .then()
                    .statusCode(anyOf(is(400), is(403)));
        }
    }

    @Nested
    @DisplayName("获取当前用户 GET /users/me")
    class GetCurrentUserTests {

        @Test
        @DisplayName("获取当前用户 - 需要Token")
        void testGetCurrentUserWithToken() {
            requestWithToken(userToken)
                    .when()
                    .get("/users/me")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.username", notNullValue());
        }

        @Test
        @DisplayName("获取当前用户 - 无Token返回401")
        void testGetCurrentUserWithoutToken() {
            requestWithoutToken()
                    .when()
                    .get("/users/me")
                    .then()
                    .statusCode(401);
        }

        @Test
        @DisplayName("获取当前用户 - 无效Token返回401")
        void testGetCurrentUserWithInvalidToken() {
            requestWithInvalidToken()
                    .when()
                    .get("/users/me")
                    .then()
                    .statusCode(401);
        }
    }

    @Nested
    @DisplayName("刷新Token POST /users/refresh-token")
    class RefreshTokenTests {

        @Test
        @DisplayName("刷新Token成功")
        void testRefreshTokenSuccess() {
            requestWithToken(userToken)
                    .when()
                    .post("/users/refresh-token")
                    .then()
                    .statusCode(200)
                    .body("code", is(200))
                    .body("data.token", notNullValue());
        }

        @Test
        @DisplayName("刷新Token - 无Token返回401")
        void testRefreshTokenWithoutToken() {
            requestWithoutToken()
                    .when()
                    .post("/users/refresh-token")
                    .then()
                    .statusCode(401);
        }
    }

    @Nested
    @DisplayName("更新密码 PUT /users/password")
    class UpdatePasswordTests {

        @Test
        @DisplayName("更新密码 - 旧密码错误")
        void testUpdatePasswordWrongOldPassword() {
            Map<String, String> body = new HashMap<>();
            body.put("oldPassword", "wrongpassword");
            body.put("newPassword", "newpass123");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .put("/users/password")
                    .then()
                    .statusCode(anyOf(is(400), is(500)));
        }

        @Test
        @DisplayName("更新密码 - 新密码过短")
        void testUpdatePasswordShortNewPassword() {
            Map<String, String> body = new HashMap<>();
            body.put("oldPassword", TEST_PASSWORD);
            body.put("newPassword", "12");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .put("/users/password")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("更新密码 - 无Token返回401")
        void testUpdatePasswordWithoutToken() {
            Map<String, String> body = new HashMap<>();
            body.put("oldPassword", TEST_PASSWORD);
            body.put("newPassword", "newpass123");

            requestWithoutToken()
                    .body(body)
                    .when()
                    .put("/users/password")
                    .then()
                    .statusCode(401);
        }
    }

    @Nested
    @DisplayName("更新资料 PUT /users/me/profile")
    class UpdateProfileTests {

        @Test
        @DisplayName("更新用户资料成功")
        void testUpdateProfileSuccess() {
            Map<String, String> body = new HashMap<>();
            body.put("username", "测试昵称" + System.currentTimeMillis());

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .put("/users/me/profile")
                    .then()
                    .statusCode(200)
                    .body("code", is(204));
        }

        @Test
        @DisplayName("更新用户资料 - 无效邮箱格式")
        void testUpdateProfileInvalidEmail() {
            Map<String, String> body = new HashMap<>();
            body.put("email", "invalid-email");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .put("/users/me/profile")
                    .then()
                    .statusCode(400);
        }

        @Test
        @DisplayName("更新用户资料 - 无Token返回401")
        void testUpdateProfileWithoutToken() {
            Map<String, String> body = new HashMap<>();
            body.put("username", "test");

            requestWithoutToken()
                    .body(body)
                    .when()
                    .put("/users/me/profile")
                    .then()
                    .statusCode(401);
        }
    }

    @Nested
    @DisplayName("更新笔名 PUT /users/me/pen-name")
    class UpdatePenNameTests {

        @Test
        @DisplayName("更新笔名成功")
        void testUpdatePenNameSuccess() {
            Map<String, String> body = new HashMap<>();
            body.put("penName", "测试笔名" + System.currentTimeMillis());

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .put("/users/me/pen-name")
                    .then()
                    .statusCode(200)
                    .body("code", is(204));
        }

        @Test
        @DisplayName("更新笔名 - 笔名为空")
        void testUpdatePenNameEmpty() {
            Map<String, String> body = new HashMap<>();
            body.put("penName", "");

            requestWithToken(userToken)
                    .body(body)
                    .when()
                    .put("/users/me/pen-name")
                    .then()
                    .statusCode(200)
                    .body("code", is(400));
        }
    }
}
