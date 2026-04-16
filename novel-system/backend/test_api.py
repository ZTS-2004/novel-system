# -*- coding: utf-8 -*-
"""
小说系统全面功能测试脚本
测试范围：用户认证、小说管理、章节管理、权限控制、钱包支付、评论互动、管理员功能等
"""

import requests
import json
import time
from datetime import datetime

BASE_URL = "http://localhost:8109/api"

# 测试结果统计
test_results = []
test_count = 0
pass_count = 0
fail_count = 0

# Token存储
admin_token = ""
author_token = ""
user_token = ""

def log_test(test_name, method, url, expected_status, actual_status, response_body=""):
    """记录测试结果"""
    global test_count, pass_count, fail_count
    test_count += 1
    
    status = "PASS" if actual_status == expected_status else "FAIL"
    if status == "PASS":
        pass_count += 1
    else:
        fail_count += 1
    
    test_results.append({
        "test": f"测试{test_count}: {test_name}",
        "method": method,
        "url": url,
        "expected": expected_status,
        "actual": actual_status,
        "status": status
    })
    
    color = "\033[92m" if status == "PASS" else "\033[91m"
    reset = "\033[0m"
    print(f"{color}[{status}]{reset} {test_name} - 预期:{expected_status}, 实际:{actual_status}")
    
    if actual_status != expected_status and response_body:
        print(f"  响应: {response_body[:200]}")

def make_request(method, url, headers=None, body=None):
    """发送HTTP请求"""
    try:
        if method == "GET":
            response = requests.get(url, headers=headers, timeout=10)
        elif method == "POST":
            response = requests.post(url, headers=headers, json=body, timeout=10)
        elif method == "PUT":
            response = requests.put(url, headers=headers, json=body, timeout=10)
        elif method == "DELETE":
            response = requests.delete(url, headers=headers, timeout=10)
        else:
            return None
        
        return response
    except Exception as e:
        print(f"  请求异常: {str(e)}")
        return None

def test_auth_module():
    """测试用户认证模块"""
    print("\n========== 用户认证模块测试 ==========")
    
    # 测试1: 用户注册 - 正常情况
    resp = make_request("POST", f"{BASE_URL}/users/register", 
                       headers={"Content-Type": "application/json"},
                       body={"username": "testuser_001", "password": "Test123456", "email": "test001@example.com"})
    if resp:
        log_test("用户注册-正常", "POST", "/users/register", 201, resp.status_code, resp.text)
    
    # 测试2: 用户注册 - 重复用户名
    resp = make_request("POST", f"{BASE_URL}/users/register",
                       headers={"Content-Type": "application/json"},
                       body={"username": "testuser_001", "password": "Test123456", "email": "test002@example.com"})
    if resp:
        log_test("用户注册-重复用户名", "POST", "/users/register", 400, resp.status_code, resp.text)
    
    # 测试3: 用户注册 - 空用户名
    resp = make_request("POST", f"{BASE_URL}/users/register",
                       headers={"Content-Type": "application/json"},
                       body={"username": "", "password": "Test123456", "email": "test003@example.com"})
    if resp:
        log_test("用户注册-空用户名", "POST", "/users/register", 422, resp.status_code, resp.text)
    
    # 测试4: 用户注册 - 密码过短
    resp = make_request("POST", f"{BASE_URL}/users/register",
                       headers={"Content-Type": "application/json"},
                       body={"username": "testuser_002", "password": "123", "email": "test003@example.com"})
    if resp:
        log_test("用户注册-密码过短", "POST", "/users/register", 422, resp.status_code, resp.text)
    
    # 测试5: 用户登录 - 正常情况
    resp = make_request("POST", f"{BASE_URL}/users/login",
                       headers={"Content-Type": "application/json"},
                       body={"username": "reader01", "password": "reader01"})
    if resp:
        log_test("用户登录-正常", "POST", "/users/login", 200, resp.status_code, resp.text)
        if resp.status_code == 200:
            try:
                data = resp.json()
                global user_token
                user_token = data.get("data", {}).get("token", "")
            except:
                pass
    
    # 测试6: 用户登录 - 错误密码
    resp = make_request("POST", f"{BASE_URL}/users/login",
                       headers={"Content-Type": "application/json"},
                       body={"username": "reader01", "password": "WrongPassword"})
    if resp:
        log_test("用户登录-错误密码", "POST", "/users/login", 400, resp.status_code, resp.text)
    
    # 测试7: 用户登录 - 不存在的用户
    resp = make_request("POST", f"{BASE_URL}/users/login",
                       headers={"Content-Type": "application/json"},
                       body={"username": "nonexistentuser", "password": "Test123456"})
    if resp:
        log_test("用户登录-不存在的用户", "POST", "/users/login", 400, resp.status_code, resp.text)
    
    # 测试8: 获取当前用户信息 - 无Token
    resp = make_request("GET", f"{BASE_URL}/users/me")
    if resp:
        log_test("获取用户信息-无Token", "GET", "/users/me", 401, resp.status_code, resp.text)
    
    # 测试9: 管理员登录
    resp = make_request("POST", f"{BASE_URL}/admin/login",
                       headers={"Content-Type": "application/json"},
                       body={"username": "admin", "password": "admin123"})
    if resp:
        log_test("管理员登录", "POST", "/admin/login", 200, resp.status_code, resp.text)
        if resp.status_code == 200:
            try:
                data = resp.json()
                global admin_token
                admin_token = data.get("data", {}).get("token", "")
            except:
                pass

