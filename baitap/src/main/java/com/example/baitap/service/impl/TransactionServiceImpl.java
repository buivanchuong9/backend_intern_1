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
import com.example.baitap.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /**
     * Cả method chạy trong 1 transaction của database: có RuntimeException ném ra
     * thì Spring rollback toàn bộ (số dư, giao dịch, lịch sử biến động).
     **/
    @Override
    @Transactional
    public TransactionResponse deposit(DepositRequest req) {
        Account acc = lockAccounts(List.of(req.accountNumber())).get(req.accountNumber());
        checkActive(acc);

        BigDecimal before = acc.getBalance();
        BigDecimal after = before.add(req.amount());
        acc.setBalance(after);
        accountRepository.saveAndFlush(acc);

        Transaction tx =saveTransaction(TransactionType.DEPOSIT, null, acc, req.amount(), req.description());
        BalanceHistory history = saveHistory(tx, acc, req.amount(), before, after);

        log.info("Nạp tiền thanh cong {} vào tài khoản {}, mã giao dịch {}",
                req.amount(), acc.getAccountNumber(), tx.getTransactionCode());
        return transactionMapper.toResponse(tx, List.of(history));
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(WithdrawRequest request) {
        Account acc = lockAccounts(List.of(request.accountNumber())).get(request.accountNumber());
        checkActive(acc);
        checkEnoughBalance(acc, request.amount());

        BigDecimal before = acc.getBalance();
        BigDecimal after = before.subtract(request.amount());
        acc.setBalance(after);
        accountRepository.saveAndFlush(acc);

        Transaction tx =saveTransaction(TransactionType.WITHDRAW, acc, null, request.amount(), request.description());
        BalanceHistory history = saveHistory(tx, acc, request.amount().negate(), before, after);

        log.info("Rút tiền {} từ tài khoản {}, mã giao dịch {}",
                request.amount(), acc.getAccountNumber(), tx.getTransactionCode());
        return transactionMapper.toResponse(tx, List.of(history));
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
        checkEnoughBalance(source,  request.amount());

        BigDecimal sourceBefore= source.getBalance();
        BigDecimal sourceAfter=sourceBefore.subtract(request.amount());
        BigDecimal destinationBefore = destination.getBalance();
        BigDecimal destinationAfter = destinationBefore.add(request.amount());

        /** cap nhat so du 2 tk **/
        source.setBalance(sourceAfter);
        destination.setBalance(destinationAfter);
        accountRepository.saveAndFlush(source);
        accountRepository.saveAndFlush(destination);

        Transaction tx = saveTransaction(TransactionType.TRANSFER, source, destination,  request.amount(), request.description());
        /** chuyển tiền phải ghi biến động của cả nguồn (trừ) và đích (cộng) **/
        BalanceHistory sourceHistory = saveHistory(tx,  source, request.amount().negate(), sourceBefore, sourceAfter);
        BalanceHistory destinationHistory = saveHistory(tx, destination, request.amount(), destinationBefore, destinationAfter);

        log.info("Chuyển {} từ {} sang {}, mã giao dịch {}",
                request.amount(), sourceNumber, destinationNumber, tx.getTransactionCode());
        return transactionMapper.toResponse(tx, List.of(sourceHistory, destinationHistory));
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
                                        BigDecimal amount, String description) {
        Transaction tx = new Transaction();
        tx.setTransactionCode(generateTransactionCode());
        tx.setTransactionType(type);
        tx.setSourceAccount(source);
        tx.setDestinationAccount(destination);
        tx.setAmount(amount);
        tx.setDescription(description);
        return transactionRepository.save(tx);
    }
    private BalanceHistory saveHistory(Transaction tx, Account account, BigDecimal amount,
                                       BigDecimal before, BigDecimal after) {
        BalanceHistory history = new BalanceHistory();
        history.setTransaction(tx);
        history.setAccount(account);
        history.setAmount(amount);
        history.setBalanceBefore(before);
        history.setBalanceAfter(after);
        return balanceHistoryRepository.save(history);
    }
    private String generateTransactionCode() {
        String code;
        do {
            code = CodeGenerator.transactionCode(); 
        } while (transactionRepository.existsByTransactionCode(code));
        return code;
    }
}
