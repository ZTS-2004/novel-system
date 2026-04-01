package com.novel.common;

import com.novel.common.enums.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    @DisplayName("成功响应 - 无数据")
    void testSuccessWithoutData() {
        Result<Void> result = Result.success();
        
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
    }

    @Test
    @DisplayName("成功响应 - 有数据")
    void testSuccessWithData() {
        String data = "test data";
        Result<String> result = Result.success(data);
        
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertEquals(data, result.getData());
    }

    @Test
    @DisplayName("成功响应 - 自定义消息")
    void testSuccessWithMessage() {
        String data = "test data";
        Result<String> result = Result.success("自定义成功消息", data);
        
        assertEquals(200, result.getCode());
        assertEquals("自定义成功消息", result.getMessage());
        assertEquals(data, result.getData());
    }

    @Test
    @DisplayName("创建资源响应")
    void testCreated() {
        String data = "new resource";
        Result<String> result = Result.created(data);
        
        assertEquals(201, result.getCode());
        assertEquals("资源创建成功", result.getMessage());
        assertEquals(data, result.getData());
    }

    @Test
    @DisplayName("无内容响应")
    void testNoContent() {
        Result<Void> result = Result.noContent();
        
        assertEquals(204, result.getCode());
    }

    @Test
    @DisplayName("错误响应 - 仅消息")
    void testErrorWithMessage() {
        Result<Void> result = Result.error("系统错误");
        
        assertEquals(500, result.getCode());
        assertEquals("系统错误", result.getMessage());
    }

    @Test
    @DisplayName("错误响应 - 自定义错误码")
    void testErrorWithCodeAndMessage() {
        Result<Void> result = Result.error(400, "参数错误");
        
        assertEquals(400, result.getCode());
        assertEquals("参数错误", result.getMessage());
    }

    @Test
    @DisplayName("错误响应 - ErrorCode枚举")
    void testErrorWithErrorCode() {
        Result<Void> result = Result.error(ErrorCode.VALIDATION_ERROR);
        
        assertEquals(ErrorCode.VALIDATION_ERROR.getCode(), result.getCode());
        assertEquals(ErrorCode.VALIDATION_ERROR.getMessage(), result.getMessage());
    }
}
