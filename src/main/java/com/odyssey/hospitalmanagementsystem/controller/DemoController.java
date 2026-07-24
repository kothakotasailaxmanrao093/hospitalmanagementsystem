package com.odyssey.hospitalmanagementsystem.controller;

import com.odyssey.hospitalmanagementsystem.service.DemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoController {

    private final DemoService demoService;

    // Feature 21: N+1 Problem
    @GetMapping("/n-plus-one")
    public String nPlusOne() {
        return demoService.reproduceNPlusOne();
    }

    // Feature 22: Fetch Join fix
    @GetMapping("/fetch-join/{departmentId}")
    public String fetchJoinFix(@PathVariable Long departmentId) {
        return demoService.fixWithFetchJoin(departmentId);
    }

    // Feature 15: Lazy Loading
    @GetMapping("/lazy/{doctorId}")
    public String lazyLoading(@PathVariable Long doctorId) {
        return demoService.demonstrateLazyLoading(doctorId);
    }

    // Feature 16: Eager vs Lazy
    @GetMapping("/eager/{doctorId}")
    public String eagerVsLazy(@PathVariable Long doctorId) {
        return demoService.compareEagerVsLazy(doctorId);
    }

    // Feature 26: Batch Processing (>= 10,000 records)
    @PostMapping("/batch-insert")
    public String batchInsert(@RequestParam(defaultValue = "10000") int count) {
        return demoService.batchInsertMedicines(count);
    }
}
