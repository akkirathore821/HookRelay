package com.hookrelay.loadbalancer;

import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.ServiceInstanceListSuppliers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;


@Configuration
public class LoadBalancerConfig {

    @Bean
    ServiceInstanceListSupplier serviceInstanceListSupplier() {

        return ServiceInstanceListSuppliers.from(
                "event-service",

                new DefaultServiceInstance(
                        "instance2",
                        "event-service",
                        "localhost",
                        8081,
                        false
                ),new DefaultServiceInstance(
                        "instance2",
                        "event-service",
                        "localhost",
                        8082,
                        false
                ),new DefaultServiceInstance(
                        "instance2",
                        "event-service",
                        "localhost",
                        8083,
                        false
                ),new DefaultServiceInstance(
                        "instance2",
                        "event-service",
                        "localhost",
                        8084,
                        false
                ),new DefaultServiceInstance(
                        "instance2",
                        "event-service",
                        "localhost",
                        8085,
                        false
                )
        );
    }
}
