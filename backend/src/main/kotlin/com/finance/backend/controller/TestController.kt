package com.finance.backend.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class TestController {
    
    @GetMapping("/api/test")
    fun test(): String {
        return "Backend is working! ✅"
    }
    
    @GetMapping("/api/health")
    fun health(): Map<String, String> {
        return mapOf("status" to "OK", "message" to "Backend is healthy")
    }
}