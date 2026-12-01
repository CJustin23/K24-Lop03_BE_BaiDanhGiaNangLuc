package vn.rikkei.cinemabox.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.BadRequestException;
import vn.rikkei.cinemabox.common.DuplicateException;
import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private static final int MAX_PAGE_SIZE = 25;

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        String email = req.email().trim();
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateException("Email đã tồn tại trong hệ thống: " + email);
        }

        Customer customer = new Customer();
        customer.setFullName(req.fullName().trim());
        customer.setEmail(email);
        customer.setPhone(req.phone());
        customer.setMemberLevel(req.memberLevel() == null ? "STANDARD" : req.memberLevel());

        Customer saved = customerRepository.saveAndFlush(customer);
        return CustomerResponse.from(saved);
    }

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + id));
        return CustomerResponse.from(customer);
    }

    public PageResponse<CustomerResponse> list(int page, int size, String memberLevel) {
        if (page < 0) {
            throw new BadRequestException("Tham số page phải lớn hơn hoặc bằng 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Tham số size phải nằm trong khoảng từ 1 đến " + MAX_PAGE_SIZE);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Customer> result;
        if (memberLevel != null) {
            if (!"STANDARD".equals(memberLevel) && !"GOLD".equals(memberLevel)) {
                throw new BadRequestException("Tham số memberLevel chỉ nhận STANDARD hoặc GOLD");
            }
            result = customerRepository.findByMemberLevel(memberLevel, pageable);
        } else {
            result = customerRepository.findAll(pageable);
        }

        return PageResponse.from(result.map(CustomerResponse::from));
    }
}
