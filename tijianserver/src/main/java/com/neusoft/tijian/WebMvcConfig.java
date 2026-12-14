package com.neusoft.tijian;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * =====================================================================
 * 全局 Web MVC 配置类 —— 跨域(CORS)配置
 * ---------------------------------------------------------------------
 * 【职责】：解决前后端分离架构下的"浏览器同源策略"限制。
 * 【为什么需要它】：H5 前端(tijianfront)开发/部署的地址（如 localhost:8081 或手机端）
 *   与后端服务(localhost:8080)的协议/域名/端口只要有一项不同，浏览器就会拦截 ajax 请求，
 *   控制台报 "has been blocked by CORS policy"。本类通过 CORS 响应头告诉浏览器放行。
 * 【技术点】：
 *   - @Configuration：标记为 Spring 配置类，启动时被扫描加载
 *   - 实现 WebMvcConfigurer 接口：Spring MVC 的回调扩展接口，
 *     重写哪些方法就定制哪部分行为（这里只定制跨域）
 *   - CORS 流程：浏览器发现是跨域请求会先发一个 OPTIONS 预检请求，
 *     后端按下面的配置返回允许的来源/方法/头，浏览器确认后才发真正的业务请求
 * ===================================================================== */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 配置全局跨域规则（课程项目为了调试方便放开了所有限制）
     * 逐项说明：
     *   addMapping("/**")            —— 所有接口路径都应用本跨域规则
     *   allowedOriginPatterns("*")   —— 允许任意来源(域名/端口)访问；生产环境应改成前端具体域名
     *   allowedMethods(...)          —— 允许的 HTTP 方法：查(GET)、增(POST)、改(PUT)、删(DELETE)、预检(OPTIONS)
     *   allowedHeaders("*")          —— 允许请求携带任意请求头（如 Content-Type: application/json）
     * @param registry Spring MVC 提供的跨域注册器，链式调用配置规则
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 所有接口路径(/**)都应用本跨域规则
        registry.addMapping("/**")
                // 允许任意来源(域名/端口)访问；生产环境应改成前端具体域名
                .allowedOriginPatterns("*")
                // 允许的 HTTP 方法：查(GET)、增(POST)、改(PUT)、删(DELETE)、预检(OPTIONS)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 允许请求携带任意请求头（如 Content-Type: application/json）
                .allowedHeaders("*");
    }
}
