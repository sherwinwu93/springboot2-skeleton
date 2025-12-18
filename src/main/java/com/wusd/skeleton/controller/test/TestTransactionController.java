package com.wusd.skeleton.controller.test;

import com.wusd.skeleton.transactionexample.AService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Wusd
 * @date 2025/12/17
 * @description
 */
@RestController
@RequestMapping("/te")
@Api(tags = "TransactionExample")
public class TestTransactionController {
    @Autowired
    private AService aService;

    @PostMapping("/test")
    public void test(String name) {
        aService.mainTest(name);
    }
}
