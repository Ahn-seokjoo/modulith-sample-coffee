package com.sample.modulith.events

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "events",
    allowedDependencies = [],  // 아무것도 의존하지 않는 leaf 모듈
)
class EventsMetadata
