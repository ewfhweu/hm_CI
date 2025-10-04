package com.hmdp.client;


import org.springframework.cloud.openfeign.FeignClient;

@FeignClient("order-service")
public interface orderClient {
}
