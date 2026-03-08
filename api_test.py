#!/usr/bin/env python3
import urllib.request
import urllib.error
import json
import ssl

ssl._create_default_https_context = ssl._create_unverified_context
BASE = "http://localhost:8080"

def req(method, path, token=None, body=None):
    url = BASE + path
    data = json.dumps(body).encode() if body else None
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    r = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        resp = urllib.request.urlopen(r, timeout=10)
        raw = resp.read().decode()
        try:
            j = json.loads(raw)
            return resp.status, j.get("code", "?"), j
        except:
            return resp.status, "?", raw
    except urllib.error.HTTPError as e:
        raw = e.read().decode() if e.fp else ""
        try:
            j = json.loads(raw)
            return e.code, j.get("code", "?"), j
        except:
            return e.code, "?", raw
    except Exception as e:
        return 0, "ERR", str(e)

# Get tokens
print("=" * 60)
print("获取认证Token")
print("=" * 60)
_, _, admin_data = req("POST", "/api/auth/login", body={"username": "admin", "password": "123456"})
ADMIN_TOKEN = admin_data.get("data", {}).get("token", "") if isinstance(admin_data, dict) else ""
print(f"Admin Token: {ADMIN_TOKEN[:30]}...")

_, _, user_data = req("POST", "/api/auth/login", body={"username": "zhangsan", "password": "123456"})
USER_TOKEN = user_data.get("data", {}).get("token", "") if isinstance(user_data, dict) else ""
print(f"User Token: {USER_TOKEN[:30]}...")

results = []
bugs = []

def test(num, method, path, token, body, desc, expect_http=200, expect_biz=200):
    http, biz, data = req(method, path, token, body)
    ok = (http == expect_http) and (str(biz) == str(expect_biz))
    status = "✅" if ok else "❌"
    results.append((num, method, path, http, biz, status, desc))
    if not ok:
        detail = ""
        if isinstance(data, dict):
            detail = data.get("message", "")[:100]
        bugs.append((num, method, path, http, biz, desc, detail))
    print(f"{status} #{num:02d} {method:6s} {path:50s} HTTP:{http} BIZ:{biz} - {desc}")
    return http, biz, data

print()
print("=" * 60)
print("公开接口测试(无需Token)")
print("=" * 60)
test(1, "GET", "/api/categories/public/all", None, None, "获取所有分类(公开)")
test(2, "GET", "/api/activities/public/list?page=1&size=10", None, None, "公开活动列表")
test(3, "GET", "/api/activities/public/1", None, None, "公开活动详情")
test(4, "GET", "/api/announcements/public/list?page=1&size=10", None, None, "公开公告列表")
test(5, "GET", "/api/announcements/public/1", None, None, "公开公告详情")
test(6, "GET", "/api/dashboard/public/stats", None, None, "公开统计数据")

print()
print("=" * 60)
print("认证接口测试")
print("=" * 60)
test(7, "POST", "/api/auth/login", None, {"username": "admin", "password": "123456"}, "管理员登录")
test(8, "POST", "/api/auth/register", None, {"username": "testuser998", "password": "123456", "nickname": "测试998", "phone": "13900000998"}, "用户注册")

print()
print("=" * 60)
print("管理员GET接口测试")
print("=" * 60)
test(9, "GET", "/api/categories?page=1&size=10", ADMIN_TOKEN, None, "分类分页列表")
test(10, "GET", "/api/categories/1", ADMIN_TOKEN, None, "分类详情")
test(11, "GET", "/api/activities?page=1&size=10", ADMIN_TOKEN, None, "活动分页列表")
test(12, "GET", "/api/activities/1", ADMIN_TOKEN, None, "活动详情")
test(13, "GET", "/api/registrations?page=1&size=10", ADMIN_TOKEN, None, "报名分页列表")
test(14, "GET", "/api/checkins?page=1&size=10", ADMIN_TOKEN, None, "签到分页列表")
test(15, "GET", "/api/announcements?page=1&size=10", ADMIN_TOKEN, None, "公告分页列表")
test(16, "GET", "/api/announcements/1", ADMIN_TOKEN, None, "公告详情")
test(17, "GET", "/api/dashboard/stats", ADMIN_TOKEN, None, "仪表盘统计")
test(18, "GET", "/api/feedbacks?page=1&size=10", ADMIN_TOKEN, None, "反馈分页列表")
test(19, "GET", "/api/feedbacks/activity/1?page=1&size=10", ADMIN_TOKEN, None, "活动反馈列表")
test(20, "GET", "/api/users?page=1&size=10", ADMIN_TOKEN, None, "用户分页列表")
test(21, "GET", "/api/users/3", ADMIN_TOKEN, None, "用户详情")
test(22, "GET", "/api/certificates?page=1&size=10", ADMIN_TOKEN, None, "证书分页列表")
test(23, "GET", "/api/certificates/1", ADMIN_TOKEN, None, "证书详情")

