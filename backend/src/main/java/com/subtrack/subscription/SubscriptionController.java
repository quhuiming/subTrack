package com.subtrack.subscription;

import com.subtrack.common.api.ApiResponse;
import com.subtrack.common.api.PageResponse;
import com.subtrack.subscription.dto.SubscriptionSaveRequest;
import com.subtrack.subscription.vo.SubscriptionVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    @GetMapping("/subscriptions")
    public ApiResponse<PageResponse<SubscriptionVo>> page(@RequestParam(required = false) String keyword,
                                                          @RequestParam(required = false) Long categoryId,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(required = false) Boolean autoRenew,
                                                          @RequestParam(required = false) Integer dueInDays,
                                                          @RequestParam(defaultValue = "1") long pageNo,
                                                          @RequestParam(defaultValue = "20") long pageSize) {
        return ApiResponse.ok(subscriptionService.page(keyword, categoryId, status, autoRenew, dueInDays, pageNo, pageSize));
    }

    @PostMapping("/subscriptions")
    public ApiResponse<SubscriptionVo> create(@Valid @RequestBody SubscriptionSaveRequest request) {
        return ApiResponse.ok(subscriptionService.create(request));
    }

    @GetMapping("/subscriptions/{id}")
    public ApiResponse<SubscriptionVo> get(@PathVariable Long id) {
        return ApiResponse.ok(subscriptionService.get(id));
    }

    @PutMapping("/subscriptions/{id}")
    public ApiResponse<SubscriptionVo> update(@PathVariable Long id, @Valid @RequestBody SubscriptionSaveRequest request) {
        return ApiResponse.ok(subscriptionService.update(id, request));
    }

    @PostMapping("/subscriptions/{id}/pause")
    public ApiResponse<Void> pause(@PathVariable Long id) {
        subscriptionService.pause(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/subscriptions/{id}/resume")
    public ApiResponse<Void> resume(@PathVariable Long id) {
        subscriptionService.resume(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/subscriptions/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        subscriptionService.cancel(id);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/subscriptions/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        subscriptionService.delete(id);
        return ApiResponse.ok(null);
    }
}
