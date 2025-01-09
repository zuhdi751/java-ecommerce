package com.fastcampus.zdecom.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
@SecurityRequirement(name = "Bearer")
public class HelloController {

    @RequestMapping
    public String sayHello() {
        return "Hello world";
    }
}
