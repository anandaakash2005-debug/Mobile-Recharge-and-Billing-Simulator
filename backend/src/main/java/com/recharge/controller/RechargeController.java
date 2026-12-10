package com.recharge.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.recharge.model.Plan;
import com.recharge.model.RechargeRecord;
import com.recharge.model.RechargeRequest;
import com.recharge.service.RechargeService;

/** REST API that the Swing frontend calls. */
@RestController
@RequestMapping("/api")
@CrossOrigin
public class RechargeController {

    private final RechargeService service;

    public RechargeController(RechargeService service) {
        this.service = service;
    }

    @GetMapping("/operators")
    public List<String> operators() {
        return service.getOperators();
    }

    @GetMapping("/plans")
    public List<Plan> plans(@RequestParam(name = "operator") String operator) {
        return service.getPlans(operator);
    }

    @PostMapping("/recharge")
    public RechargeRecord recharge(@RequestBody RechargeRequest request) {
        return service.recharge(request);
    }

    @GetMapping("/history")
    public List<RechargeRecord> history(@RequestParam(name = "mobile", required = false) String mobile) {
        return service.getHistory(mobile);
    }
}