print()
print("=" * 60)
print("普通用户GET接口测试")
print("=" * 60)
test(24, "GET", "/api/registrations/my?page=1&size=10", USER_TOKEN, None, "我的报名列表")
test(25, "GET", "/api/checkins/my?page=1&size=10", USER_TOKEN, None, "我的签到列表")
test(26, "GET", "/api/users/profile", USER_TOKEN, None, "获取个人资料")
test(27, "GET", "/api/certificates/my?page=1&size=10", USER_TOKEN, None, "我的证书列表")

print()
print("=" * 60)
print("POST/PUT/DELETE接口测试")
print("=" * 60)
test(28, "POST", "/api/categories", ADMIN_TOKEN, {"name": "测试分类API", "description": "API测试", "icon": "test", "sortOrder": 99}, "创建分类")
test(29, "PUT", "/api/categories/1", ADMIN_TOKEN, {"name": "环保清洁", "description": "环保清洁类活动", "icon": "clean", "sortOrder": 1}, "更新分类")
test(30, "POST", "/api/announcements", ADMIN_TOKEN, {"title": "API测试公告", "content": "这是测试内容", "type": "notice"}, "创建公告")
test(31, "PUT", "/api/announcements/1", ADMIN_TOKEN, {"title": "更新公告", "content": "更新内容", "type": "notice"}, "更新公告")
test(32, "PUT", "/api/activities/1/status?status=1", ADMIN_TOKEN, {}, "更新活动状态")
test(33, "POST", "/api/registrations", USER_TOKEN, {"activityId": 2}, "报名活动")
test(34, "POST", "/api/feedbacks", USER_TOKEN, {"activityId": 1, "content": "测试反馈内容", "rating": 5}, "创建反馈")
test(35, "PUT", "/api/users/profile", USER_TOKEN, {"nickname": "张三Test"}, "更新个人资料")
test(36, "PUT", "/api/users/password", USER_TOKEN, {"oldPassword": "123456", "newPassword": "123456"}, "修改密码")
test(37, "PUT", "/api/users/3", ADMIN_TOKEN, {"nickname": "张三Admin"}, "管理员更新用户")
test(38, "PUT", "/api/users/3/status?status=1", ADMIN_TOKEN, {}, "管理员更新用户状态")
test(39, "POST", "/api/certificates", ADMIN_TOKEN, {"userId": 3, "activityId": 1, "certificateNo": "CERT-TEST-001"}, "创建证书")
test(40, "POST", "/api/checkins/1", USER_TOKEN, None, "签到")
test(41, "PUT", "/api/checkins/1/checkout", USER_TOKEN, None, "签退")

# Review registration
test(42, "PUT", "/api/registrations/1/review", ADMIN_TOKEN, {"status": 1, "remark": "审核通过"}, "审核报名")

print()
print("=" * 60)
print("认证保护验证(无Token应返回401/403)")
print("=" * 60)
for path in ["/api/categories", "/api/activities", "/api/registrations", "/api/checkins",
             "/api/users/profile", "/api/certificates", "/api/dashboard/stats",
             "/api/feedbacks", "/api/announcements"]:
    http, biz, _ = req("GET", path)
    if http in (401, 403):
        print(f"✅ {path} → HTTP:{http} (认证保护正常)")
    else:
        print(f"❌ {path} → HTTP:{http} (预期401/403)")
        bugs.append(("AUTH", "GET", path, http, biz, "认证保护失效", ""))

print()
print("=" * 60)
print("DELETE接口测试(使用测试数据)")
print("=" * 60)
# Delete the test-created items
# Get latest category to delete
_, _, cat_data = req("GET", "/api/categories?page=1&size=100", ADMIN_TOKEN)
if isinstance(cat_data, dict) and cat_data.get("data"):
    records = cat_data["data"].get("records", [])
    test_cats = [r for r in records if "测试" in r.get("name", "")]
    if test_cats:
        del_id = test_cats[-1]["id"]
        test(43, "DELETE", f"/api/categories/{del_id}", ADMIN_TOKEN, None, f"删除测试分类(id={del_id})")

# Cancel registration
test(44, "PUT", "/api/registrations/1/cancel", USER_TOKEN, None, "取消报名")

print()
print("=" * 60)
print(f"测试结果汇总: 总计 {len(results)} 个接口")
print("=" * 60)
passed = sum(1 for r in results if r[5] == "✅")
failed = sum(1 for r in results if r[5] == "❌")
print(f"通过: {passed}")
print(f"失败: {failed}")

if bugs:
    print()
    print("缺陷清单:")
    for b in bugs:
        print(f"  #{b[0]} {b[1]} {b[2]} → HTTP:{b[3]} BIZ:{b[4]} - {b[5]} | {b[6]}")
