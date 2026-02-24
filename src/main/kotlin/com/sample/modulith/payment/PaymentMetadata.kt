package com.sample.modulith.payment

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "payment",
    allowedDependencies = ["order::event"]  // order 모듈의 event 패키지만 접근 허용
)
class PaymentMetadata
