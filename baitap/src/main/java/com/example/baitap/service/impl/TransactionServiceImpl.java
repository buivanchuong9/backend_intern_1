package com.example.baitap.service.impl;

import java.time.LocalDateTime;
import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.DepositRequest;
import com.example.baitap.dto.request.TransactionSearchRequest;
import com.example.baitap.dto.request.TransferRequest;
import com.example.baitap.dto.request.WithdrawRequest;
import com.example.baitap.dto.response.TransactionResponse;
import com.example.baitap.entity.Account;
import com.example.baitap.entity.BalanceHistory;
import com.example.baitap.entity.Transaction;
import com.example.baitap.entity.enums.TransactionType;
import com.example.baitap.exception.BusinessException;
import com.example.baitap.exception.ErrorCode;
import com.example.baitap.mapper.TransactionMapper;
import com.example.baitap.repository.AccountRepository;
import com.example.baitap.repository.BalanceHistoryRepository;
import com.example.baitap.repository.TransactionRepository;
import com.example.baitap.repository.specification.TransactionSpecification;
import com.example.baitap.service.TransactionService;
import com.example.baitap.service.fee.FeeCalculator;
import com.example.baitap.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.baitap.entity.enums.BalanceHistoryType;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final BalanceHistoryRepository balanceHistoryRepository;
    private final AccountRepository accountRepository; 
    private final TransactionMapper transactionMapper;
    private final FeeCalculator feeCalculator;

    /**
     * Cả method chạy trong 1 transaction của database: có RuntimeException ném ra
     * thì Spring rollback toàn bộ (số dư, giao dịch, lịch sử biến động).
     **/
    @Override
    @Transactional
    public TransactionResponse deposit(DepositRequest req) {
        Account acc = lockAccounts(List.of(req.accountNumber())).get(req.accountNumber());
        checkActive(acc);

        BigDecimal fee = feeCalculator.calculateFee(
                acc.getCustomer().getCustomerType(),
                TransactionType.DEPOSIT,
                req.amount()
        );

        BigDecimal before = acc.getBalance();
        BigDecimal after = before.add(req.amount());
        acc.setBalance(after);

        Transaction tx = saveTransaction(TransactionType.DEPOSIT, null, acc, req.amount(), fee, req.description());
        List<BalanceHistory> histories = new ArrayList<>();
        histories.add(saveHistory(tx, acc, req.amount(), before, before.add(req.amount()), BalanceHistoryType.TRANSACTION));
        if (fee.compareTo(BigDecimal.ZERO) > 0) {
            histories.add(saveHistory(tx, acc, fee.negate(), before.add(req.amount()), after, BalanceHistoryType.FEE));
        }

        log.info("Nạp tiền thanh cong {} (phí {}) vào tài khoản {}, mã giao dịch {}",
                req.amount(),fee, acc.getAccountNumber(), tx.getTransactionCode());
        return transactionMapper.toResponse(tx, histories);
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(WithdrawRequest request) {
        Account acc = lockAccounts(List.of(request.accountNumber())).get(request.accountNumber());
        checkActive(acc);

        BigDecimal fee = feeCalculator.calculateFee(
                acc.getCustomer().getCustomerType(),
                TransactionType.WITHDRAW,
                request.amount()
        );
        BigDecimal totalDebit = request.amount().add(fee);
        checkEnoughBalance(acc, totalDebit);

        BigDecimal before = acc.getBalance();
        BigDecimal afterAmount = before.subtract(request.amount());
        BigDecimal afterFee = afterAmount.subtract(fee);
        acc.setBalance(afterFee);

        Transaction tx =saveTransaction(TransactionType.WITHDRAW, acc, null, request.amount(), fee, request.description());
        List<BalanceHistory> histories = new ArrayList<>();
        histories.add(saveHistory(tx, acc, request.amount().negate(), before, afterAmount, BalanceHistoryType.TRANSACTION));
        if (fee.compareTo(BigDecimal.ZERO) > 0) {
            histories.add(saveHistory(tx, acc, fee.negate(), afterAmount, afterFee, BalanceHistoryType.FEE));
        }

        log.info("Rút tiền {} (phí {}) từ tài khoản {}, mã giao dịch {}",
                request.amount(), fee, acc.getAccountNumber(), tx.getTransactionCode());
        return transactionMapper.toResponse(tx, histories);
    }

    @Override
    @Transactional
    public TransactionResponse transfer(TransferRequest request){
        String sourceNumber = request.sourceAccountNumber();
        String destinationNumber= request.destinationAccountNumber();
        if(sourceNumber.equals(destinationNumber)) {
            throw new BusinessException(ErrorCode.SAME_ACCOUNT_TRANSFER);
        }

        /** khoa ca 2 tai khoan 1 lan, thu tu khoa theo id **/
        Map<String, Account> accounts = lockAccounts(List.of(sourceNumber, destinationNumber));
        Account source = accounts.get(sourceNumber);
        Account destination = accounts.get(destinationNumber);

        checkActive(source);
        checkActive(destination);

        BigDecimal fee = feeCalculator.calculateFee(
                source.getCustomer().getCustomerType(),
                TransactionType.TRANSFER,
                request.amount()
        );
        BigDecimal totalDebit = request.amount().add(fee);
        checkEnoughBalance(source, totalDebit);

        BigDecimal sourceBefore = source.getBalance();
        BigDecimal sourceAfterAmount =sourceBefore.subtract(request.amount());
        BigDecimal sourceAfterFee = sourceAfterAmount.subtract(fee);

        BigDecimal destinationBefore = destination.getBalance();
        BigDecimal destinationAfter = destinationBefore.add(request.amount());

        /** cap nhat so du 2 tk **/
        source.setBalance(sourceAfterFee);
        destination.setBalance(destinationAfter);

        Transaction tx = saveTransaction(TransactionType.TRANSFER, source, destination,  request.amount() ,fee, request.description());
        /** chuyển tiền phải ghi biến động của cả nguồn (trừ) và đích (cộng) **/
        List<BalanceHistory> histories = new ArrayList<>();
        histories.add(saveHistory(tx, source, request.amount().negate(), sourceBefore, sourceAfterAmount, BalanceHistoryType.TRANSACTION));
        if (fee.compareTo(BigDecimal.ZERO) > 0) {
            histories.add(saveHistory(tx, source, fee.negate(), sourceAfterAmount, sourceAfterFee, BalanceHistoryType.FEE));
        }
        histories.add(saveHistory(tx, destination, request.amount(), destinationBefore, destinationAfter, BalanceHistoryType.TRANSACTION));

        log.info("Chuyển {} (phí {}) từ {} sang {}, mã giao dịch {}", request.amount(), fee, sourceNumber, destinationNumber, tx.getTransactionCode());
        return transactionMapper.toResponse(tx, histories);
    }
    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND));
        List<BalanceHistory> histories = balanceHistoryRepository.findByTransactionIdInOrderByIdAsc(List.of(id));
        return transactionMapper.toResponse(transaction, histories); 
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> search(TransactionSearchRequest request, Pageable pageable){
        if(request.fromDate() != null && request.toDate() != null && request.fromDate().isAfter(request.toDate())) { 
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
        Page<Transaction> page = transactionRepository.findAll(TransactionSpecification.search(request), pageable);
        return PageResponse.of(toResponsePage(page));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getAccountHistory(Long accountId, Pageable pageable){
        if (!accountRepository.existsById(accountId)) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        Page<Transaction> page = transactionRepository.findAll(TransactionSpecification.byAccountId(accountId), pageable);
        return PageResponse.of(toResponsePage(page));
    }

    /** gan bien dong so du vao tung giao dich, chi them 1 query **/
    private Page<TransactionResponse> toResponsePage(Page<Transaction> page) {
        List<Long> ids = page.getContent().stream().map(Transaction::getId).toList();
        Map<Long, List<BalanceHistory>> historiesByTx = ids.isEmpty()
                ? Map.of()
                : balanceHistoryRepository.findByTransactionIdInOrderByIdAsc(ids).stream()
                        .collect(Collectors.groupingBy(h -> h.getTransaction().getId()));
        return page.map(tx -> transactionMapper.toResponse(tx, historiesByTx.getOrDefault(tx.getId(), List.of())));
    }

    /** khóa các tài khoản theo số tài khoản, thiếu cái nào thì báo không tìm thấy **/
    private Map<String, Account> lockAccounts(Collection<String> accountNumbers) {
        List<Account> accounts = accountRepository.findAllByAccountNumberInForUpdate(accountNumbers);
        Map<String, Account> result = new HashMap<>();
        accounts.forEach(a -> result.put(a.getAccountNumber(), a));
        if (result.size() != accountNumbers.stream().distinct().count()) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return result;
    }

    private void checkActive(Account account) {
        if (!account.getStatus().isActive()) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_ACTIVE);
        }
    }

    private void checkEnoughBalance(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0){
            throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
        }
    }

    private Transaction saveTransaction(TransactionType type, Account source, Account destination,
                                        BigDecimal amount, BigDecimal fee,  String description) {
        return transactionRepository.save(Transaction.builder()
                .transactionCode(CodeGenerator.unique(CodeGenerator::transactionCode, transactionRepository::existsByTransactionCode))
                .transactionType(type)
                .sourceAccount(source)
                .destinationAccount(destination)
                .amount(amount)
                .fee(fee)
                .description(description)
                .build()
        );
    }
    private BalanceHistory saveHistory(Transaction tx, Account account, BigDecimal amount,
                                       BigDecimal before, BigDecimal after, BalanceHistoryType type) {
        return balanceHistoryRepository.save(BalanceHistory.builder()
                .transaction(tx)
                .account(account)
                .amount(amount)
                .balanceBefore(before)
                .balanceAfter(after)
                .type(type)
                .build()
        );
    }
}
