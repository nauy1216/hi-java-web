# tomcat-example

`tomcat-example` 是一个原生 Tomcat / Servlet 示例项目。

它的目的不是封装框架，而是让你先体验传统 Java Web 的写法：

```text
浏览器 / curl
-> Tomcat
-> web.xml
-> HttpServlet
-> JDBC
-> MySQL
```

后面实现 `mini-spring-mvc` 时，可以把它作为对照：看看 MVC 框架到底帮我们省掉了哪些重复工作。

## 项目特点

- 使用 Gradle `war` 插件
- 使用 `javax.servlet.http.HttpServlet`
- 使用 `WEB-INF/web.xml` 配置 Servlet 映射
- 使用原生 JDBC 查询 MySQL
- 不引入 Spring、mini-spring、mini-tomcat
- 只写两个查询接口：`/students` 和 `/teachers`

## 数据库要求

默认连接前面 Docker 中准备好的 MySQL 5.6：

| 配置 | 默认值 |
| --- | --- |
| JDBC URL | `jdbc:mysql://127.0.0.1:3306/example?useUnicode=true&characterEncoding=utf8&useSSL=false` |
| 用户名 | `root` |
| 密码 | `123456` |
| 数据库 | `example` |

表来自：

```text
docker/mysql56/initdb/01-create-example.sql
```

如果需要覆盖数据库连接配置，可以设置环境变量：

```bash
export TOMCAT_EXAMPLE_DB_URL='jdbc:mysql://127.0.0.1:3306/example?useUnicode=true&characterEncoding=utf8&useSSL=false'
export TOMCAT_EXAMPLE_DB_USER='root'
export TOMCAT_EXAMPLE_DB_PASSWORD='123456'
```

## 构建 WAR

在项目根目录执行：

```bash
./gradlew :tomcat-example:war
```

生成文件：

```text
tomcat-example/build/libs/tomcat-example.war
```

## 在 IDEA 中运行

前提：本机已经安装 Tomcat 9。

推荐 Tomcat 9 的原因：

- Tomcat 9 使用 `javax.servlet.*`
- 这个项目使用 Servlet 4.0 API
- Tomcat 10 开始改为 `jakarta.servlet.*`，包名不同，不适合这个示例

IDEA 配置步骤：

1. 打开 `Run/Debug Configurations`
2. 点击 `+`
3. 选择 `Tomcat Server -> Local`
4. 选择本机 Tomcat 9 目录
5. 打开 `Deployment`
6. 点击 `+`
7. 选择 `Artifact`
8. 选择 `tomcat-example:war exploded`
9. 一定要检查 `Application context`

IDEA 可能会自动生成一个很长的上下文路径，例如：

```text
/Gradle___com_example___tomcat_example_war
```

如果这里不改，你访问 `/tomcat-example/students` 就会 404。

建议把 `Application context` 手动改成：

```text
/tomcat-example
```

启动后访问：

```text
http://localhost:8080/tomcat-example/students
http://localhost:8080/tomcat-example/teachers
```

如果你把 Application context 改成 `/`，则访问：

```text
http://localhost:8080/students
http://localhost:8080/teachers
```

## 404 排查

如果访问：

```text
http://localhost:8080/tomcat-example/students
```

返回 404，先看 IDEA 的 Tomcat `Deployment` 页签里应用的 `Application context`。

最终访问路径规则是：

```text
http://localhost:8080/{Application context}/students
http://localhost:8080/{Application context}/teachers
```

例如 IDEA 当前生成的是：

```text
/Gradle___com_example___tomcat_example_war
```

那真实访问路径就是：

```text
http://localhost:8080/Gradle___com_example___tomcat_example_war/students
http://localhost:8080/Gradle___com_example___tomcat_example_war/teachers
```

如果你想使用文档里的地址：

```text
http://localhost:8080/tomcat-example/students
http://localhost:8080/tomcat-example/teachers
```

就必须把 `Application context` 改成：

```text
/tomcat-example
```

改完后重启 Tomcat。

## 接口一：查询学生

请求：

```http
GET /students
```

完整 URL 示例：

```bash
curl 'http://localhost:8080/tomcat-example/students'
```

支持参数：

| 参数 | 说明 | 示例 |
| --- | --- | --- |
| `id` | 按学生 ID 精确查询 | `/students?id=1` |
| `student_no` | 按学号精确查询 | `/students?student_no=S20260001` |
| `name` | 按姓名模糊查询 | `/students?name=张` |
| `limit` | 限制返回条数，默认 100，最大 500 | `/students?limit=10` |

示例：

```bash
curl 'http://localhost:8080/tomcat-example/students?id=1'
curl 'http://localhost:8080/tomcat-example/students?student_no=S20260001'
curl 'http://localhost:8080/tomcat-example/students?name=张&limit=10'
```

响应示例：

```json
[
  {
    "id": 1,
    "studentNo": "S20260001",
    "name": "张三",
    "gender": "male",
    "age": 18,
    "className": "一班",
    "phone": "13800000001",
    "email": "zhangsan@example.com",
    "createdAt": "2026-07-24 10:00:00.0",
    "updatedAt": "2026-07-24 10:00:00.0"
  }
]
```

## 接口二：查询老师

请求：

```http
GET /teachers
```

完整 URL 示例：

```bash
curl 'http://localhost:8080/tomcat-example/teachers'
```

支持参数：

| 参数 | 说明 | 示例 |
| --- | --- | --- |
| `id` | 按老师 ID 精确查询 | `/teachers?id=1` |
| `teacher_no` | 按工号精确查询 | `/teachers?teacher_no=T20260001` |
| `name` | 按姓名模糊查询 | `/teachers?name=王` |
| `subject` | 按学科精确查询 | `/teachers?subject=Java` |
| `limit` | 限制返回条数，默认 100，最大 500 | `/teachers?limit=10` |

示例：

```bash
curl 'http://localhost:8080/tomcat-example/teachers?id=1'
curl 'http://localhost:8080/tomcat-example/teachers?teacher_no=T20260001'
curl 'http://localhost:8080/tomcat-example/teachers?subject=Java'
```

响应示例：

```json
[
  {
    "id": 1,
    "teacherNo": "T20260001",
    "name": "王老师",
    "gender": "male",
    "age": 35,
    "subject": "Java",
    "phone": "13900000001",
    "email": "wang@example.com",
    "createdAt": "2026-07-24 10:00:00.0",
    "updatedAt": "2026-07-24 10:00:00.0"
  }
]
```

## 原生 Tomcat 开发体验重点

这个项目里你会看到：

| 文件 | 作用 |
| --- | --- |
| `build.gradle` | 定义 WAR 项目、Servlet API、MySQL 驱动 |
| `src/main/webapp/WEB-INF/web.xml` | 原生 Servlet 映射配置 |
| `StudentServlet` | 继承 `HttpServlet`，处理 `/students` |
| `TeacherServlet` | 继承 `HttpServlet`，处理 `/teachers` |
| `Database` | 使用 `DriverManager` 获取 JDBC 连接 |
| `JsonUtil` | 不引入 JSON 库，手写简单 JSON 输出 |

这种写法的特点是非常直观，但代码重复也很明显：

- 每个接口都要继承 `HttpServlet`
- 每个接口都要自己解析请求参数
- 每个接口都要自己拼 SQL
- 每个接口都要自己写 JSON
- URL 映射写在 `web.xml`
- 没有统一参数绑定
- 没有统一返回值处理
- 没有依赖注入

后面的 `mini-spring-mvc` 就可以围绕这些痛点逐步封装。
