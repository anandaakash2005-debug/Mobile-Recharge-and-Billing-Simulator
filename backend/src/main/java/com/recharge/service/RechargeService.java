package com.recharge.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.recharge.exception.InvalidInputException;
import com.recharge.model.Plan;
import com.recharge.model.RechargeRecord;
import com.recharge.model.RechargeRequest;
import com.recharge.repository.PlanRepository;
import com.recharge.repository.RechargeRepository;

/** Business logic: validate -> find plan -> calculate bill -> save. */
@Service
public class RechargeService {

    private final PlanRepository planRepository;
    private final RechargeRepository rechargeRepository;
    private final BillingService billingService;

    public RechargeService(PlanRepository planRepository, RechargeRepository rechargeRepository,
                           BillingService billingService) {
        this.planRepository = planRepository;
        this.rechargeRepository = rechargeRepository;
        this.billingService = billingService;
    }

    public List<String> getOperators() {
        return planRepository.findOperators();
    }

    public List<Plan> getPlans(String operator) {
        if (operator == null || operator.isBlank()) {
            throw new InvalidInputException("Operator is required");
        }
        return planRepository.findByOperator(operator);
    }

    public RechargeRecord recharge(RechargeRequest req) {
        validate(req);

        Plan plan = planRepository.findById(req.getPlanId());
        double amount = plan.getPrice();
        double gst = billingService.calculateGst(amount);
        double discount = billingService.getDiscount(amount, req.getCoupon());
        double total = billingService.calculateTotal(amount, req.getCoupon());

        String txnId = "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        RechargeRecord record = new RechargeRecord(txnId, req.getName().trim(), req.getMobile().trim(),
                plan.getOperator(), plan.getPlanType(), amount, gst, discount, total);

        rechargeRepository.save(record, plan.getId());
        return record;
    }

    public List<RechargeRecord> getHistory(String mobile) {
        if (mobile == null || mobile.isBlank()) {
            return rechargeRepository.findAll();
        }
        if (!mobile.matches("[6-9][0-9]{9}")) {
            throw new InvalidInputException("Mobile number must be 10 digits and start with 6-9");
        }
        return rechargeRepository.findByMobile(mobile);
    }

    // INPUT VALIDATION: collect every problem in a List, then report them together
    private void validate(RechargeRequest req) {
        List<String> errors = new ArrayList<>();   // COLLECTIONS: ArrayList

        if (req.getName() == null || !req.getName().trim().matches("[A-Za-z ]{2,40}")) {
            errors.add("Name must be 2-40 letters");
        }
        if (req.getMobile() == null || !req.getMobile().trim().matches("[6-9][0-9]{9}")) {
            errors.add("Mobile number must be 10 digits and start with 6-9");
        }
        if (req.getPlanId() <= 0) {
            errors.add("Please select a plan");
        }
        if (!errors.isEmpty()) {
            throw new InvalidInputException(String.join(", ", errors));
        }
    }
}
