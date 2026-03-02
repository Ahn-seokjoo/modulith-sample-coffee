package com.sample.modulith.inventory.internal

import org.springframework.data.jpa.repository.JpaRepository

interface PendingDeductionRepository : JpaRepository<PendingDeduction, Long>
