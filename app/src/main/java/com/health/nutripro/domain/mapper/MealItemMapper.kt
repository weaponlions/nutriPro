package com.health.nutripro.domain.mapper

import com.health.nutripro.data.local.entity.MealItemEntity
import com.health.nutripro.domain.model.Food
import com.health.nutripro.domain.model.MealItem

fun MealItemEntity.toDomain(food: Food): MealItem = MealItem(
    id       = id,
    food     = food,
    quantity = quantity,
    date     = date
)

fun MealItem.toEntity(): MealItemEntity = MealItemEntity(
    id       = id,
    foodId   = food.id,
    quantity = quantity,
    date     = date
)
