package com.duru.railway.common.scheduling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.duru.railway.business.SeatService;

// Arka planda çalışan iş: süresi dolan koltuk kilitlerini her dakika temizler
@Component
public class SeatLockCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(SeatLockCleanupJob.class);

    private final SeatService seatService;

    public SeatLockCleanupJob(SeatService seatService) {
        this.seatService = seatService;
    }

    @Scheduled(fixedRate = 60000)
    public void releaseExpiredLocks() {
        int released = seatService.releaseExpiredLocks();
        if (released > 0) {
            log.info("Süresi dolan {} koltuk kilidi kaldırıldı.", released);
        }
    }
}
