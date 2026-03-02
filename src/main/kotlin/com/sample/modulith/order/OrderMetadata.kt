package com.sample.modulith.order

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "order",
    allowedDependencies = ["events", "inventory"],
)
class OrderMetadata
