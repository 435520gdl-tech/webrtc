package com.it.gao.webrtcwebsocket.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class A {

    @GetMapping("/a")
    public String a() {
        return "123";
    }

}
