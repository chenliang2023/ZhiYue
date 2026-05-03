# HCI Project Backend

这是一个基于 Spring Boot 的后端项目，为 HCI 项目提供 API 服务。

## 系统要求

- Java JDK 8 （请勿使用过高版本）
- Maven 3.6 或更高版本
- MySQL 8.0 或更高版本

## 数据库配置

本项目使用 MySQL 作为数据库管理系统。在运行项目之前，请确保已正确配置 MySQL 数据库。


### 1.创建数据库

登录 MySQL 并创建项目所需的数据库：

```sql
mysql -u root -p
CREATE DATABASE epub_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;
```

### 2.配置数据库连接（一般情况配置密码和用户名即可）

在 `src/main/resources/application.properties` 文件中配置如下：

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/epub_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA 配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```
## 快速开始

### 1. 配置环境

确保已安装 Java JDK 1.8 和 Maven，并正确配置环境变量：

```bash
java -version
mvn -version
```

> **IDE 用户提示**：在项目结构中将 JDK 设置为 1.8。

### 2. 构建项目

```bash
mvn clean install
```

### 3. 运行项目

#### 方式一：使用 Maven 运行
```bash
mvn spring-boot:run
```

#### 方式二：使用 JAR 文件运行
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

#### 方式三：使用 IDE 运行（推荐）
直接运行 `DemoApplication.java` 主类（适用于 IntelliJ IDEA / Eclipse）。

### 4. 访问应用

项目启动后，默认访问地址为：

- **API 基础地址**：`http://localhost:8080`

## 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/example/        # Java 源代码（Controller / Service / Entity 等）
│   └── resources/
│       └── application.properties  # 配置文件
└── test/                       # 单元测试代码
```

## 端口配置

如需修改服务端口，在 `application.properties` 中添加或修改：

```properties
server.port=8080
```