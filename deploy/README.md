# ToyMall 部署手册（阿里云 Windows Server）

> 目标机器：`iZw8f0dcqq8marZ` — Windows Server 2025 数据中心版 / 2 核 2 GiB / 系统盘 40 GiB / 私网 `172.30.70.218`

---

## 0. 先看这一节：现在为什么还上不了线

登录阿里云控制台核对，这台实例当前有两处卡点，**必须在控制台操作，脚本替代不了**：

| 卡点 | 现状 | 影响 |
|---|---|---|
| 公网 IP | **未绑定**（带宽 0 Mbps） | 外网访问不了网站；服务器自己也下载不了 JDK/MySQL 安装包 |
| 安全组 | 未知 | 即使绑了 IP，80 端口不放行照样打不开 |

### 需要你在控制台做的两件事

1. **分配公网 IP / 绑定弹性公网 IP（EIP）**
   实例详情页 → 公网 IP 一栏 → 「分配公网 IP」或「绑定弹性公网 IP」。
   计费选**按使用流量**，带宽峰值建议 **5 Mbps**（上传约 300 MB 的部署包大概 8 分钟）。

2. **安全组放行入方向端口**
   实例 → 网络与安全组 → 安全组 → 配置规则 → 入方向 → 手动添加：

   | 端口 | 授权对象 | 用途 |
   |---|---|---|
   | 80 | 0.0.0.0/0 | 网站访问 |
   | 3389 | 你本机的公网出口 IP（不要用 0.0.0.0/0） | 远程桌面 |
   | 22 | 你的出口 IP（可选） | 见第 8 节「让我远程接手」 |

> 这两个动作做完之前，任何部署方案都只能「准备好、上不去」。

---

## 1. 部署架构

```
            互联网
              │  80
        ┌─────▼──────────────────────────────────────┐
        │  Nginx (Windows 服务 toymall-nginx)  :80   │
        │    /            → C:\toymall\web (Vue 静态)│
        │    /api/        → 127.0.0.1:8080           │
        │    /uploads/    → 127.0.0.1:8080           │
        └─────┬──────────────────────────────────────┘
              │
   ┌──────────▼───────────────┐   ┌──────────────────┐
   │ Spring Boot 3.2 :8080    │──▶│ MySQL 8.0  :3306 │
   │ 服务 toymall-backend     │   │ 服务 ToyMall-MySQL│
   │ JDK 17, -Xmx384m         │   └──────────────────┘
   └──────────┬───────────────┘   ┌──────────────────┐
              └──────────────────▶│ Redis    :6379   │
                                  │ 服务 ToyMall-Redis│
                                  └──────────────────┘
```

所有组件都装在 `C:\toymall` 下，互相只走 `127.0.0.1`，**3306 / 6379 / 8080 都不对外暴露**，只有 80 开给公网。

```
C:\toymall\
├─ app\           后端 jar + uploads + logs
├─ web\           前端 dist
├─ conf\          application-prod.yml、mysql-client.cnf
├─ sql\           schema.sql
├─ runtime\jdk17\ JDK 17（免安装）
├─ mysql\         MySQL 8.0（免安装）+ data
├─ redis\         Redis 5.0（Windows 移植版）
├─ nginx\         Nginx
├─ services\      WinSW 服务宿主 exe/xml
├─ tools\winsw\   WinSW
├─ payload\       安装包缓存
├─ logs\deploy\   部署日志
└─ install-state.json   ← 生成的数据库密码、JWT 密钥（注意保管）
```

---

## 2. 三步部署（推荐路径）

在**本地开发机**上先打包：

```powershell
cd "D:\BaiduNetdiskDownload\Designer Toy Mall\deploy"
.\build-package.ps1
```

产出 `dist-package\toymall-deploy-<时间戳>.zip`（约 300 MB，已含 JDK/MySQL/Redis/Nginx 安装包，服务器无需外网下载）。

然后把 zip 传到服务器并执行：

```powershell
# 1. 解压到 C:\toymall-deploy
Expand-Archive -Path C:\Users\Administrator\Downloads\toymall-deploy-*.zip -DestinationPath C:\toymall-deploy -Force

# 2. 进目录
cd C:\toymall-deploy

# 3. 放开执行策略并一键部署（必须以管理员身份运行 PowerShell）
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
.\deploy-all.ps1
```

`deploy-all.ps1` 依次执行 00→07，全流程约 **15~25 分钟**（大头是解压 MySQL 和首次启动）。最后一步会打印验收结果和访问地址。

### 如果服务器能出网（绑了 EIP 之后），想省掉 300 MB 上传

