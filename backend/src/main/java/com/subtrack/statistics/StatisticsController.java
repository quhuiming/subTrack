package com.subtrack.statistics;

import com.subtrack.common.api.ApiResponse;
import com.subtrack.statistics.vo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class StatisticsController {
    private final StatisticsService statisticsService;

    @GetMapping("/home/dashboard")
    public ApiResponse<DashboardVo> dashboard(@RequestParam(required = false) String month) {
        return ApiResponse.ok(statisticsService.dashboard(month));
    }

    @GetMapping("/statistics/overview")
    public ApiResponse<StatisticsOverviewVo> overview(@RequestParam(required = false) String month) {
        return ApiResponse.ok(statisticsService.overview(month));
    }

    @GetMapping("/statistics/category-share")
    public ApiResponse<List<CategoryShareVo>> categoryShare(@RequestParam(required = false) String month) {
        return ApiResponse.ok(statisticsService.categoryShare(month));
    }

    @GetMapping("/statistics/monthly-trend")
    public ApiResponse<List<MonthlyTrendVo>> monthlyTrend() {
        return ApiResponse.ok(statisticsService.monthlyTrend());
    }

    @GetMapping("/statistics/top-spending")
    public ApiResponse<List<TopSpendingVo>> topSpending(@RequestParam(required = false) String month) {
        return ApiResponse.ok(statisticsService.topSpending(month));
    }

    @GetMapping("/statistics/subscription-monthly-cost")
    public ApiResponse<SubscriptionMonthlyCostVo> subscriptionMonthlyCost() {
        return ApiResponse.ok(statisticsService.subscriptionMonthlyCost());
    }
}
