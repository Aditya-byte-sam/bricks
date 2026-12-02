package com.brickkiln.management.capital.service;

import com.brickkiln.management.capital.dto.CapitalInvestmentResponse;
import com.brickkiln.management.capital.entity.CapitalInvestment;
import com.brickkiln.management.capital.repository.CapitalInvestmentRepository;
import com.brickkiln.management.common.PagedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CapitalInvestmentService {

    private final CapitalInvestmentRepository repository;

    @Transactional(readOnly = true)
    public PagedResponse<CapitalInvestmentResponse> getAll(Pageable pageable) {
        Page<CapitalInvestment> page = repository.findAll(pageable);
        return toPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<CapitalInvestmentResponse> getByYear(Integer year, Pageable pageable) {
        Page<CapitalInvestment> page = repository.findByYear(year, pageable);
        return toPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public List<CapitalInvestmentResponse> getInvestmentsByYear(Integer year) {
        return repository.findByYearOrderByInvestmentDateDesc(year)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CapitalInvestmentResponse getById(Long id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Investment not found with id: " + id)));
    }

    @Transactional(readOnly = true)
    public CapitalInvestmentResponse getByNumber(String investmentNumber) {
        return toResponse(repository.findByInvestmentNumber(investmentNumber)
                .orElseThrow(() -> new IllegalArgumentException("Investment not found with number: " + investmentNumber)));
    }

    @Transactional
    public CapitalInvestmentResponse create(CapitalInvestment investment) {
        validateInvestment(investment);
        investment.setInvestmentNumber(generateInvestmentNumber());
        if (investment.getRemainingAmount() == null) {
            investment.setRemainingAmount(investment.getTotalAmount());
        }
        CapitalInvestment saved = repository.save(investment);
        log.info("Created capital investment: {} for investor: {}", saved.getInvestmentNumber(), saved.getInvestorName());
        return toResponse(saved);
    }

    @Transactional
    public CapitalInvestmentResponse update(Long id, CapitalInvestment updates) {
        CapitalInvestment existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Investment not found with id: " + id));

        if (updates.getInvestorName() != null) existing.setInvestorName(updates.getInvestorName());
        if (updates.getContactMobile() != null) existing.setContactMobile(updates.getContactMobile());
        if (updates.getInvestmentType() != null) existing.setInvestmentType(updates.getInvestmentType());
        if (updates.getTotalAmount() != null) existing.setTotalAmount(updates.getTotalAmount());
        if (updates.getInvestedAmount() != null) existing.setInvestedAmount(updates.getInvestedAmount());
        if (updates.getPaymentMode() != null) existing.setPaymentMode(updates.getPaymentMode());
        if (updates.getReferenceNumber() != null) existing.setReferenceNumber(updates.getReferenceNumber());
        if (updates.getRemarks() != null) existing.setRemarks(updates.getRemarks());
        if (updates.getStatus() != null) existing.setStatus(updates.getStatus());

        CapitalInvestment saved = repository.save(existing);
        log.info("Updated capital investment: {}", saved.getInvestmentNumber());
        return toResponse(saved);
    }

    @Transactional
    public CapitalInvestmentResponse recordPartialPayment(Long id, BigDecimal amount, String paymentMode, String referenceNumber) {
        CapitalInvestment investment = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Investment not found with id: " + id));

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }

        BigDecimal currentInvested = investment.getInvestedAmount().add(amount);
        if (currentInvested.compareTo(investment.getTotalAmount()) > 0) {
            throw new IllegalArgumentException("Payment amount exceeds remaining balance");
        }

        investment.setInvestedAmount(currentInvested);
        if (paymentMode != null && !paymentMode.isEmpty()) {
            try {
                investment.setPaymentMode(CapitalInvestment.PaymentMode.valueOf(paymentMode));
            } catch (IllegalArgumentException e) {
                // ignore invalid mode
            }
        }
        if (referenceNumber != null) investment.setReferenceNumber(referenceNumber);

        CapitalInvestment saved = repository.save(investment);
        log.info("Recorded partial payment of {} for investment: {}", amount, saved.getInvestmentNumber());
        return toResponse(saved);
    }

    @Transactional
    public void cancelInvestment(Long id) {
        CapitalInvestment investment = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Investment not found with id: " + id));
        investment.setStatus(CapitalInvestment.Status.CANCELLED);
        repository.save(investment);
        log.info("Cancelled investment: {}", investment.getInvestmentNumber());
    }

    @Transactional(readOnly = true)
    public CapitalInvestmentResponse getTotalByYear(Integer year) {
        BigDecimal totalAmount = repository.sumTotalAmountByYear(year);
        BigDecimal investedAmount = repository.sumInvestedAmountByYear(year);
        BigDecimal remainingAmount = repository.sumRemainingAmountByYear(year);

        return CapitalInvestmentResponse.builder()
                .year(year)
                .totalAmount(totalAmount != null ? totalAmount : BigDecimal.ZERO)
                .investedAmount(investedAmount != null ? investedAmount : BigDecimal.ZERO)
                .remainingAmount(remainingAmount != null ? remainingAmount : BigDecimal.ZERO)
                .build();
    }

    @Transactional(readOnly = true)
    public List<Integer> getAvailableYears() {
        return repository.findDistinctYears();
    }

    // Private helpers
    private void validateInvestment(CapitalInvestment investment) {
        if (investment.getYear() == null || investment.getYear() < 2000) {
            throw new IllegalArgumentException("Year is required and must be >= 2000");
        }
        if (investment.getInvestorName() == null || investment.getInvestorName().isBlank()) {
            throw new IllegalArgumentException("Investor name is required");
        }
        if (investment.getTotalAmount() == null || investment.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be positive");
        }
        if (investment.getInvestedAmount() == null) {
            investment.setInvestedAmount(BigDecimal.ZERO);
        }
        if (investment.getInvestedAmount().compareTo(investment.getTotalAmount()) > 0) {
            throw new IllegalArgumentException("Invested amount cannot exceed total amount");
        }
        if (investment.getInvestmentDate() == null) {
            investment.setInvestmentDate(LocalDate.now());
        }
    }

    private String generateInvestmentNumber() {
        return "CAP-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private CapitalInvestmentResponse toResponse(CapitalInvestment entity) {
        return CapitalInvestmentResponse.builder()
                .id(entity.getId())
                .investmentNumber(entity.getInvestmentNumber())
                .year(entity.getYear())
                .investorName(entity.getInvestorName())
                .contactMobile(entity.getContactMobile())
                .investmentType(entity.getInvestmentType() != null ? entity.getInvestmentType().name() : null)
                .totalAmount(entity.getTotalAmount())
                .investedAmount(entity.getInvestedAmount())
                .remainingAmount(entity.getRemainingAmount())
                .investmentDate(entity.getInvestmentDate())
                .paymentMode(entity.getPaymentMode() != null ? entity.getPaymentMode().name() : null)
                .referenceNumber(entity.getReferenceNumber())
                .remarks(entity.getRemarks())
                .status(entity.getStatus() != null ? entity.getStatus().name() : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy())
                .build();
    }

    private PagedResponse<CapitalInvestmentResponse> toPagedResponse(Page<CapitalInvestment> page) {
        List<CapitalInvestmentResponse> content = page.getContent().stream()
                .map(this::toResponse).collect(Collectors.toList());
        return new PagedResponse<>(
                content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(),
                page.isLast(), page.isFirst()
        );
    }
}
