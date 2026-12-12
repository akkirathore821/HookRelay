package com.hookrelay.loadbalancer;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class DemoClientService {

    private final RestClient restClient;

    public DemoClientService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public String getResponse() {

        return restClient.get()
                .uri("http://event-service/api/hello")
                .retrieve()
                .body(String.class);
    }
}