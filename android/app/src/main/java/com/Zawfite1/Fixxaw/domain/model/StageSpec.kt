package com.Zawfite1.Fixxaw.domain.model

data class StageSpec(
    val index: Int,
    val district: Int,
    val pegRows: Int,
    val pegCols: Int,
    val receiverCount: Int,
    val sequenceLength: Int,
    val wellBudget: Int,
    val integrity: Int
)