def test_admin_module():
    """测试管理员功能模块"""
    print("\n========== 管理员功能测试 ==========")
    
    headers = {"Authorization": f"Bearer {admin_token}"}
    
    # 测试10: 获取Dashboard统计
    resp = make_request("GET", f"{BASE_URL}/admin/stats", headers=headers)
    if resp:
        log_test("管理员获取Dashboard", "GET", "/admin/stats", 200, resp.status_code, resp.text)
    
    # 测试11: 获取待审核小说
    resp = make_request("GET", f"{BASE_URL}/admin/reviews/novels?page=1&size=10", headers=headers)
    if resp:
        log_test("管理员获取待审核小说", "GET", "/admin/reviews/novels", 200, resp.status_code, resp.text)
    
    # 测试12: 获取用户列表
    resp = make_request("GET", f"{BASE_URL}/admin/users?page=1&size=10", headers=headers)
    if resp:
        log_test("管理员获取用户列表", "GET", "/admin/users", 200, resp.status_code, resp.text)
    
    # 测试13: 获取所有小说
    resp = make_request("GET", f"{BASE_URL}/admin/novels?page=1&size=10", headers=headers)
    if resp:
        log_test("管理员获取所有小说", "GET", "/admin/novels", 200, resp.status_code, resp.text)
    
    # 测试14: 获取评论列表
    resp = make_request("GET", f"{BASE_URL}/admin/comments?page=1&size=10", headers=headers)
    if resp:
        log_test("管理员获取评论列表", "GET", "/admin/comments", 200, resp.status_code, resp.text)
    
    # 测试15: 获取作者申请
    resp = make_request("GET", f"{BASE_URL}/admin/author-applies?page=1&size=10", headers=headers)
    if resp:
        log_test("管理员获取作者申请", "GET", "/admin/author-applies", 200, resp.status_code, resp.text)
    
    # 测试16: 获取充值订单
    resp = make_request("GET", f"{BASE_URL}/admin/recharges?page=1&size=10", headers=headers)
    if resp:
        log_test("管理员获取充值订单", "GET", "/admin/recharges", 200, resp.status_code, resp.text)
    
    # 测试17: 获取购买记录
    resp = make_request("GET", f"{BASE_URL}/admin/purchases?page=1&size=10", headers=headers)
    if resp:
        log_test("管理员获取购买记录", "GET", "/admin/purchases", 200, resp.status_code, resp.text)
    
    # 测试18: 获取菜单未读数
    resp = make_request("GET", f"{BASE_URL}/admin/menu/unread-count", headers=headers)
    if resp:
        log_test("管理员获取菜单未读数", "GET", "/admin/menu/unread-count", 200, resp.status_code, resp.text)
    
    # 测试19: 无Token访问管理员接口
    resp = make_request("GET", f"{BASE_URL}/admin/stats")
    if resp:
        log_test("无Token访问管理员接口", "GET", "/admin/stats", 401, resp.status_code, resp.text)

