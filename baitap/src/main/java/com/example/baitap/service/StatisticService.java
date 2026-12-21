package com.example.baitap.service;

import com.example.baitap.common.StatisticMethod;
import com.example.baitap.dto.response.statistic.CustomerBalanceResponse;
import com.example.baitap.dto.response.statistic.OverviewStatisticResponse;
import com.example.baitap.dto.response.statistic.TransactionStatisticResponse;

import java.time.LocalDate;
import java.util.List;

public interface StatisticService {
    OverviewStatisticResponse getOverview(StatisticMethod method);

    /** top = null thì trả về tất cả khách hàng, top = 5 thì lấy 5 khách có tổng số dư cao nhất **/
    List<CustomerBalanceResponse> getCustomerBalances(StatisticMethod method, Integer top);

    TransactionStatisticResponse getTransactionStatistics(LocalDate fromDate, LocalDate toDate, StatisticMethod method);
}
