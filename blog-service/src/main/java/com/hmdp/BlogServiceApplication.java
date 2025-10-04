package com.hmdp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
@EnableFeignClients(basePackages = "com.hmdp.client")
@SpringBootApplication
public class BlogServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlogServiceApplication.class, args);
    }


    //创建一个内部类模拟执行任务
    @RestController
    public class ProciderController{
        //@value用于动态读取配置文件中的数据
        //${}表达式中的；后面为表达式默认数据
        @Value("${server.port:8081}")
        private String server;


        //基于此方法实现祖父的回显，访问localhost:8081/provider/echo/nacos
        @GetMapping("provider/echo/{msg}")
        public String deRestEchol(@PathVariable("msg") String msg){
            return server+":hello!sayhitolver"+msg;
        }
    }

}
