// filename: UserApi.java
package com.deloitte.its.issueservice.client;

import com.deloitte.its.issueservice.client.UserClient.UserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface UserApi {

    @GetMapping("/api/v1/users/{userId}")
    UserInfo getUser(@PathVariable("userId") Integer userId);
}
