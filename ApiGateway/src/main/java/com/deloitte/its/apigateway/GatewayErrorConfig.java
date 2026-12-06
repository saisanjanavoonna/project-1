package com.deloitte.its.apigateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.AbstractHandlerExceptionResolver;

@Configuration
class GatewayErrorConfig {
    @Bean
    HandlerExceptionResolver downstreamUnavailableHandler() {
        return new AbstractHandlerExceptionResolver() {
            @Override
            protected ModelAndView doResolveException(jakarta.servlet.http.HttpServletRequest request,
                    jakarta.servlet.http.HttpServletResponse response, Object handler, Exception failure) {
                if (!request.getRequestURI().startsWith("/api/") || response.isCommitted()) {
                    return null;
                }

                if (failure instanceof ResourceAccessException
                        || (failure instanceof HttpServerErrorException downstream
                        && downstream.getStatusCode().value() == 503)) {
                    response.setStatus(503);
                    return new ModelAndView();
                }
                return null;
            }

            @Override
            public int getOrder() {
                return HIGHEST_PRECEDENCE;
            }
        };
    }
}
