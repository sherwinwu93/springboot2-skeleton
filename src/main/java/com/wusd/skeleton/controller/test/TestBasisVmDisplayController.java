package com.wusd.skeleton.controller.test;

import com.wusd.skeleton.entity.po.BasisVwDisplay;
import com.wusd.skeleton.ial.BasisVmDisplayIAL;
import com.wusd.skeleton.service.BasisVwDisplayService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/test/basisVmDisplay")
@Api(tags = "测试中长期")
@Slf4j
public class TestBasisVmDisplayController {
    @Autowired
    private BasisVwDisplayService service;

    @PostMapping("/findByMainCode")
    public Object findByMainCode(String mainCode) {
        BasisVwDisplay one = service.lambdaQuery()
                .eq(BasisVwDisplay::getMainCode, mainCode)
                .one();
        return one;
    }

    @Autowired
    private BasisVmDisplayIAL iAL;

    @PostMapping("/syncContractStatusToBUSI")
    public Object syncContractStatusToBUSI(@RequestBody List<String> mainCodeList) throws Exception {
//        List<String> mainCodeList = Arrays.stream(mainCodes.split(",")).collect(Collectors.toList());
        int batchSize = 1000;
        for (int i = 0; i < mainCodeList.size(); i += batchSize) {
            log.info("TestBasisVmDisplayController.syncContractStatusToBUSI...i->{}", i);
            List<String> subList = mainCodeList.subList(i, Math.min(mainCodeList.size(), i + batchSize));
            iAL.syncContractStatusToBUSI(subList);
        }
        return "success";
    }

    @PostMapping("/syncContractStatusToBUSIAll")
    public void syncContractStatusToBUSI(@RequestParam("startTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
                                         @RequestParam("endTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) throws Exception {
        iAL.syncContractStatusToBUSI(startTime, endTime);
    }
}
