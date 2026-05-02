package com.novel.service;

/**
 * 登录安全服务接口
 * 负责登录失败次数限制和账号锁定机制
 */
public interface LoginSecurityService {

    /**
     * 检查账号是否被锁定
     * @param username 用户名
     * @return true-已锁定，false-未锁定
     */
    boolean isAccountLocked(String username);

    /**
     * 记录登录失败
     * @param username 用户名
     */
    void recordLoginFailure(String username);

    /**
     * 清除登录失败记录（登录成功时调用）
     * @param username 用户名
     */
    void clearLoginFailure(String username);

    /**
     * 获取剩余锁定时间（分钟）
     * @param username 用户名
     * @return 剩余锁定时间（分钟）
     */
    long getRemainingLockTime(String username);
}
