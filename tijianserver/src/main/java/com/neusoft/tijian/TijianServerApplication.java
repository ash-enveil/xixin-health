package com.neusoft.tijian;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * =====================================================================
 * 熙心健康体检预约系统 —— 用户端后端(tijianserver)启动类（程序唯一入口）
 *
 * 组合多个 Mapper、判断条件、管事务（`@Transactional`）。这是分层的核心价值 —— 一个业务可以跨多个数据源。
 * ---------------------------------------------------------------------
 * 【职责】：整个 Spring Boot 应用的启动入口，运行 main 方法即可在 8080 端口
 *          对外提供 HTTP 服务，供手机 H5 前端(tijianfront)调用。
 * 【技术点】：
 *   - @SpringBootApplication：三个注解的组合体 ——
 *       1) @SpringBootConfiguration：标识这是配置类
 *       2) @EnableAutoConfiguration：开启自动装配（根据 classpath 中的依赖自动配置
 *          内嵌 Tomcat、Spring MVC、Jackson、HikariCP 数据源、MyBatis 等）
 *       3) @ComponentScan：自动扫描本类所在包(com.neusoft.tijian)及其子包下的
 *          @Controller/@Service/@Component 等组件并注册为 Bean
 *   - @MapperScan("com.neusoft.tijian.mapper")：MyBatis 提供的注解，扫描指定包下的
 *     所有 Mapper 接口，为每个接口生成动态代理对象并注册到 Spring 容器 ——
 *     这就是为什么各 Service 里 @Autowired 注入 Mapper 不需要写实现类
 *   - SpringApplication.run(...)：创建并刷新 Spring 容器、启动内嵌 Tomcat（端口来自 application.yml）
 * ===================================================================== */
@SpringBootApplication
@MapperScan("com.neusoft.tijian.mapper")
public class TijianServerApplication {

    /**
     * 程序入口：启动 Spring Boot 应用
     * @param args 命令行参数（可覆盖部分配置，如 --server.port=9090，本项目未使用）
     */
    public static void main(String[] args) {
        // 启动 Spring Boot：创建并刷新 IoC 容器、启动内嵌 Tomcat（端口取自 application.yml 的 server.port=8080）
        SpringApplication.run(TijianServerApplication.class, args);
    }
}
