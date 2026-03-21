package com.health.nutripro.domain.mapper

import com.health.nutripro.data.local.entity.FoodEntity
import com.health.nutripro.domain.model.Food

fun FoodEntity.toDomain(): Food = Food(
    id       = id,
    name     = name,
    unit     = unit,
    quantity = quantity,
    calories = calories,
    protein  = protein,
    fat      = fat,
    fibre    = fibre,
    price    = price
)

fun Food.toEntity(): FoodEntity = FoodEntity(
    id       = id,
    name     = name,
    unit     = unit,
    quantity = quantity,
    calories = calories,
    protein  = protein,
    fat      = fat,
    fibre    = fibre,
    price    = price
)
