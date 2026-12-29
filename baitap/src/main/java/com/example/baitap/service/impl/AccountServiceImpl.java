package com.example.baitap.service.impl;

import java.util.List;
import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.AccountCreateRequest;
import com.example.baitap.dto.request.AccountSearchRequest;
import com.example.baitap.dto.request.AccountStatusRequest;
import com.example.baitap.dto.response.AccountResponse;
import com.example.baitap.dto.response.BalanceResponse;
import com.example.baitap.entity.Account;
import com.example.baitap.entity.Customer;
import com.example.baitap.entity.enums.AccountStatus;
import com.example.baitap.entity.enums.CustomerStatus;
import com.example.baitap.exception.BusinessException;
import com.example.baitap.exception.ErrorCode;
import com.example.baitap.mapper.AccountMapper;
import com.example.baitap.repository.AccountRepository;
import com.example.baitap.repository.CustomerRepository;
import com.example.baitap.repository.specification.AccountSpecification;
import com.example.baitap.service.AccountService;
import com.example.baitap.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountMapper accountMapper;

    @Override
    @Transactional
    public AccountResponse create(AccountCreateRequest req)  {
        /** kh phai ton tai va dang hoat dong **/
        Customer customer = customerRepository.findById(req.customerId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        if (customer.getStatus() != CustomerStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.CUSTOMER_NOT_ACTIVE);
        }

        /** số dư mặc định 0 và trạng thái ACTIVE đã gán sẵn trong entity **/
        Account account = new Account();
        account.setCustomer(customer); 
        account.setAccountType(req.accountType());
        account.setAccountNumber(generateAccountNumber());

        Account result = accountRepository.save(account);
        log.info("Mở tài khoản {} cho khách hàng {}", result.getAccountNumber(), customer.getCustomerCode());
        return accountMapper.toResponse(result);
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = CodeGenerator.accountNumber();
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getById(Long id) {
        return accountMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public BalanceResponse getBalance(Long id){
        return accountMapper.toBalanceResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public AccountResponse changeStatus(Long id, AccountStatusRequest request){
        /** khóa dòng lại, tránh vừa đóng tài khoản vừa có người nạp tiền **/
        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND));
        AccountStatus newStatus = request.status();

        if (account.getStatus() == AccountStatus.CLOSED){
            throw new BusinessException(ErrorCode.ACCOUNT_ALREADY_CLOSED); /** đã đóng thì không mở lại được **/
        }
        if (newStatus == account.getStatus()) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_CHANGE);
        }
        /** so sánh BigDecimal phải dùng compareTo, equals sẽ so cả scale (0.00 khác 0) **/
        if(newStatus == AccountStatus.CLOSED && account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_BALANCE_NOT_ZERO);
        }

        account.setStatus(newStatus);
        Account saved = accountRepository.saveAndFlush(account);
        log.info("Đổi trạng thái tài khoản {} sang {}", saved.getAccountNumber(), newStatus);
        return accountMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AccountResponse> search(AccountSearchRequest request, Pageable pageable) {
        Page<AccountResponse> page = accountRepository
                .findAll(AccountSpecification.search(request), pageable)
                .map(accountMapper::toResponse);
        return PageResponse.of(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AccountResponse> getByCustomer(Long customerId, Pageable pageable) {
        if (!customerRepository.existsById(customerId)) {
            throw new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND);
        }
        AccountSearchRequest request = new AccountSearchRequest(null, customerId, null, null);
        return search(request, pageable);
    }
    private Account findOrThrow(Long id)  {
        return accountRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND));
    }
}
