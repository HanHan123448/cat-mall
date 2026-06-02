# 猫猫商城 (Cat Mall)

猫咪全品类一站式购物微信小程序，包含完整的前端小程序、后台管理系统和后端 API 服务。

## 技术栈

| 层 | 技术 | 版本 |
|---|------|------|
| 前端小程序 | UniApp (Vue3 + TS + Vite) | 3.x |
| UI 组件库 | uView Plus | 3.x |
| 状态管理 | Pinia | 2.x |
| 后台管理 | Vue3 + Element Plus | 3.4 / 2.7 |
| 后端 | SpringBoot + MyBatis-Plus | 2.7.18 |
| 权限框架 | Sa-Token | 1.37.0 |
| 数据库 | MySQL + Redis | 8.0 / 6.x |
| 工具库 | Hutool + FastJSON2 | 5.8 / 2.0 |

## 项目结构

```
cat-mall/
├── cat-mall-server/       # SpringBoot 后端 (端口 8080)
├── cat-mall-miniapp/      # UniApp 小程序 + H5
│   ├── src/
│   │   ├── pages/         # 19 个页面 (5 Tab + 14 子页面)
│   │   ├── api/           # API 请求层 (按模块拆分)
│   │   ├── store/         # Pinia 状态管理 (user, cart)
│   │   ├── components/    # 公共组件 (EmptyState, PageLoading)
│   │   ├── static/        # 静态资源 (tabbar 图标)
│   │   ├── pages.json     # 页面路由 + TabBar 配置
│   │   ├── manifest.json  # 应用配置 (微信 appid 等)
│   │   ├── uni.scss       # 设计令牌 (颜色、阴影、圆角、渐变)
│   │   ├── main.ts        # 应用入口
│   │   └── App.vue        # 根组件 + 全局样式
│   ├── vite.config.ts     # Vite 构建配置
│   ├── index.html         # H5 入口 HTML
│   └── package.json       # 依赖配置
├── cat-mall-admin/        # Vue3 + Element Plus 后台管理 (端口 5174)
├── doc/
│   └── sql/
│       └── cat_mall.sql   # 完整数据库建表+种子数据
└── README.md
```

## 环境要求

- **Java 17+** (需要 JDK 17)
- **Node.js 18+**
- **MySQL 8.0+** (需安装并运行在 3306 端口)
- **Redis 6.x+** (需安装并运行在 6379 端口)
- **微信开发者工具** (编译到微信小程序时必需)
- **Maven 3.6+** (用于构建后端)

## 快速启动

### 1. 初始化数据库

```bash
# 登录 MySQL，创建数据库
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS cat_mall DEFAULT CHARACTER SET utf8mb4;"

# 导入建表语句和种子数据
mysql -u root -p cat_mall < doc/sql/cat_mall.sql
```

数据库配置在 `cat-mall-server/src/main/resources/application-dev.yml`:
- MySQL: localhost:3306, 用户名/密码: root/123456
- Redis: localhost:6379, 无密码

### 2. 启动后端 (SpringBoot)

```bash
cd cat-mall-server
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 后端启动在 http://localhost:8080
# 健康检查: http://localhost:8080/api/banners
```

### 3. 启动前端小程序

#### 方式一：编译到微信小程序

```bash
cd cat-mall-miniapp
npm install
npm run build:mp-weixin
```

编译产物在 `dist/build/mp-weixin/`。然后用**微信开发者工具**打开该目录：

1. 下载安装[微信开发者工具](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)
2. 打开微信开发者工具 → 导入项目
3. 项目目录选择 `cat-mall-miniapp/dist/build/mp-weixin/`
4. AppID 使用你自己的 AppID（manifest.json 中已配置 `mp-weixin.appid`）
5. 点击确定，即可在模拟器中预览

> 每次修改源码后需重新运行 `npm run build:mp-weixin`。

#### 微信真机测试（体验版）

由于微信体验版要求 HTTPS + 已备案域名，本地开发需使用内网穿透工具（如 cpolar）：

```bash
# 1. 启动 cpolar 隧道指向后端
cpolar http 8080

# 2. 修改前端 API 地址为 cpolar 提供的 HTTPS 域名
# 编辑 src/api/request.ts 第 18 行:
# const BASE_URL = 'https://xxxx.cpolar.top/api'

# 3. 重新构建
npm run build:mp-weixin

# 4. 在微信后台 (mp.weixin.qq.com) → 开发管理 → 服务器域名 → request合法域名
#    添加 cpolar 域名（不含 /api 路径）

# 5. 微信开发者工具中点击「上传」→ 生成体验版二维码
```

#### 方式二：H5 浏览器调试（推荐开发阶段使用）

```bash
cd cat-mall-miniapp
npm install
npm run dev:h5

# 浏览器打开 http://localhost:5173
# /api 请求已通过 Vite proxy 自动转发到 http://localhost:8080
```

### 4. 启动后台管理系统

```bash
cd cat-mall-admin
npm install
npm run dev

# 浏览器打开 http://localhost:5174
# 登录账号: admin / admin123
```

## 登录方式

### 微信小程序环境 (MP-WEIXIN)

登录页面自动显示「微信一键登录」按钮（绿色），点击后调用 `uni.login()` 获取微信授权码，后端通过微信 `jscode2session` 接口换取 openid 完成登录。

### H5 / 开发环境

登录页面显示「开发环境登录」表单，输入用户 ID（默认 1），调用 `/api/auth/dev-login` 模拟登录（需 `app.mock-mode: true`）。

### 微信登录后端流程

1. 前端 `uni.login()` → 获取 code
2. 后端 `POST /api/auth/login` → 调用微信 `jscode2session` → 获取 openid
3. 查找或创建用户 → Sa-Token 签发 token
4. 微信 API 不可用时自动降级为 mock openid（开发友好）

