package com.finance.backend.controller

import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.http.ResponseEntity
import org.springframework.http.HttpStatus
import com.finance.backend.service.AnalyticsService
import com.finance.shared.models.DashboardData

@RestController
@RequestMapping("/api/analytics")
class AnalyticsController(
    private val analyticsService: AnalyticsService
) {
    
    @GetMapping("/dashboard")
    fun getDashboard(@RequestParam userId: Long): ResponseEntity<DashboardData> {
        return try {
            val dashboardData = analyticsService.getDashboardData(userId)
            ResponseEntity.ok(dashboardData)
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }
}