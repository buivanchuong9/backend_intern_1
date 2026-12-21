package com.example.baitap.service.impl;
import com.example.baitap.dto.request.CustomerUpdateRequest;
import com.example.baitap.repository.specification.CustomerSpecification;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;
import com.example.baitap.dto.request.CustomerCreateRequest;
import com.example.baitap.dto.response.CustomerResponse;
import com.example.baitap.entity.Customer;
import com.example.baitap.exception.BusinessException;
import com.example.baitap.exception.ErrorCode;
import com.example.baitap.mapper.CustomerMapper;
import com.example.baitap.repository.AccountRepository;
import com.example.baitap.repository.CustomerRepository;
import com.example.baitap.service.CustomerService;
import com.example.baitap.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import com.example.baitap.common.PageResponse;
import com.example.baitap.dto.request.CustomerSearchRequest;


@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional
    public CustomerResponse create(CustomerCreateRequest request) {
        /** kiểm tra nghiệp vụ **/
        if (customerRepository.existsByNationalId(request.nationalId())) {
            throw new BusinessException(ErrorCode.NATIONAL_ID_EXISTS);
        }

        /** đổi rq thành enity để tư gán mã  **/
        Customer customer = customerMapper.toEntity(request);
        customer.setCustomerCode(generateCustomerCode());

        /** đổi rq thành enity để lưu vào DB **/
        Customer saved = customerRepository.save(customer);
        log.info("Tạo kahcs hàng mới {}", saved.getCustomerCode());

        return customerMapper.toResponse(saved);
    }

    private String generateCustomerCode() {
        String code;
        do {
            code = CodeGenerator.customerCode();
        } while (customerRepository.existsByCustomerCode(code));
        return code;
    }

    @Override
    @Transactional(readOnly = true) /** chỉ đọc**/
    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        customerMapper.updateEntity(customer, request);
        Customer saved = customerRepository.saveAndFlush(customer);
        log.info("Cập nhập khách hàng {}", saved.getCustomerCode());
        return customerMapper.toResponse(saved);

    }

    @Override
    @Transactional
    public void delete(Long id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.CUSTOMER_NOT_FOUND));
        /** đã có tài khoản (kể cả đã đóng) thì không cho xóa, để còn giữ lịch sử **/
        if (accountRepository.existsByCustomerId(id)) {
            throw new BusinessException(ErrorCode.CUSTOMER_HAS_ACCOUNT);
        }
        customerRepository.delete(customer);
        log.info("Xóa khách hàng {}", customer.getCustomerCode());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> search(CustomerSearchRequest request, Pageable pageable) {
        Page<CustomerResponse> page = customerRepository.findAll(CustomerSpecification.search(request), pageable).map(customerMapper::toResponse);
        return PageResponse.of(page);
    }

}
