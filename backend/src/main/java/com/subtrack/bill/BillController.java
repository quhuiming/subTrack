package com.subtrack.bill;

import com.subtrack.bill.dto.BillMarkPaidRequest;
import com.subtrack.bill.dto.OneTimeBillCreateRequest;
import com.subtrack.bill.vo.BillVo;
import com.subtrack.common.api.ApiResponse;
import com.subtrack.common.api.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class BillController {
    private final BillService billService;

    @GetMapping("/bills")
    public ApiResponse<PageResponse<BillVo>> page(@RequestParam(required = false) String month,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) Long subscriptionId,
                                                  @RequestParam(defaultValue = "1") long pageNo,
                                                  @RequestParam(defaultValue = "20") long pageSize) {
        return ApiResponse.ok(billService.page(month, status, subscriptionId, pageNo, pageSize));
    }

    @GetMapping("/bills/{id}")
    public ApiResponse<BillVo> get(@PathVariable Long id) {
        return ApiResponse.ok(billService.get(id));
    }

    @PostMapping("/bills/one-time")
    public ApiResponse<BillVo> createOneTime(@Valid @RequestBody OneTimeBillCreateRequest request) {
        return ApiResponse.ok(billService.createOneTime(request));
    }

    @PostMapping("/bills/{id}/mark-paid")
    public ApiResponse<BillVo> markPaid(@PathVariable Long id, @Valid @RequestBody BillMarkPaidRequest request) {
        return ApiResponse.ok(billService.markPaid(id, request));
    }

    @PostMapping("/bills/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        billService.cancel(id);
        return ApiResponse.ok(null);
    }
}
