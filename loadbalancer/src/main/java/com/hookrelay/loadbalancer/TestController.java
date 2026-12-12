package com.hookrelay.loadbalancer;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {

    private final DemoClientService service;

    public TestController(DemoClientService service) {
        this.service = service;
    }

    @GetMapping("/load")
    public String load() {
        return service.getResponse();
    }
}