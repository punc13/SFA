package com.finance.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan

@SpringBootApplication
@ComponentScan("com.finance.backend.controller")
class BackendApplication

fun main(args: Array<String>) {
    val context = runApplication<BackendApplication>(*args)
    
    // Логируем все бины контроллеров
    val beanNames = context.beanDefinitionNames
    beanNames.filter { it.contains("controller", ignoreCase = true) }
        .forEach { println("✅ Found controller: $it") }
        
    if (beanNames.none { it.contains("controller", ignoreCase = true) }) {
        println("❌ No controllers found!")
    }
}