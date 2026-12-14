package com.neusoft.tijiancms;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置
 *
 * 职责：解决浏览器"同源策略"导致的跨域请求被拦截问题。
 * 背景：管理端前端(tijiancmsfront, 如 localhost:8080) 与本后端
 * (localhost:8083) 端口不同，属于不同"源"，浏览器默认会拦截
 * Ajax 响应；本配置统一在服务端放行（CORS 跨域资源共享）。
 *
 * 涉及的技术点：
 * 1. @Configuration：Spring 配置类，启动时被加载；
 * 2. 实现 WebMvcConfigurer 接口：以回调方式定制 SpringMVC 行为
 *    （此处重写 addCorsMappings 注册跨域规则）；
 * 3. 浏览器对非简单请求会先发 OPTIONS 预检请求，allowedMethods 中
 *    包含 OPTIONS 才能让预检通过。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 注册全局跨域映射规则。
     * 业务步骤：
     * 1. addMapping("/**")：对所有接口路径生效；
     * 2. allowedOriginPatterns("*")：允许任意来源（教学项目放开限制，
     *    生产环境应写死前端域名——评审时可指出这是安全改进点）；
     * 3. allowedMethods：放行 增删改查用到的 HTTP 方法（含 OPTIONS 预检）；
     * 4. allowedHeaders("*")：允许请求携带任意请求头（如 Content-Type: application/json）。
     *
     * @param registry Spring 提供的跨域注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 注册跨域映射：对后端所有接口路径（/**）生效
        registry.addMapping("/**")
                // 允许任意来源发起跨域请求（教学项目放开限制，生产环境应写死前端域名）
                .allowedOriginPatterns("*")
                // 放行增删改查用到的 HTTP 方法，其中 OPTIONS 是浏览器预检请求必须的
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 允许请求携带任意请求头（如 Content-Type: application/json）
                .allowedHeaders("*");
    }
}
