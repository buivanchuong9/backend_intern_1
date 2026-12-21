package com.example.baitap.service.impl;

import com.example.baitap.common.StatisticMethod;
import com.example.baitap.dto.response.statistic.CustomerBalanceResponse;
import com.example.baitap.dto.response.statistic.OverviewStatisticResponse;
import com.example.baitap.dto.response.statistic.TransactionStatisticResponse;
import com.example.baitap.entity.Account;
import com.example.baitap.entity.Transaction;
import com.example.baitap.entity.enums.AccountStatus;
import com.example.baitap.entity.enums.TransactionType;
import com.example.baitap.exception.BusinessException;
import com.example.baitap.exception.ErrorCode;
import com.example.baitap.repository.AccountRepository;
import com.example.baitap.repository.CustomerRepository;
import com.example.baitap.repository.TransactionRepository;
import com.example.baitap.service.StatisticService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticServiceImpl implements StatisticService {
    private static final int DEFAULT_DAYS = 30;
    private static final Set<TransactionType> DEPOSIT_WITHDRAW = Set.of(TransactionType.DEPOSIT, TransactionType.WITHDRAW);

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    /** ===================== tổng quan ===================== **/
    @Override
    public OverviewStatisticResponse getOverview(StatisticMethod method) {
        long totalCustomers= customerRepository.count();
        return method == StatisticMethod.SQL
                ? overviewBySql(totalCustomers)
                : overviewByStream(totalCustomers);
    }

    private OverviewStatisticResponse overviewBySql(long totalCustomers) {
        Map<AccountStatus, Long> statusMap = emptyStatusMap(); 
        for (Object[] row : accountRepository.countGroupByStatus()) {
            statusMap.put((AccountStatus) row[0], (Long) row[1]);
        }
        BigDecimal totalBalance = orZero(accountRepository.sumAllBalance());
        return new OverviewStatisticResponse(totalCustomers, accountRepository.count(), statusMap, totalBalance);
    }

    private OverviewStatisticResponse overviewByStream(long totalCustomers) {
        List<Account> accounts = accountRepository.findAll();

        Map<AccountStatus, Long> statusMap = emptyStatusMap();
        accounts.stream()
                .collect(Collectors.groupingBy(Account::getStatus,Collectors.counting()))
                .forEach(statusMap::put);

        BigDecimal totalBalance= accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add); 
        return new OverviewStatisticResponse(totalCustomers, accounts.size(),statusMap, totalBalance);
    }

    /** trang thai nao ko co tai khoan thi hien so 0 **/
    private Map<AccountStatus, Long> emptyStatusMap() {
        Map<AccountStatus,  Long> map = new EnumMap<>(AccountStatus.class);
        for (AccountStatus status : AccountStatus.values()) {
            map.put(status, 0L);
        }
        return map;
    }

    /** ===================== số dư theo khách hàng / top N ===================== **/
    @Override
    public List<CustomerBalanceResponse> getCustomerBalances(StatisticMethod method, Integer top) {
        if(top != null && top <= 0){
            throw new BusinessException(ErrorCode.INVALID_REQUEST);
        }
        return method == StatisticMethod.SQL
                ? customerBalancesBySql(top)
                : customerBalancesByStream(top);
    }

    private List<CustomerBalanceResponse> customerBalancesBySql(Integer top){
        Pageable pageable = top == null ? Pageable.unpaged() : PageRequest.of(0, top);
        return accountRepository.findCustomerBalances(pageable);
    }

    private List<CustomerBalanceResponse> customerBalancesByStream(Integer top) {
        var stream = accountRepository.findAllWithCustomer().stream() 
                .collect(Collectors.groupingBy(a -> a.getCustomer().getId()))
                .values().stream()
                .map(accounts -> new CustomerBalanceResponse(
                        accounts.get(0).getCustomer().getId(),
                        accounts.get(0).getCustomer().getCustomerCode(),
                        accounts.get(0).getCustomer().getFullName(),
                        accounts.stream().map(Account::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add)))
                /** số dư giảm dần, bằng nhau thì theo id để kết quả giống bản SQL **/
                .sorted(Comparator.comparing(CustomerBalanceResponse::totalBalance).reversed()
                        .thenComparing(CustomerBalanceResponse::customerId));
        return (top == null ? stream : stream.limit(top)).toList();
    }

    /** ===================== nạp / rút theo khoảng thời gian ===================== **/
    @Override
    public TransactionStatisticResponse getTransactionStatistics(LocalDate fromDate, LocalDate toDate, StatisticMethod method) {
        /** không truyền thì lấy 30 ngày gần nhất **/
        LocalDate to = toDate != null ? toDate : LocalDate.now();
        LocalDate from = fromDate != null ? fromDate : to.minusDays(DEFAULT_DAYS);
        if (from.isAfter(to)) { 
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end =to.plusDays(1).atStartOfDay();

        return method ==StatisticMethod.SQL
                ? transactionStatisticBySql(from, to, start,  end)
                : transactionStatisticByStream(from, to, start, end);
    }

    private TransactionStatisticResponse transactionStatisticBySql(LocalDate from, LocalDate to,
                                                                   LocalDateTime start, LocalDateTime end) {
        BigDecimal totalDeposit= BigDecimal.ZERO;
        BigDecimal totalWithdraw = BigDecimal.ZERO;
        long depositCount = 0;
        long withdrawCount = 0;
        for (Object[] row : transactionRepository.summarizeByType(DEPOSIT_WITHDRAW, start, end)) {
            if(row[0] == TransactionType.DEPOSIT){
                totalDeposit = (BigDecimal) row[1];
                depositCount = (Long) row[2];
            } else {
                totalWithdraw = (BigDecimal) row[1];
                withdrawCount = (Long) row[2];
            }
        }
        return new TransactionStatisticResponse(from, to, totalDeposit, depositCount, totalWithdraw, withdrawCount);
    }
    private TransactionStatisticResponse transactionStatisticByStream(LocalDate from,LocalDate to,
                                                                      LocalDateTime start, LocalDateTime end) {
        List<Transaction> transactions = transactionRepository.findForStatistic(DEPOSIT_WITHDRAW, start, end);
        Map<TransactionType, List<Transaction>> byType = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getTransactionType));

        List<Transaction> deposits = byType.getOrDefault(TransactionType.DEPOSIT, List.of());
        List<Transaction> withdraws = byType.getOrDefault(TransactionType.WITHDRAW, List.of());
        return new TransactionStatisticResponse(from, to,
                sumAmount(deposits), deposits.size(),
                sumAmount(withdraws), withdraws.size());
    }

    private BigDecimal sumAmount(List<Transaction> transactions){
        return transactions.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    } 

    private BigDecimal orZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
