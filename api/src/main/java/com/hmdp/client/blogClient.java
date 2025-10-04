package com.hmdp.client;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient("blog-service")
public interface blogClient {

}
