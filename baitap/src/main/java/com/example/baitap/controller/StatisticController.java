package com.example.baitap.controller;

import java.math.BigDecimal;
import com.example.baitap.common.ApiResponse;
import com.example.baitap.common.StatisticMethod;
import com.example.baitap.dto.response.statistic.CustomerBalanceResponse;
import com.example.baitap.dto.response.statistic.OverviewStatisticResponse;
import com.example.baitap.dto.response.statistic.TransactionStatisticResponse;
import com.example.baitap.service.StatisticService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticController {
    private final StatisticService statisticService;

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<OverviewStatisticResponse>> overview(
            @RequestParam(defaultValue = "SQL") StatisticMethod method) {
        return ResponseEntity.ok(ApiResponse.ok(statisticService.getOverview(method)));
    }

    /** ?top=5 để lấy top 5 khách hàng có tổng số dư cao nhất **/
    @GetMapping("/customers") 
    public ResponseEntity<ApiResponse<List<CustomerBalanceResponse>>> customers(
            @RequestParam(defaultValue = "SQL") StatisticMethod method,
            @RequestParam(required = false) Integer top) {
        return ResponseEntity.ok(ApiResponse.ok(statisticService.getCustomerBalances(method, top)));
    }
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<TransactionStatisticResponse>> transactions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso= DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "SQL") StatisticMethod method) {
        return ResponseEntity.ok(ApiResponse.ok(statisticService.getTransactionStatistics(fromDate, toDate, method)));
    }
}
