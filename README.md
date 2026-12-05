# 学生信息管理 API

使用 Java 17、Spring Boot、JdbcTemplate 和 H2 实现的课程实践。提供学生列表、新增、按学号查询和删除接口，并配有一个原生 JavaScript 页面。

## 在本机运行

安装 JDK 17 和 Maven，然后在项目根目录执行：

~~~bash
mvn clean package
java -jar target/L10StudentJdbc-1.0.0.jar
~~~

访问 <http://127.0.0.1:8080/>。可以用虚构姓名和测试学号体验操作。服务默认只监听本机，数据保存在运行目录的 `data/` 下。关闭程序后从同一目录重新启动，已保存的记录仍可查询。

## 接口

| 方法 | 路径 | 预期状态 |
| --- | --- | --- |
| GET | `/api/students` | 200，学生列表 |
| POST | `/api/students` | 201，新增记录 |
| GET | `/api/students/{sid}` | 200，单条记录 |
| DELETE | `/api/students/{sid}` | 204，删除完成 |

新增记录时发送 JSON，例如 `{"sid":"90000001","name":"演示学生","major":"计算机科学与技术"}`。输入不合法、记录不存在和学号重复分别返回 400、404 和 409。SQL 使用参数绑定，H2 用文件模式保留数据。

JdbcTemplate 的用法参考 [Spring 官方指南](https://github.com/spring-guides/gs-relational-data-access)。
