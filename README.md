# 在线文学平台

Spring Boot 3 + MyBatis + Spring Security(JWT) + Vue 3 + Element Plus 的在线文学平台，
含读者/作者/审核员/管理员四类角色、作品与章节、评论点赞收藏、举报审核、后台管理与数据统计。

## 一、本地启动（三步）

1. 复制 `literature-platform/application-local.yaml.example` 为 `literature-platform/application-local.yaml`
2. 填入你自己的 MySQL 密码和 JWT 密钥（密钥至少 32 字节）
3. 该文件已被 `.gitignore` 忽略，**不要提交**

> 缺了第 1 步会启动失败，典型报错是 `Access denied ... (using password: NO)` 或
> `WeakKeyException: key byte array is 0 bits`——原因不是代码，是 `application.yaml` 里的
> `${DB_PASSWORD:}` / `${JWT_SECRET:}` 占位符没取到值。

## 二、数据库

- 库名：`lit_platform`，字符集 `utf8mb4`
- 建表脚本：仓库根目录 `lit_platform.sql`
- 需要的关键索引：`sys_user.username`（唯一）、`sys_user.uk_email`（唯一，允许 NULL）
- `sys_user` 采用逻辑删除（`deleted` 字段），`username`/`email` 的唯一索引在逻辑删除后仍占用，
  即"已注销账号的名字不能再次注册"

## 三、启动

后端（工作目录 = `literature-platform`）：

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

前端（工作目录 = `literature-platform-frontend`）：

```bash
npm install
npm run dev                   # http://localhost:5173
```

后端默认 8080，前端 5173，跨域白名单在 `SecurityConfig#corsConfigurationSource` 里配置。

## 四、打包部署的两个硬约束

1. **上传目录是相对工作目录的**：`file.upload-dir: ./uploads/`，静态映射也用同一个配置项。
   所以 `java -jar` 必须在放 jar 的那个目录下执行，否则"上传成功、图片 404"。
2. **前端地址**：`npm run build` 后要检查 `grep -r "localhost:8080" dist/` 是否为空，
   源码改了不等于产物改了。

## 五、约定

- SQL 统一写在 Mapper 接口的注解里（`@Select` / `<script>`），不使用 XML
- 业务错误统一抛 `BusinessException(code, msg)`，由 `GlobalExceptionHandler` 转成统一 JSON
- 实体与 DTO 统一用 Lombok `@Data`