```powershell
.\build-package.ps1 -NoPayload     # 只打包代码，约 290 MB → 40 MB
```

服务器上装包改为现场下载（`01~04` 各自会用阿里云镜像拉安装包）。

---

## 3. 分步执行（一键失败时逐步排查）

| 脚本 | 作用 | 耗时 | 失败看哪里 |
|---|---|---|---|
| `00-preflight.ps1` | 体检：系统/内存/端口/已装组件/外网 | 10 秒 | 直接看输出 |
| `01-install-jdk.ps1` | JDK 17 → `C:\toymall\runtime\jdk17` | 1 分 | 下载失败见第 6 节 |
| `02-install-mysql.ps1` | MySQL 8.0.28 → 服务 `ToyMall-MySQL` | 4 分 | `C:\toymall\mysql\data\error.log` |
| `03-install-redis.ps1` | Redis → 服务 `ToyMall-Redis` | 1 分 | 服务是否 Running |
| `04-install-nginx.ps1` | Nginx → 服务 `toymall-nginx` :80 | 1 分 | `C:\toymall\nginx\logs\error.log` |
| `05-init-database.ps1` | 建库导入 schema + 建业务账号 + 生成生产配置 | 1 分 | 见 3.1 |
| `06-deploy-app.ps1` | 发布 jar/前端，注册 `toymall-backend` | 2 分 | `C:\toymall\app\logs\toymall.log` |
| `07-verify.ps1` | 只读验收 20 项 | 20 秒 | 逐项提示 |

### 3.1 数据库相关的两个注意点

- `05-init-database.ps1` 会执行 `schema.sql`，而 `schema.sql` 开头是 `DROP DATABASE IF EXISTS toymall`。
  所以脚本**默认拒绝**在已有同名库的机器上跑，要重建必须显式加 `-Force`：

  ```powershell
  .\05-init-database.ps1 -Force
  ```

- 想保留现有数据、只补缺失表，就别跑 05，直接跑 06。

### 3.2 只更新应用（改代码后重新发布）

```powershell
.\deploy-all.ps1 -SkipInstall
```

不动 MySQL/Redis/Nginx/数据库，只换 jar 和前端静态文件并重启后端。

---

## 4. 验收

```powershell
.\07-verify.ps1
```

会逐项检查并打印 PASS/FAIL：

- 4 个服务 Running（MySQL / Redis / backend / nginx）
- 4 个端口在监听
- 数据库能查到商品
- 后端 `/api/products`、`/api/categories`、`/api/banners` 返回 `code: 200`
- 走 Nginx 的首页、SPA 路由兜底、静态资源、`/api` 反代
- 商品图片可访问
- 各进程内存占用与整体内存使用率（超过 90% 会给出告警）

访问地址：

| 端 | 地址 |
|---|---|
| 商城前台 | `http://<公网IP>/` |
| 平台后台 | `http://<公网IP>/admin` |
| 商家后台 | `http://<公网IP>/seller` |

**初始账号（部署后请立刻改）：**

| 角色 | 账号 | 密码 | 来源 |
|---|---|---|---|
| 平台管理员 | `admin` | `admin123` | `AdminUserService.initAdmin()` 每次启动重置 |
| 商家 | `popmart_admin` / `dimoo_admin` | `seller123` | `SellerUserService.initSellerUsers()` |
| 测试用户 | `testuser` | `user123` | `schema.sql` 种子数据 |

---

## 5. 日常运维

```powershell
# 查看状态
Get-Service ToyMall-*,toymall-*

# 重启后端（改完配置或发版后）
Restart-Service toymall-backend

# 看后端日志
Get-Content C:\toymall\app\logs\toymall.log -Tail 100 -Wait

# 看 Nginx 访问日志
Get-Content C:\toymall\nginx\logs\access.log -Tail 50

# 备份数据库
& C:\toymall\mysql\bin\mysqldump.exe --defaults-extra-file=C:\toymall\conf\mysql-client.cnf `
    --single-transaction --routines toymall |
  Out-File C:\toymall\backup\toymall-$(Get-Date -f yyyyMMdd-HHmm).sql -Encoding utf8

