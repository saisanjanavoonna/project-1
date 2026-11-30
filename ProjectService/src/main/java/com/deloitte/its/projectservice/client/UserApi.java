package com.deloitte.its.projectservice.client;

import com.deloitte.its.projectservice.client.UserClient.UserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service") // the name registered in Eureka
public interface UserApi {

    @GetMapping("/api/users/{userId}")
    UserInfo getUser(@PathVariable("userId") Integer userId);
}
  