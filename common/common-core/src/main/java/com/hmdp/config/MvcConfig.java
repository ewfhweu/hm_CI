package com.hmdp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
//Configuration注解表明该类是一个配置类，它允许你通过Java代码来配置Spring应用程序，而不是使用XML文件。Spring容器在启动时会扫描并加载这些配置类。
public class MvcConfig implements WebMvcConfigurer { //WebMvcConfigurer接口允许自定义Spring MVC的配置。通过实现这个接口，可以添加拦截器、视图控制器、视图解析器等。


    public void addInterceptors(InterceptorRegistry registry) {
    }
}