## 开发模式说明

开发模式下无需真实微信环境：
- **登录**: H5 下使用 dev-login 输入用户 ID 登录；小程序下微信 API 失败自动降级 mock
- **支付**: 组合支付（余额+微信）余额部分在微信回调成功后才扣除；订单详情页点击「去支付」模拟微信回调
- **图片**: 上传的图片保存在 `cat-mall-server/uploads/` 目录
- **配置**: `application-dev.yml` 中 `app.mock-mode: true`

## 功能模块

### 小程序端 (5 个 Tab 页)

| Tab | 功能 |
|-----|------|
| **首页** | 城市定位、搜索栏、轮播图、分类快捷入口（5 个圆形图标）、公告滚动条、限时秒杀（倒计时+进度条）、活动 Banner、爆款推荐（横向滚动）、新品上市、猜你喜欢（双列瀑布流+上拉加载） |
| **分类** | 搜索栏、左侧分类导航（图标+红色竖条选中态）、右侧子分类网格+品牌推荐 |
| **购物车** | 商品勾选、数量增减、全选、合计结算 |
| **会员中心** | 渐变头部、余额/积分/优惠券（可点击）、订单状态入口（待付款/待发货/待收货/已完成）、每日签到、收藏、足迹、地址管理、积分商城入口 |
| **积分商城** | 渐变头部+装饰圆、积分余额+累计获得、毛玻璃签到卡片、快捷操作（兑换记录/签到详情/逛商城）、积分商品双列网格 |

### 子页面 (14 个)

- 商品详情（多规格 SKU 选择、收藏、加入购物车）
- 商品列表（搜索筛选、分类/品牌过滤）
- 搜索页
- 结算/下单页（地址选择、余额支付输入、备注）
- 订单列表 + 订单详情（物流状态、支付状态、余额/微信分账明细）
- 地址管理（新增/编辑/设为默认）
- 签到详情页
- 积分兑换详情 + 兑换记录
- 收藏列表 + 足迹列表
- 微信登录页（微信授权 / 开发登录双模式）

### 后台管理端

- 仪表盘: 用户/订单/交易数据统计
- 商品管理: 多规格 SKU 编辑、上下架、秒杀设置
- 分类/品牌管理
- 订单管理: 状态流转、查看详情
- 用户管理: 余额充值
- 轮播图/公告管理
- 积分商品管理

## API 接口

所有 API 统一返回格式:
```json
{ "code": 200, "msg": "success", "data": {} }
```

### 认证
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/login` | 微信登录 (code → token) |
| POST | `/api/auth/dev-login` | 开发模式登录 (userId → token，需 mock-mode) |
| POST | `/api/admin/login` | 管理员登录 (username/password → token) |

### 主要接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/banners` | 首页轮播图 |
| GET | `/api/announcements` | 公告列表 |
| GET | `/api/categories` | 分类树 |
| GET | `/api/brands` | 品牌列表 |
| GET | `/api/categories/{id}/brands` | 分类下的品牌 |
| GET | `/api/products` | 商品搜索/列表 (支持 isSeckill 筛选) |
| GET | `/api/products/hot` | 爆款推荐 |
| GET | `/api/products/new` | 新品上市 |
| GET | `/api/products/{id}` | 商品详情 |
| GET/POST | `/api/cart` | 购物车列表/添加 |
| POST | `/api/orders` | 创建订单 |
| GET | `/api/orders` | 订单列表 |
| PUT | `/api/orders/{id}/cancel` | 取消订单 |
| PUT | `/api/orders/{id}/receive` | 确认收货 |
| POST | `/api/payment/create` | 发起支付 |
| POST | `/api/payment/callback` | 微信支付回调（开发模式模拟） |
| GET | `/api/payment/{orderId}/status` | 查询支付状态 |
| POST | `/api/user/checkin` | 每日签到 |
| GET | `/api/user/checkin/status` | 签到状态 |
| GET | `/api/points/products` | 积分商城列表 |
| GET | `/api/points/records` | 积分变动记录 |
| GET/POST | `/api/user/addresses` | 地址管理 |
| GET/POST | `/api/user/favorites` | 收藏管理 |
| GET | `/api/user/footprints` | 浏览足迹 |

## 支付流程

```
下单 → 创建订单 (PENDING_PAY)
     → 创建支付记录
         ├─ 余额全额支付: 立即扣余额 → 订单 PENDING_DELIVER → 完成
         └─ 微信/组合支付: 余额暂不扣 → 订单 PENDING_PAY
              └─ 微信支付回调 → 扣除余额部分 → 订单 PENDING_DELIVER → 完成
```

- 余额仅在支付**完全确认**后才扣除
- 组合支付（余额+微信）：余额在微信回调成功后才扣
- 取消订单：仅 PENDING_PAY 状态可取消，取消时退还已扣余额

## 测试流程

### H5 模式测试
1. 启动后端（确保 MySQL 和 Redis 已运行）
2. 启动前端 H5：`cd cat-mall-miniapp && npm run dev:h5`
3. 浏览器打开 http://localhost:5173
4. 点击"会员"Tab → 点击登录 → 输入用户 ID（默认 1）→ 一键登录
5. 浏览商品 → 加入购物车 → 结算
6. 选择/添加收货地址 → 提交订单
7. 输入余额金额（如全额支付，点击提交后直接完成）

### 微信小程序测试
1. 启动后端 + cpolar 隧道（见上方「微信真机测试」）
2. 构建: `npm run build:mp-weixin`
3. 微信开发者工具打开 `dist/build/mp-weixin/`
4. 勾选「不校验合法域名」→ 预览 或 上传体验版扫码
