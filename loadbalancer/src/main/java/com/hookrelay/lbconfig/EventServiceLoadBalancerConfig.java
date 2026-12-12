package com.hookrelay.lbconfig;

import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.ServiceInstanceListSuppliers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventServiceLoadBalancerConfig {


    @Bean
    public ServiceInstanceListSupplier serviceInstanceListSupplier() {
        return ServiceInstanceListSuppliers.from(
                "event-service",
                new DefaultServiceInstance(
                        "event-service-1",
                        "event-service",
                        "localhost",
                        8081,
                        false
                ),
                new DefaultServiceInstance(
                        "event-service-2",
                        "event-service",
                        "localhost",
                        8082,
                        false
                )
//                , new DefaultServiceInstance(
//                        "event-service-3",
//                        "event-service",
//                        "localhost",
//                        8083,
//                        false
//                ), new DefaultServiceInstance(
//                        "event-service-4",
//                        "event-service",
//                        "localhost",
//                        8084,
//                        false
//                ),
//                new DefaultServiceInstance(
//                        "event-service-5",
//                        "event-service",
//                        "localhost",
//                        8085,
//                        false
//                )
        );
    }
}