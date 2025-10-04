package com.hmdp.client;


import org.springframework.cloud.openfeign.FeignClient;

@FeignClient("shop-service")
public interface shopClient {
}
