package com.neusoft.tijiancms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 熙心健康体检预约系统——医生端后台管理系统的 Spring Boot 启动类（程序入口）
 *
 * 职责：
 * 1. 启动内嵌 Tomcat（端口 8083，见 application.yml 的 server.port）；
 * 2. 触发 Spring 组件扫描（扫描本类所在包 com.neusoft.tijiancms 及其子包，
 *    把 @RestController/@Service 等注解标注的类注册为 Bean）；
 * 3. 加载 application.yml 配置（数据源、MyBatis 等）。
 *
 * 涉及的技术点：
 * 1. @SpringBootApplication：组合注解 = @Configuration（配置类）
 *    + @EnableAutoConfiguration（自动装配：根据 classpath 自动配置
 *    数据源/HikariCP 连接池/SpringMVC 等）+ @ComponentScan（组件扫描）；
 * 2. @MapperScan("com.neusoft.tijiancms.mapper")：让 MyBatis 扫描 mapper
 *    包下全部接口，为每个接口生成动态代理对象并注册进 Spring 容器，
 *    这样 @Autowired 才能注入 Mapper（SQL 实现在 resources/mapper/*.xml）。
 *
 * 分层架构总览（评审讲解用）：
 *   前端 tijiancmsfront(Vue3) --HTTP/JSON--> Controller(@RestController)
 *   --> Service(@Service 业务逻辑) --> Mapper(接口+XML 的 SQL) --> MySQL(tijian 库)
 */
@SpringBootApplication
@MapperScan("com.neusoft.tijiancms.mapper")
public class TijianCmsServerApplication {

    /**
     * main 方法：JVM 程序入口。
     * SpringApplication.run 内部会：创建 Spring 容器 → 自动装配 →
     * 启动内嵌 Tomcat → 监听 8083 端口等待前端请求。
     *
     * @param args 命令行启动参数（本项目中未使用）
     */
    public static void main(String[] args) {
        // 启动 Spring Boot 应用：创建 IoC 容器 → 自动装配 → 启动内嵌 Tomcat 监听 8083 端口
        SpringApplication.run(TijianCmsServerApplication.class, args);
    }
}
