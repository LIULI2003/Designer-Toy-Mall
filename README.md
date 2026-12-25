# Designer Toy Mall · AI 导购商城

面向潮流玩具（盲盒 / 手办 / 拼装模型 / 毛绒挂件）的 B2C 电商平台。一套系统内为**买家、入驻商家、平台管理员**提供三套界面互相独立、权限互相隔离的操作后台，完整覆盖商品、交易、订单、物流、售后、评价全链路，并在此之上叠加 **AI 智能导购**，解决潮玩品类「种类杂、看不懂、不会搭」的选货痛点。

> 独立全栈开发：需求拆解 → 功能设计 → 数据库建模 → 前后端开发 → 联调 → 部署脚本 → 上线验收。

---

## 功能模块

### 买家端（商城前台）

| 模块 | 说明 |
| --- | --- |
| 账号 | 注册、登录、收货地址簿、收藏夹 |
| 选购 | 商品列表与筛选、商品详情、多角度图集、店铺主页 |
| 交易 | 购物车、模拟支付、下单、订单查询、订单状态流转 |
| 售后 | 退款申请、审核进度、退款结果跟踪 |
| 评价 | 晒单评分、图文评价 |
| 物流 | 快递轨迹时间线、发货仓库与收货地地图位置 |
| 客服 | 与商家在线沟通、站内消息 |

### 商家端（经营后台）

开店申请与资质提交 → 平台审核通过后开通独立店铺 → 店铺拥有独立主页、商品列表与买家咨询入口。

商品上下架与库存管理、接单发货、售后处理、评价管理、买家咨询回复、经营数据看板。

### 平台端（管理后台）

用户管理、商家资质审核、商品管理、分类管理、轮播图配置、订单管理、售后仲裁、全站数据看板。

三端入口、菜单与接口权限完全独立，非授权访问直接拦截。

---

## AI 智能导购

平台内置的 AI 导购模块，是本项目区别于普通电商后台的核心能力。

| 能力 | 说明 |
| --- | --- |
| **一句话搜商品** | 直接用自然语言描述需求（如「预算 300 以内、甜酷风的女生礼物」），系统自动解析出预算区间、品类、品牌、风格、场景、热度偏好，输出排序结果并标注**匹配度**与**推荐理由**，关键词高亮显示 |
| **拍照识图（以图搜图）** | 上传手办 / 盲盒照片，自动识别品类、品牌、配色并推荐同款相似商品 |
| **个性化推荐** | 结合收藏、加购、下单与评价记录建立用户偏好画像，首页「猜你喜欢」与详情页「相似推荐」随人变化 |
| **商品知识库问答** | 把全站商品资料建成知识库，导购以自然语言回答选购问题并附上推荐商品，支持多轮追问，也能理解「对比他们」这类指代 |
| **兜底可用性** | 未配置大模型或调用失败时自动切换为本地规则引擎，页面照常工作，不会出现空白或报错 |

### 3D 桌宠导购「水豚噜噜」

全站右下角悬浮一只可拖拽的 3D 水豚，点击展开对话气泡直接与导购聊天。
模型经过减面压缩（**约 20 万面 → 4 万面，31MB → 1.4MB**），前端实时渲染，带呼吸摇摆、眨眼、挂件晃动等待机动画，鼠标悬停时朝向指针；在登录、订单、地址等沉浸型页面自动隐藏，不打扰用户操作。

---

## 技术栈

**后端**：Java 17 · Spring Boot 3.2 · MyBatis-Plus · MySQL 8 · Redis · JWT (jjwt) · Spring Security

**前端**：Vue 3 · Vite 4 · Vue Router · Pinia · Element Plus · ECharts · Three.js · Axios

**第三方能力**：DeepSeek（OpenAI 兼容协议）· 高德地图 JS API

**工程化**：Nginx 反向代理 · Windows 服务托管（WinSW）· PowerShell 一键部署脚本

---

## 项目结构

