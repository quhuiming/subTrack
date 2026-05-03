package com.subtrack.payment;

import com.subtrack.common.api.ApiResponse;
import com.subtrack.payment.dto.PaymentMethodSaveRequest;
import com.subtrack.payment.vo.PaymentMethodVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PaymentMethodController {
    private final PaymentMethodService paymentMethodService;

    @GetMapping("/payment-methods")
    public ApiResponse<List<PaymentMethodVo>> list() {
        return ApiResponse.ok(paymentMethodService.list());
    }

    @PostMapping("/payment-methods")
    public ApiResponse<PaymentMethodVo> create(@Valid @RequestBody PaymentMethodSaveRequest request) {
        return ApiResponse.ok(paymentMethodService.create(request));
    }

    @PutMapping("/payment-methods/{id}")
    public ApiResponse<PaymentMethodVo> update(@PathVariable Long id, @Valid @RequestBody PaymentMethodSaveRequest request) {
        return ApiResponse.ok(paymentMethodService.update(id, request));
    }

    @DeleteMapping("/payment-methods/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        paymentMethodService.delete(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/payment-methods/{id}/default")
    public ApiResponse<Void> setDefault(@PathVariable Long id) {
        paymentMethodService.setDefault(id);
        return ApiResponse.ok(null);
    }
}
