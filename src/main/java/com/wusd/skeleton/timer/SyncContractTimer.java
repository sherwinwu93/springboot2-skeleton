package com.wusd.skeleton.timer;

import com.wusd.skeleton.ial.BasisVmDisplayIAL;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@EnableScheduling
@Component
public class SyncContractTimer {
    @Autowired
    private BasisVmDisplayIAL iAL;
    @Value("${isRunning}")
    private boolean isRunning = false;

    @Scheduled(cron = "0 0/1 * * * ?")
    public void syncContractStatusToBUSI() {
        if (!isRunning) return;
        DateTime now = DateTime.now();
        try {
            iAL.syncContractStatusToBUSI(now.plusMinutes(-2).toDate(), now.millisOfDay().withMaximumValue().toDate());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
