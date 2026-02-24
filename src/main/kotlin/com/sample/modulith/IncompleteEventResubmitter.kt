package com.sample.modulith

import org.springframework.modulith.events.IncompleteEventPublications
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Duration
import java.util.concurrent.TimeUnit

@Component
class IncompleteEventResubmitter(
    private val incompleteEventPublications: IncompleteEventPublications,
) {
    // 1분마다, 1분 이상 된 미완료 이벤트(PUBLISHED/FAILED) 재처리
    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
    fun resubmit() {
        incompleteEventPublications.resubmitIncompletePublicationsOlderThan(Duration.ofMinutes(1))
    }
}
