# 📱 Muscle Nutrition Android App — Complete Development Guide

---

# 🎯 1. Product Definition

## Goal

Build a **fast, offline-first nutrition app** that:

* Tracks meals
* Calculates macros
* Optimizes cost (Protein/₹)
* Imports real-world food data (USDA API)

---

# 🧠 2. Core System Architecture

```text
UI (Compose)
   ↓
ViewModel (State + Validation)
   ↓
UseCases (Business Logic)
   ↓
Repository
   ↓
Room DB  +  API (optional)
```

---

# ⚙️ 3. Data Models (Strict)

## Food Model (Validated)

```kotlin
data class Food(
    val id: Int = 0,
    val name: String,
    val unit: String,
    val calories: Double,
    val protein: Double,
    val fat: Double,
    val fibre: Double,
    val price: Double
)
```

---

# ✅ 4. Input Validation Rules (CRITICAL)

## 🔒 Food Creation Validation

| Field    | Rule                  |
| -------- | --------------------- |
| name     | Required, min 2 chars |
| unit     | Required (g/ml/piece) |
| calories | ≥ 0                   |
| protein  | ≥ 0                   |
| fat      | ≥ 0                   |
| fibre    | ≥ 0                   |
| price    | ≥ 0                   |

---

## Example Validator

```kotlin
fun validateFood(food: Food): String? {
    if (food.name.length < 2) return "Invalid name"
    if (food.calories < 0) return "Calories must be ≥ 0"
    if (food.protein < 0) return "Protein must be ≥ 0"
    if (food.price < 0) return "Price must be ≥ 0"
    return null
}
```

---

## 🍽️ Meal Input Validation

| Field    | Rule       |
| -------- | ---------- |
| foodId   | Must exist |
| quantity | > 0        |

```kotlin
if (quantity <= 0) throw Exception("Invalid quantity")
```

---

## 🌐 API Validation

* Ignore foods with missing nutrients
* Default missing values → 0
* Reject null descriptions

---

# 🔄 5. Core Workflows

---

## 🥦 Workflow 1: Add Food (CRUD)

```text
User Input
   ↓
Validate Input
   ↓
Insert into Room DB
   ↓
Update UI (Flow)
```

---

## 🍽️ Workflow 2: Add Meal

```text
Select Food
   ↓
Enter Quantity
   ↓
Validate
   ↓
Calculate Nutrition
   ↓
Store MealItem
   ↓
Update Dashboard
```

---

## 📊 Workflow 3: Daily Tracking

```text
Fetch MealItems
   ↓
Aggregate Totals
   ↓
Compare with Targets
   ↓
Render Progress UI
```

---

## 💸 Workflow 4: Optimization

```text
Fetch Foods
   ↓
Compute Protein/₹
   ↓
Sort Descending
   ↓
Display Ranking
```

---

## 🌐 Workflow 5: API Import

```text
User Search
   ↓
API Call
   ↓
Parse Response
   ↓
Map to Food Model
   ↓
Save to Local DB
```

---

# 🎨 6. UI Flow (Strict Navigation)

```text
Splash
  ↓
Dashboard
  ↓
 ├── Meal Planner
 ├── Food Database
 ├── API Search
 ├── Optimization
 └── Grocery
```

---

# 📱 7. Screen-by-Screen Design

---

## 🟢 Splash Screen

### Purpose:

* Trust
* Branding

### UI:

* Center logo
* Fade animation

---

## 📊 Dashboard

### Components:

* Total Calories
* Protein Progress Bar
* Macro Breakdown

### Rules:

* Always show today's data
* No empty screen → show placeholder

---

## 🍽️ Meal Planner

### UI:

* Food dropdown
* Quantity input
* Live calculation

### UX Rule:

👉 Show results instantly (no button required)

---

## 🥦 Food Database Screen

### UI:

* List of foods
* Add/Edit/Delete buttons

### Form Rules:

* Inline validation errors
* Disable save if invalid

---

## 🌐 API Search Screen

### UI:

* Search bar
* Result list
* “Add” button

### UX:

* Show loading indicator
* Handle empty results

---

## 💸 Optimization Screen

### UI:

* Sorted list

```text
1. Chickpea → 1.58 protein/₹
2. Egg → 1.2 protein/₹
```

---

## 🛒 Grocery Screen

### UI:

* Aggregated weekly items
* Clean list

---

# 🎨 8. Design System

## Colors

| Type       | Color   |
| ---------- | ------- |
| Primary    | #22c55e |
| Background | #0f172a |
| Text       | White   |
| Error      | Red     |

---

## Typography

* Title → Bold
* Data → Medium
* Labels → Light

---

## Spacing Rules

* Padding: 12–16dp
* Card radius: 12dp

---

# ⚠️ 9. Error Handling

## UI Errors

* Show inline messages
* Avoid popups unless critical

---

## API Errors

```text
No Internet → "Check connection"
Empty Result → "No foods found"
```

---

## DB Errors

* Catch and log
* Show fallback UI

---

# 🚀 10. Performance Rules

* Use Flow instead of LiveData
* Avoid recomposition loops
* LazyColumn for lists
* No heavy logic in UI

---

# 🧠 11. Advanced Logic Layer

---

## Nutrition Calculation

```kotlin
fun calculate(food: Food, qty: Double): Nutrition {
    return Nutrition(
        calories = food.calories * qty,
        protein = food.protein * qty,
        fat = food.fat * qty,
        fibre = food.fibre * qty
    )
}
```

---

## Aggregation

```kotlin
totalProtein = meals.sumOf { it.protein }
```

---

# 🔐 12. Data Integrity Rules

* Never allow negative values
* Always validate before DB insert
* Keep units consistent (100g preferred)

---

# 🧪 13. Testing Strategy

* Unit test:

  * Validation
  * Calculations
* UI test:

  * Form submission
  * Navigation

---

# 🎯 14. Final Build Checklist

* ✅ All CRUD works
* ✅ No crashes on invalid input
* ✅ API import working
* ✅ Dashboard accurate
* ✅ Smooth UI

---

# 🏁 Final Thought

This app is:

* Not just UI
* Not just logic

👉 It is a **data-driven system with strict validation + predictable flow**

If you follow this guide exactly, you’ll build:
✔ Clean
✔ Stable
✔ Resume-level app

If you skip validation and flow discipline — it will break.

---