```
├── backend/                 Spring Boot 后端
│   ├── src/main/java/com/toymall/
│   │   ├── ai/              AI 意图解析与模型客户端
│   │   ├── config/          拦截器、MyBatis-Plus、Redis、跨域配置
│   │   ├── controller/      业务接口（用户端 / 商家端 / 平台端）
│   │   ├── entity/          数据实体
│   │   ├── mapper/          数据访问层
│   │   └── service/         业务逻辑
│   └── src/main/resources/
│       ├── application.yml  基础配置（密钥走环境变量，不入库）
│       └── schema.sql       建表 + 种子数据（18 张表 / 94 商品 / 5 分类）
│
├── frontend/                Vue 3 前端
│   ├── src/api/             接口封装
│   ├── src/components/      AI 搜索面板、AI 聊天面板、3D 桌宠等公共组件
│   ├── src/views/           买家端页面
│   ├── src/views/Seller/    商家端页面
│   ├── src/views/admin/     平台端页面
│   └── public/models/       轻量化三维模型
│
├── deploy/                  一键部署脚本（12 个 PowerShell 脚本）
│   ├── deploy-all.ps1       全流程部署
│   ├── 00-preflight.ps1     环境体检
│   ├── 05-init-database.ps1 建库与初始化
│   ├── 06-deploy-app.ps1    发布应用
│   └── 07-verify.ps1        20 项上线验收
│
└── 图片数据库存储功能说明.md
```

---

## 本地运行

### 1. 环境要求

JDK 17+ · Maven 3.6+ · Node.js 18+ · MySQL 8.0 · Redis 5+

### 2. 初始化数据库

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

脚本默认创建 `toymall` 库并写入 18 张表、94 条商品、5 个分类。

### 3. 启动后端（端口 8080）

修改 `backend/src/main/resources/application.yml` 中的数据库与 Redis 连接信息，然后：

```bash
cd backend
mvn spring-boot:run
```

### 4. 启动前端（端口 3000）

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:3000`。

### 5. 可选：启用 AI 能力

- **知识库问答 / 语义增强**：设置环境变量 `DEEPSEEK_API_KEY`（或填写 `application.yml` 中的 `toymall.ai.deepseek.api-key`），重启后端后由 `/api/ai/chat/status` 的 `deepseekConfigured` 返回 `true`。
- **图片识别**：配置 `toymall.ai.vision.*`（兼容 OpenAI 协议的视觉模型）。未启用或调用失败时会自动降级为本地特征识别。
- **高德地图**：`cp frontend/.env.example frontend/.env`，填入 `VITE_AMAP_KEY`（在 [高德开放平台](https://lbs.amap.com/) 创建 Web 端 JS API Key）。

> 未配置以上能力时，平台所有基础功能仍可正常使用，AI 相关功能自动降级为本地规则引擎。

### 初始账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 平台管理员 | `admin` | `admin123` |
| 商家 | `popmart_admin` / `dimoo_admin` | `seller123` |
| 测试用户 | `testuser` | `user123` |

> ⚠️ 管理员与商家密码在服务启动时会被重置为默认值，正式使用前请务必修改。

---

## 部署

`deploy/` 目录提供了一套面向 Windows Server 的自动化部署脚本，可完成环境安装、数据库初始化、应用发布、服务注册与上线验收。

```powershell
cd deploy
.\build-package.ps1          # 打包（约 300MB，含 JDK/MySQL/Redis/Nginx 离线安装包）
```

把产物上传到服务器后以管理员身份执行：

```powershell
.\deploy-all.ps1             # 全流程部署
.\07-verify.ps1              # 20 项上线验收
```

仅更新应用（代码变更后发版）：

```powershell
.\deploy-all.ps1 -SkipInstall
```

详细说明见 [`deploy/README.md`](deploy/README.md)。

---

## 说明

- 仓库内不包含任何密钥。大模型 Key 通过环境变量注入，地图 Key 通过前端 `.env` 注入（`.env` 已被忽略，`.env.example` 提供模板）。
- 商品图片体积较大，默认不入库，可通过数据库或 CDN 加载。
- 本项目为个人学习与作品展示项目，支付环节为模拟实现，未接入真实支付渠道。
