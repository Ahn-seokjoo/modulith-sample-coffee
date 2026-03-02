package com.sample.modulith.inventory

import org.springframework.modulith.ApplicationModule
import org.springframework.modulith.PackageInfo

@PackageInfo
@ApplicationModule(
    displayName = "inventory",
    allowedDependencies = ["order::event", "payment::event"],
)
class InventoryMetadata