# 停止整站
Stop-Service toymall-nginx,toymall-backend
```

发新版：本地 `build-package.ps1` → 上传新 jar/dist → 服务器上 `.\deploy-all.ps1 -SkipInstall`。

---

## 6. 常见问题

**Q: 端口 80 被占用，04 报错**
Windows Server 若装了 IIS（服务 `W3SVC`），会占 80。

```powershell
Stop-Service W3SVC -Force; Set-Service W3SVC -StartupOption Disabled
# 或改 Nginx 监听端口：C:\toymall\nginx\conf\nginx.conf 里 listen 80 改 8081，
# 并在安全组放行 8081
```

**Q: 下载安装包失败（GitHub 超时）**
China 区域访问 GitHub 不稳定。用离线包：

```powershell
# 本地执行，把安装包下到 deploy\payload\
.\prepare-payload.ps1
```
然后把整个 `deploy` 目录一起传到服务器，脚本会优先使用 `payload\` 里的文件。

**Q: 提示「无法加载文件 … 因为在此系统上禁止运行脚本」**

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
```

**Q: 后端起来了但页面 502**
说明 Nginx 正常、后端没起。看 `C:\toymall\app\logs\toymall.log`；最常见是数据库密码不对（`install-state.json` 丢了就重跑 `05 -Force` 会重新生成并覆盖配置）。

**Q: 内存不够 / 系统卡**
2 GiB 跑 Windows Server + MySQL + Java 本来就紧。脚本已经调过：

- JVM：`-Xmx384m`、SerialGC、Metaspace 192m
- MySQL：`innodb_buffer_pool_size=128M`、`performance_schema=OFF`
- Redis：`maxmemory 96mb`
- Tomcat：`max-threads=40`

仍吃紧就升级到 **4 GiB**（这是最省事的一步），或把 `-Xmx` 降到 `-Xmx256m`。

**Q: 中文乱码**
`schema.sql` 是 UTF-8，导入时脚本已带 `--default-character-set=utf8mb4`。若手工导入务必加这个参数，否则中文会变成问号。

---

## 7. 已验证 / 未验证（如实说明）

在本地 Windows（同版本 PowerShell 5.1）上已实测通过：

| 项目 | 结果 |
|---|---|
| `schema.sql` 导入 MySQL 8 | 通过：18 张表、94 条商品、5 个分类、1 个管理员 |
| 用 `application-prod.yml` 启动 jar | 通过：5 个接口全部 `code: 200`，进程 RSS 271 MB |
| `nginx.conf` 语法 + 静态 + SPA 兜底 + `/api` 反代 | 通过：首页 200、`/products/1` 回退 index.html、反代 200 |
| 中文带空格图片名 `DIMOO 如果今天是初八….jpg` | 通过：HTTP 200 `image/jpeg` 2.4 MB |
| `my.ini` | `mysqld --validate-config` 通过 |
| 12 个部署脚本 | 语法解析 0 错误，`00-preflight.ps1` 实跑通过 |

**未验证**（必须在真实服务器上跑）：

- 服务注册（WinSW / `mysqld --install` / `redis-server --service-install`）——本机没有管理员权限，没法测
- 首次安装的下载速度与整体耗时
- 2 GiB 内存下的实际稳定性

所以：**05/06 之后的 `07-verify.ps1` 是真正的验收关口**，请以它的输出为准。

---

## 8. 安全清单（上线后请逐条处理）

1. **改掉默认管理员密码** —— 注意：`AdminUserService.initAdmin()` 在**每次启动**都会把 `admin` 密码重置成 `admin123`。
   也就是说在界面上改密码，重启后又变回 `admin123`。这是代码逻辑问题，建议改成「仅在账号不存在时插入」。
   同样的问题在 `SellerUserService.initSellerUsers()`（`seller123` / 每次启动重置）。

2. 不要把 `C:\toymall\install-state.json` 外传，里面有数据库密码和 JWT 密钥。

3. 3389 安全组只放行你自己的出口 IP；用完可以临时关闭。

4. 定期备份：`C:\toymall\backup\`，以及 `install-state.json`。

5. 数据库 root 密码由脚本随机生成，业务用的是只有 `toymall.*` 权限的独立账号，不要改回 root。

---

## 9. 备选：让我远程接手全程部署

我这边没有到 `172.30.70.218` 的路由（私网地址，走不到）。如果你希望我直接连上去装，需要你在服务器上执行一次（开 OpenSSH Server）：

```powershell
Add-WindowsCapability -Online -Name OpenSSH.Server~~~~0.0.1.0
Set-Service sshd -StartupType Automatic
Start-Service sshd
New-NetFirewallRule -DisplayName "OpenSSH" -Direction Inbound -Protocol TCP -LocalPort 22 -Action Allow
```

再在安全组放行 22，把**公网 IP + administrator 密码**给我，剩下的（装 JDK/MySQL/Redis/Nginx、建库、发版、验收、改密码）我全部接手。
注意：密码会出现在本次会话记录里，介意的话用密钥登录方式。
