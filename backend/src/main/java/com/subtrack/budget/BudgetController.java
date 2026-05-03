package com.subtrack.budget;

import com.subtrack.budget.dto.BudgetSaveRequest;
import com.subtrack.budget.vo.BudgetVo;
import com.subtrack.common.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class BudgetController {
    private final BudgetService budgetService;

    @GetMapping("/budgets/current")
    public ApiResponse<BudgetVo> current() {
        return ApiResponse.ok(budgetService.current());
    }

    @PutMapping("/budgets/current")
    public ApiResponse<BudgetVo> save(@Valid @RequestBody BudgetSaveRequest request) {
        return ApiResponse.ok(budgetService.save(request));
    }
}
