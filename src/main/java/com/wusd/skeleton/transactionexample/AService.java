package com.wusd.skeleton.transactionexample;

import com.wusd.skeleton.entity.po.TransactionTest;
import com.wusd.skeleton.service.TransactionTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Wusd
 * @date 2025/12/17
 * @description
 */
@Service
public class AService {
    @Autowired
    private TransactionTestService service;
    @Autowired
    private BService bService;
    public void a(String name) {
        TransactionTest tt = new TransactionTest();
        tt.setName("A-" + name);
        service.save(tt);
    }
    public void b(String name) {
        TransactionTest tt = new TransactionTest();
        tt.setName("B-" + name);
        service.save(tt);
    }
    public void mainTest(String name) {
        a(name);
        bService.childTest(name);
    }
    @Transactional(propagation = Propagation.REQUIRED)
    public void childTest(String name) {
        b(name);
        int i = 1/ 0;
        b(name + "2");
    }
}
