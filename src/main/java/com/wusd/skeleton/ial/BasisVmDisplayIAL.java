package com.wusd.skeleton.ial;

import com.alibaba.fastjson.JSON;
import com.wusd.skeleton.entity.ActionResult;
import com.wusd.skeleton.entity.SfaContractStatusUpdateRequest;
import com.wusd.skeleton.entity.po.BasisVwDisplay;
import com.wusd.skeleton.service.BasisVwDisplayService;
import com.wusd.skeleton.utils.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BasisVmDisplayIAL {
    @Autowired
    private BasisVwDisplayService service;

    public boolean syncContractStatusToBUSI(List<String> mainCodes) throws Exception {
        List<BasisVwDisplay> displays = service.lambdaQuery()
                .select(BasisVwDisplay::getMainCode, BasisVwDisplay::getSignStatus, BasisVwDisplay::getSignType, BasisVwDisplay::getSignNo, BasisVwDisplay::getUpdateBy)
                .in(BasisVwDisplay::getMainCode, mainCodes)
                .list();
        Map<String, BasisVwDisplay> uniqueDisplayMap = new HashMap<>();
        for (BasisVwDisplay display : displays) {
            uniqueDisplayMap.put(display.getMainCode(), display);
        }

        for (BasisVwDisplay display : uniqueDisplayMap.values()) {
            SfaContractStatusUpdateRequest request = new SfaContractStatusUpdateRequest(display);
            String param = JSON.toJSONString(request);

            ActionResult actionResult = HttpClientUtils.getInstance().postJson("http://10.99.3.210:6001/SfaContractAPI/updateContractStatus", param, ActionResult.class);
            log.info("BasisVmDisplayIAL.syncContractStatusToBUSI...param->{}", param);
            if (!actionResult.isSuccess()) {
                log.error("BasisVmDisplayIAL.syncContractStatusToBUSI...param->{},actionResult->{}", param, JSON.toJSONString(actionResult));
            }
        }
        return true;
    }

    public boolean syncContractStatusToBUSI(Date startTime, Date endTime) throws Exception {
        List<String> mainCodeList = service.lambdaQuery()
                .select(BasisVwDisplay::getMainCode)
                .le(BasisVwDisplay::getUpdateDate, endTime)
                .ge(BasisVwDisplay::getUpdateDate, startTime)
                .ne(BasisVwDisplay::getSignStatus, "1")
                .list()
                .stream()
                .map(BasisVwDisplay::getMainCode)
                .distinct()
                .collect(Collectors.toList());
        for (int i = 0; i < mainCodeList.size(); i++) {
            String mainCode = mainCodeList.get(i);
            log.info("BasisVmDisplayIAL.syncContractStatusToBUSI...i->{},mainCode->{}", i, mainCode);
            boolean isSync = syncContractStatusToBUSI(Arrays.asList(mainCode));
            if (!isSync) {
                log.error("BasisVmDisplayIAL.syncContractStatusToBUSI...syncContractStatusToBUSI...fail,mainCode->{}", mainCode);
            }
        }
        return true;
    }
}