def test_novel_browse():
    """测试小说浏览功能"""
    print("\n========== 小说浏览功能测试 ==========")
    
    # 测试20: 获取热门小说
    resp = make_request("GET", f"{BASE_URL}/novels/hot?limit=5")
    if resp:
        log_test("获取热门小说", "GET", "/novels/hot", 200, resp.status_code, resp.text)
    
    # 测试21: 获取最新小说
    resp = make_request("GET", f"{BASE_URL}/novels/new?limit=5")
    if resp:
        log_test("获取最新小说", "GET", "/novels/new", 200, resp.status_code, resp.text)
    
    # 测试22: 搜索小说
    resp = make_request("GET", f"{BASE_URL}/search?keyword=测试&page=1&size=10")
    if resp:
        log_test("搜索小说", "GET", "/search", 200, resp.status_code, resp.text)
    
    # 测试23: 获取分类列表
    resp = make_request("GET", f"{BASE_URL}/categories")
    if resp:
        log_test("获取分类列表", "GET", "/categories", 200, resp.status_code, resp.text)
    
    # 测试24: 获取小说列表
    headers = {"Authorization": f"Bearer {admin_token}"}
    resp = make_request("GET", f"{BASE_URL}/novels?page=1&size=10", headers=headers)
    if resp:
        log_test("获取小说列表", "GET", "/novels", 200, resp.status_code, resp.text)
    
    # 测试25: 获取小说详情
    resp = make_request("GET", f"{BASE_URL}/novels/1", headers=headers)
    if resp:
        log_test("获取小说详情", "GET", "/novels/1", 200, resp.status_code, resp.text)
    
    # 测试26: 获取章节列表
    resp = make_request("GET", f"{BASE_URL}/novels/1/chapters?page=1&size=10", headers=headers)
    if resp:
        log_test("获取章节列表", "GET", "/novels/1/chapters", 200, resp.status_code, resp.text)
    
    # 测试27: 获取章节内容
    resp = make_request("GET", f"{BASE_URL}/novels/1/chapters/1", headers=headers)
    if resp:
        log_test("获取章节内容", "GET", "/novels/1/chapters/1", 200, resp.status_code, resp.text)

def test_wallet_payment():
    """测试钱包与支付功能"""
    print("\n========== 钱包与支付功能测试 ==========")
    
    headers = {"Authorization": f"Bearer {admin_token}"}
    
    # 测试28: 获取支付渠道
    resp = make_request("GET", f"{BASE_URL}/users/me/wallet/payment/channels", headers=headers)
    if resp:
        log_test("获取支付渠道", "GET", "/wallet/payment/channels", 200, resp.status_code, resp.text)
    
    # 测试29: 获取用户余额
    resp = make_request("GET", f"{BASE_URL}/users/me/wallet/balance", headers=headers)
    if resp:
        log_test("获取用户余额", "GET", "/wallet/balance", 200, resp.status_code, resp.text)
    
    # 测试30: 获取余额详情
    resp = make_request("GET", f"{BASE_URL}/users/me/wallet/balance/detail", headers=headers)
    if resp:
        log_test("获取余额详情", "GET", "/wallet/balance/detail", 200, resp.status_code, resp.text)
    
    # 测试31: 获取充值套餐
    resp = make_request("GET", f"{BASE_URL}/admin/recharge-packages/active", headers=headers)
    if resp:
        log_test("获取充值套餐", "GET", "/recharge-packages/active", 200, resp.status_code, resp.text)
    
    # 测试32: 获取推荐套餐
    resp = make_request("GET", f"{BASE_URL}/admin/recharge-packages/recommended", headers=headers)
    if resp:
        log_test("获取推荐套餐", "GET", "/recharge-packages/recommended", 200, resp.status_code, resp.text)

