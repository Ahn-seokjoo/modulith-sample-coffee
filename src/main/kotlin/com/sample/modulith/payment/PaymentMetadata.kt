package com.sample.modulith.payment

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "payment",
    allowedDependencies = ["events"]
)
class PaymentMetadata
