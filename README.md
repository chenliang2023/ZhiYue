# ZhiYue — 知阅

一个基于 **Spring Boot** + **Vue 3** 的在线阅读与知识管理平台。

## 项目结构

```
ZhiYue/
├── backend/          # Spring Boot 后端
│   ├── src/          # Java 源码
│   ├── pom.xml       # Maven 配置
│   └── Dockerfile    # 后端容器化
├── frontend/         # Vue 3 + Vite 前端
│   ├── src/          # Vue 源码
│   ├── index.html    # 入口
│   └── vite.config.js
└── README.md
```

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot, Maven, MySQL |
| 前端 | Vue 3, Vite |
| 部署 | Docker |

## 快速开始

### 后端

```bash
cd backend
mvn spring-boot:run
```

需配置 MySQL 数据库，连接信息见 `application.yml`。

### 前端

```bash
cd frontend
npm install
npm run dev
```

## 许可证

[MIT](backend/LICENSE)