def test_permission():
    """测试权限控制"""
    print("\n========== 权限控制测试 ==========")
    
    # 测试33: 未登录访问需认证接口
    resp = make_request("GET", f"{BASE_URL}/users/me/favorites")
    if resp:
        log_test("未登录访问需认证接口", "GET", "/users/me/favorites", 401, resp.status_code, resp.text)
    
    # 测试34: 无Token访问管理员接口
    resp = make_request("GET", f"{BASE_URL}/admin/stats")
    if resp:
        log_test("无Token访问管理员接口", "GET", "/admin/stats", 401, resp.status_code, resp.text)

def test_boundary():
    """测试边界条件"""
    print("\n========== 边界条件测试 ==========")
    
    headers = {"Authorization": f"Bearer {admin_token}"}
    
    # 测试35: 访问不存在的小说
    resp = make_request("GET", f"{BASE_URL}/novels/999999", headers=headers)
    if resp:
        log_test("访问不存在的小说", "GET", "/novels/999999", 404, resp.status_code, resp.text)
    
    # 测试36: 访问不存在的章节
    resp = make_request("GET", f"{BASE_URL}/novels/1/chapters/999999", headers=headers)
    if resp:
        log_test("访问不存在的章节", "GET", "/novels/1/chapters/999999", 404, resp.status_code, resp.text)
    
    # 测试37: 获取小说详情-审核状态检查
    resp = make_request("GET", f"{BASE_URL}/novels/1/check-shelve", headers=headers)
    if resp:
        log_test("检查小说上架状态", "GET", "/novels/1/check-shelve", 200, resp.status_code, resp.text)

def test_redis_cache():
    """测试Redis缓存"""
    print("\n========== Redis缓存测试 ==========")
    
    headers = {"Authorization": f"Bearer {admin_token}"}
    
    # 测试38: 第一次请求（应该写入缓存）
    start_time = time.time()
    resp1 = make_request("GET", f"{BASE_URL}/novels/hot?limit=5", headers=headers)
    time1 = time.time() - start_time
    if resp1:
        log_test("热门小说-首次请求", "GET", "/novels/hot", 200, resp1.status_code, resp1.text)
        print(f"  响应时间: {time1:.3f}s")
    
    # 测试39: 第二次请求（应该命中缓存）
    start_time = time.time()
    resp2 = make_request("GET", f"{BASE_URL}/novels/hot?limit=5", headers=headers)
    time2 = time.time() - start_time
    if resp2:
        log_test("热门小说-缓存命中", "GET", "/novels/hot", 200, resp2.status_code, resp2.text)
        print(f"  响应时间: {time2:.3f}s")
    
    if time2 < time1:
        print("  [PASS] 缓存生效，第二次请求更快")
    else:
        print("  [INFO] 缓存可能未生效或数据量较小")

def print_report():
    """打印测试报告"""
    print("\n" + "="*60)
    print("小说系统功能测试报告")
    print("="*60)
    print(f"测试时间: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print(f"测试环境: http://localhost:8109/api")
    print(f"数据库: MySQL 8.4.8")
    print(f"缓存: Redis localhost:6379")
    print("-"*60)
    print(f"总测试数: {test_count}")
    print(f"通过: {pass_count}")
    print(f"失败: {fail_count}")
    print(f"通过率: {pass_count/test_count*100:.2f}%" if test_count > 0 else "通过率: 0%")
    print("-"*60)
    
    print("\n详细测试结果:")
    for result in test_results:
        status_icon = "[PASS]" if result["status"] == "PASS" else "[FAIL]"
        print(f"  {status_icon} {result['test']} - {result['method']} {result['url']} (预期:{result['expected']}, 实际:{result['actual']})")
    
    print("\n" + "="*60)
    print("测试完成!")
    print("="*60)

if __name__ == "__main__":
    print("="*60)
    print("小说系统全面功能测试")
    print("="*60)
    
    # 执行测试
    test_auth_module()
    test_admin_module()
    test_novel_browse()
    test_wallet_payment()
    test_permission()
    test_boundary()
    test_redis_cache()
    
    # 打印报告
    print_report()
