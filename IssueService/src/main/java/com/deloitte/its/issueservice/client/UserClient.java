// filename: UserClient.java
package com.deloitte.its.issueservice.client;

import com.deloitte.its.issueservice.exception.ApiException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class UserClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserInfo(Integer userId, String name, String email, String role) { }

    private final UserApi userApi;

    public UserClient(UserApi userApi) {
        this.userApi = userApi;
    }

    /** Returns the user, or null if User Service answers 404. */
    public UserInfo findUser(Integer userId) {
        try {
            return userApi.getUser(userId);
        } catch (FeignException.NotFound e) {
            return null;
        } catch (FeignException e) {
            // covers connection refused, timeouts, 5xx and "no instance in Eureka" (503)
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "User Service is unavailable");
        }
    }
}
