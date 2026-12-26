package com.example.data.model

object DietCatalog {

    val allMeals: List<MealPlanItem> = listOf(
        // ---------------- WEIGHT LOSS / FAT BURN CUT ----------------
        MealPlanItem(
            id = "wl_b", persona = DietPersona.WEIGHT_LOSS, category = MealCategory.BREAKFAST,
            name = "Egg-White Spinach & Berry Bowl",
            description = "Fluffy herb egg-white scramble with whole egg, wilted spinach & fresh berries.",
            calories = 340, proteinGrams = 34, carbsGrams = 26, fatGrams = 10, fiberGrams = 6, prepMinutes = 8,
            ingredients = listOf("1 whole egg + 4 egg whites", "1 cup baby spinach", "1/2 cup mixed berries", "1 slice sprouted toast"),
            benefitTag = "High Satiety"
        ),
        MealPlanItem(
            id = "wl_l", persona = DietPersona.WEIGHT_LOSS, category = MealCategory.LUNCH,
            name = "Grilled Lemon Chicken Greens",
            description = "Herb-marinated chicken breast over crisp arugula, cucumber, quinoa & light tahini.",
            calories = 460, proteinGrams = 46, carbsGrams = 32, fatGrams = 15, fiberGrams = 8, prepMinutes = 12,
            ingredients = listOf("160g grilled chicken breast", "1/2 cup cooked quinoa", "2 cups arugula & cucumber", "1 tbsp lemon tahini"),
            benefitTag = "Lean Protein"
        ),
        MealPlanItem(
            id = "wl_s", persona = DietPersona.WEIGHT_LOSS, category = MealCategory.SNACK,
            name = "Greek Yogurt & Almond Crunch",
            description = "Thick non-fat Greek yogurt dusted with cinnamon, chia seeds & sliced almonds.",
            calories = 210, proteinGrams = 22, carbsGrams = 14, fatGrams = 7, fiberGrams = 4, prepMinutes = 3,
            ingredients = listOf("180g plain 0% Greek yogurt", "10g roasted almonds", "1 tsp chia seeds", "Cinnamon pinch"),
            benefitTag = "Craving Control"
        ),
        MealPlanItem(
            id = "wl_d", persona = DietPersona.WEIGHT_LOSS, category = MealCategory.DINNER,
            name = "Baked Cod & Roasted Zucchini",
            description = "Citrus-baked white fish with charred zucchini, asparagus & cauliflower mash.",
            calories = 410, proteinGrams = 40, carbsGrams = 24, fatGrams = 16, fiberGrams = 7, prepMinutes = 18,
            ingredients = listOf("180g cod fillet", "1 cup roasted zucchini", "1 cup steamed asparagus", "1 tsp olive oil & lemon"),
            benefitTag = "Light Evening"
        ),

        // ---------------- MUSCLE GAIN / LEAN BULK ----------------
        MealPlanItem(
            id = "mg_b", persona = DietPersona.MUSCLE_GAIN, category = MealCategory.BREAKFAST,
            name = "Power Protein Oats & Banana",
            description = "Creamy rolled oats stirred with whey protein, peanut butter, banana & honey.",
            calories = 620, proteinGrams = 42, carbsGrams = 76, fatGrams = 16, fiberGrams = 9, prepMinutes = 7,
            ingredients = listOf("80g rolled oats", "1 scoop vanilla whey", "1 large banana", "1 tbsp natural peanut butter"),
            benefitTag = "Anabolic Fuel"
        ),
        MealPlanItem(
            id = "mg_l", persona = DietPersona.MUSCLE_GAIN, category = MealCategory.LUNCH,
            name = "Steak, Jasmine Rice & Broccoli",
            description = "Seared lean flank steak paired with steamed jasmine rice, avocado & sesame broccoli.",
            calories = 740, proteinGrams = 54, carbsGrams = 82, fatGrams = 21, fiberGrams = 6, prepMinutes = 18,
            ingredients = listOf("180g lean flank steak", "1.5 cups jasmine rice", "1 cup steamed broccoli", "1/3 sliced avocado"),
            benefitTag = "Mass Builder"
        ),
        MealPlanItem(
            id = "mg_s", persona = DietPersona.MUSCLE_GAIN, category = MealCategory.SNACK,
            name = "Berry Whey & Almond Smoothie",
            description = "Dense post-workout recovery shake with milk, frozen berries, oats & flaxseed.",
            calories = 430, proteinGrams = 34, carbsGrams = 48, fatGrams = 11, fiberGrams = 6, prepMinutes = 4,
            ingredients = listOf("300ml whole/oat milk", "1 scoop protein powder", "3/4 cup mixed berries", "2 tbsp rolled oats"),
            benefitTag = "Post-Workout"
        ),
        MealPlanItem(
            id = "mg_d", persona = DietPersona.MUSCLE_GAIN, category = MealCategory.DINNER,
            name = "Salmon Sweet Potato Power Bowl",
            description = "Pan-seared salmon fillet with roasted sweet potato cubes, edamame & quinoa.",
            calories = 690, proteinGrams = 46, carbsGrams = 68, fatGrams = 25, fiberGrams = 9, prepMinutes = 20,
            ingredients = listOf("170g Atlantic salmon", "200g sweet potato", "1/2 cup shelled edamame", "1/2 cup quinoa"),
            benefitTag = "Omega-3 Recovery"
        ),

        // ---------------- BALANCED EVERYDAY ----------------
        MealPlanItem(
            id = "bal_b", persona = DietPersona.BALANCED, category = MealCategory.BREAKFAST,
            name = "Avocado Sourdough & Poached Eggs",
            description = "Toasted artisan sourdough topped with smashed avocado, poached eggs & microgreens.",
            calories = 450, proteinGrams = 22, carbsGrams = 38, fatGrams = 23, fiberGrams = 8, prepMinutes = 10,
            ingredients = listOf("2 poached eggs", "1/2 ripe avocado", "2 slices sourdough", "Chili flakes & lemon"),
            benefitTag = "Sustained Energy"
        ),
        MealPlanItem(
            id = "bal_l", persona = DietPersona.BALANCED, category = MealCategory.LUNCH,
            name = "Mediterranean Harvest Bowl",
            description = "Grilled chicken, warm farro, cherry tomatoes, feta, olives & cucumber-herb dressing.",
            calories = 560, proteinGrams = 38, carbsGrams = 54, fatGrams = 20, fiberGrams = 9, prepMinutes = 14,
            ingredients = listOf("130g grilled chicken", "3/4 cup cooked farro", "Cherry tomatoes & olives", "30g crumbled feta"),
            benefitTag = "Heart Healthy"
        ),
        MealPlanItem(
            id = "bal_s", persona = DietPersona.BALANCED, category = MealCategory.SNACK,
            name = "Crisp Apple & Almond Butter",
            description = "Sliced Honeycrisp apple paired with creamy unsalted almond butter & pumpkin seeds.",
            calories = 260, proteinGrams = 7, carbsGrams = 28, fatGrams = 14, fiberGrams = 5, prepMinutes = 3,
            ingredients = listOf("1 medium crisp apple", "1.5 tbsp almond butter", "1 tsp pumpkin seeds"),
            benefitTag = "Afternoon Lift"
        ),
        MealPlanItem(
            id = "bal_d", persona = DietPersona.BALANCED, category = MealCategory.DINNER,
            name = "Herb Salmon & Quinoa Greens",
            description = "Oven-roasted salmon with lemon herb quinoa, charred asparagus & toasted sesame.",
            calories = 540, proteinGrams = 38, carbsGrams = 42, fatGrams = 24, fiberGrams = 7, prepMinutes = 20,
            ingredients = listOf("150g salmon fillet", "3/4 cup cooked quinoa", "1 cup asparagus", "1 tsp olive oil"),
            benefitTag = "Balanced Macros"
        ),

        // ---------------- VEGETARIAN ATHLETE ----------------
        MealPlanItem(
            id = "veg_b", persona = DietPersona.VEGETARIAN, category = MealCategory.BREAKFAST,
            name = "Cottage Cheese Berry Parfait",
            description = "High-protein cottage cheese layered with crunchy granola, blueberries & walnuts.",
            calories = 430, proteinGrams = 30, carbsGrams = 44, fatGrams = 15, fiberGrams = 6, prepMinutes = 4,
            ingredients = listOf("200g low-fat cottage cheese", "1/3 cup oat granola", "1/2 cup blueberries", "12g walnuts"),
            benefitTag = "Slow Protein"
        ),
        MealPlanItem(
            id = "veg_l", persona = DietPersona.VEGETARIAN, category = MealCategory.LUNCH,
            name = "Halloumi & Chickpea Grain Bowl",
            description = "Golden seared halloumi cheese with spiced chickpeas, spinach, quinoa & tzatziki.",
            calories = 580, proteinGrams = 30, carbsGrams = 56, fatGrams = 26, fiberGrams = 10, prepMinutes = 15,
            ingredients = listOf("80g grilled halloumi", "3/4 cup roasted chickpeas", "1/2 cup quinoa", "2 tbsp Greek tzatziki"),
            benefitTag = "Complete Amino"
        ),
        MealPlanItem(
            id = "veg_s", persona = DietPersona.VEGETARIAN, category = MealCategory.SNACK,
            name = "Roasted Edamame & Pear",
            description = "Sea-salt dry-roasted edamame beans with a juicy sliced pear.",
            calories = 240, proteinGrams = 16, carbsGrams = 26, fatGrams = 8, fiberGrams = 7, prepMinutes = 2,
            ingredients = listOf("1/3 cup roasted edamame", "1 fresh ripe pear"),
            benefitTag = "Fiber + Protein"
        ),
        MealPlanItem(
            id = "veg_d", persona = DietPersona.VEGETARIAN, category = MealCategory.DINNER,
            name = "Paneer & Lentil Curry Bowl",
            description = "Spiced tomato-ginger red lentil dal topped with lightly seared paneer & brown rice.",
            calories = 540, proteinGrams = 32, carbsGrams = 62, fatGrams = 17, fiberGrams = 11, prepMinutes = 22,
            ingredients = listOf("100g paneer cubes", "3/4 cup cooked red lentils", "1/2 cup brown rice", "Turmeric, garlic & spinach"),
            benefitTag = "Iron Rich"
        ),

        // ---------------- PLANT-POWERED VEGAN ----------------
        MealPlanItem(
            id = "vgn_b", persona = DietPersona.VEGAN, category = MealCategory.BREAKFAST,
            name = "Tofu Scramble & Avocado Toast",
            description = "Turmeric-spiced crumbled tofu with peppers, nutritional yeast & sprouted toast.",
            calories = 420, proteinGrams = 26, carbsGrams = 38, fatGrams = 19, fiberGrams = 10, prepMinutes = 10,
            ingredients = listOf("150g firm tofu", "1/2 tbsp nutritional yeast", "1/2 avocado", "1 slice sprouted toast"),
            benefitTag = "B12 & Protein"
        ),
        MealPlanItem(
            id = "vgn_l", persona = DietPersona.VEGAN, category = MealCategory.LUNCH,
            name = "Crispy Tempeh Quinoa Bowl",
            description = "Maple-tamari tempeh strips over warm quinoa, roasted sweet potato & kale.",
            calories = 560, proteinGrams = 31, carbsGrams = 66, fatGrams = 19, fiberGrams = 12, prepMinutes = 16,
            ingredients = listOf("120g organic tempeh", "3/4 cup quinoa", "1 cup sweet potato", "Massaged kale & tahini"),
            benefitTag = "Gut Friendly"
        ),
        MealPlanItem(
            id = "vgn_s", persona = DietPersona.VEGAN, category = MealCategory.SNACK,
            name = "Hummus & Rainbow Veggie Sticks",
            description = "Creamy lemon chickpea hummus with crisp bell peppers, carrots & hemp hearts.",
            calories = 240, proteinGrams = 10, carbsGrams = 24, fatGrams = 12, fiberGrams = 7, prepMinutes = 3,
            ingredients = listOf("4 tbsp classic hummus", "1 cup carrots & peppers", "1 tbsp hemp hearts"),
            benefitTag = "Plant Omega"
        ),
        MealPlanItem(
            id = "vgn_d", persona = DietPersona.VEGAN, category = MealCategory.DINNER,
            name = "Black Bean & Farro Power Chili",
            description = "Smoky slow-simmered black beans, tomatoes, corn & farro topped with cilantro & lime.",
            calories = 510, proteinGrams = 26, carbsGrams = 78, fatGrams = 10, fiberGrams = 16, prepMinutes = 20,
            ingredients = listOf("1 cup black beans", "1/2 cup cooked farro", "Crushed tomatoes & cumin", "1/4 sliced avocado"),
            benefitTag = "High Fiber"
        ),

        // ---------------- KETO / LOW-CARB ----------------
        MealPlanItem(
            id = "keto_b", persona = DietPersona.KETO, category = MealCategory.BREAKFAST,
            name = "Bacon, Avocado & Pasture Eggs",
            description = "Three soft-scrambled eggs cooked in butter alongside crispy bacon & sliced avocado.",
            calories = 520, proteinGrams = 28, carbsGrams = 5, fatGrams = 43, fiberGrams = 4, prepMinutes = 10,
            ingredients = listOf("3 whole eggs", "2 slices uncured bacon", "1/2 ripe avocado", "1 tsp grass-fed butter"),
            benefitTag = "3g Net Carbs"
        ),
        MealPlanItem(
            id = "keto_l", persona = DietPersona.KETO, category = MealCategory.LUNCH,
            name = "Steakhouse Caesar Cobb Salad",
            description = "Seared ribeye strips, romaine hearts, parmesan crisps, boiled egg & olive-oil dressing.",
            calories = 610, proteinGrams = 42, carbsGrams = 6, fatGrams = 47, fiberGrams = 3, prepMinutes = 12,
            ingredients = listOf("140g seared steak", "2 cups crisp romaine", "1 hard-boiled egg", "2 tbsp olive-oil Caesar"),
            benefitTag = "Deep Ketosis"
        ),
        MealPlanItem(
            id = "keto_s", persona = DietPersona.KETO, category = MealCategory.SNACK,
            name = "Macadamia Nuts & Cheese Cubes",
            description = "Buttery roasted macadamia nuts paired with aged white cheddar.",
            calories = 310, proteinGrams = 9, carbsGrams = 3, fatGrams = 29, fiberGrams = 2, prepMinutes = 1,
            ingredients = listOf("25g macadamia nuts", "30g aged cheddar cheese"),
            benefitTag = "Zero Crash"
        ),
        MealPlanItem(
            id = "keto_d", persona = DietPersona.KETO, category = MealCategory.DINNER,
            name = "Garlic Butter Salmon & Asparagus",
            description = "Skin-on wild salmon basted in garlic herb butter with crisp roasted asparagus.",
            calories = 540, proteinGrams = 38, carbsGrams = 5, fatGrams = 41, fiberGrams = 3, prepMinutes = 16,
            ingredients = listOf("170g salmon fillet", "1 cup roasted asparagus", "1 tbsp garlic herb butter", "Lemon wedge"),
            benefitTag = "Brain Fuel"
        ),

        // ---------------- DIABETIC-FRIENDLY / LOW-GI ----------------
        MealPlanItem(
            id = "dm_b", persona = DietPersona.DIABETIC_FRIENDLY, category = MealCategory.BREAKFAST,
            name = "Steel-Cut Chia & Egg Duo",
            description = "Cinnamon chia-flax porridge side paired with two soft-boiled eggs for flat glucose.",
            calories = 390, proteinGrams = 24, carbsGrams = 28, fatGrams = 20, fiberGrams = 11, prepMinutes = 10,
            ingredients = listOf("2 boiled eggs", "1/2 cup cooked steel-cut oats", "1 tbsp chia + flax seeds", "Cinnamon & unsweetened milk"),
            benefitTag = "Low Glycemic"
        ),
        MealPlanItem(
            id = "dm_l", persona = DietPersona.DIABETIC_FRIENDLY, category = MealCategory.LUNCH,
            name = "Turkey Lentil Garden Plate",
            description = "Herb roasted turkey slices with green lentils, leafy greens, cucumber & olive oil.",
            calories = 460, proteinGrams = 40, carbsGrams = 34, fatGrams = 18, fiberGrams = 10, prepMinutes = 12,
            ingredients = listOf("140g roasted turkey breast", "1/2 cup green lentils", "2 cups mixed greens", "1 tbsp extra-virgin olive oil"),
            benefitTag = "Steady Glucose"
        ),
        MealPlanItem(
            id = "dm_s", persona = DietPersona.DIABETIC_FRIENDLY, category = MealCategory.SNACK,
            name = "Walnuts & Crisp Cucumber Slices",
            description = "Raw walnuts with cucumber rounds and herb cottage cheese dip.",
            calories = 220, proteinGrams = 12, carbsGrams = 8, fatGrams = 16, fiberGrams = 3, prepMinutes = 3,
            ingredients = listOf("20g raw walnuts", "80g plain cottage cheese", "1 cup sliced cucumber"),
            benefitTag = "No Spike"
        ),
        MealPlanItem(
            id = "dm_d", persona = DietPersona.DIABETIC_FRIENDLY, category = MealCategory.DINNER,
            name = "Lemon Chicken & Barley Veggies",
            description = "Grilled chicken thigh with pearled barley, roasted cauliflower & leafy greens.",
            calories = 480, proteinGrams = 38, carbsGrams = 38, fatGrams = 19, fiberGrams = 9, prepMinutes = 20,
            ingredients = listOf("150g grilled chicken", "1/2 cup cooked barley", "1 cup roasted cauliflower", "Fresh parsley & lemon"),
            benefitTag = "Slow Release"
        ),

        // ---------------- SENIOR VITALITY 55+ ----------------
        MealPlanItem(
            id = "sen_b", persona = DietPersona.SENIOR_VITALITY, category = MealCategory.BREAKFAST,
            name = "Soft Scrambled Eggs & Oat Toast",
            description = "Gentle creamy scrambled eggs with sautéed spinach, whole-grain oat toast & calcium yogurt.",
            calories = 410, proteinGrams = 26, carbsGrams = 36, fatGrams = 18, fiberGrams = 6, prepMinutes = 8,
            ingredients = listOf("2 pasture-raised eggs", "1/2 cup tender spinach", "1 slice whole-oat toast", "100g fortified Greek yogurt"),
            benefitTag = "Bone & Muscle"
        ),
        MealPlanItem(
            id = "sen_l", persona = DietPersona.SENIOR_VITALITY, category = MealCategory.LUNCH,
            name = "Warm Salmon & Sweet Potato Soup",
            description = "Hearty anti-inflammatory ginger-turmeric soup with flaked salmon, sweet potato & kale.",
            calories = 480, proteinGrams = 34, carbsGrams = 42, fatGrams = 19, fiberGrams = 7, prepMinutes = 18,
            ingredients = listOf("130g cooked salmon", "150g diced sweet potato", "1 cup tender kale", "Low-sodium bone broth"),
            benefitTag = "Joint Comfort"
        ),
        MealPlanItem(
            id = "sen_s", persona = DietPersona.SENIOR_VITALITY, category = MealCategory.SNACK,
            name = "Kefir Berry Digestive Smoothie",
            description = "Probiotic-rich kefir blended with wild blueberries and ground flaxseed.",
            calories = 230, proteinGrams = 15, carbsGrams = 24, fatGrams = 8, fiberGrams = 4, prepMinutes = 3,
            ingredients = listOf("200ml plain kefir", "1/2 cup blueberries", "1 tbsp ground flaxseed"),
            benefitTag = "Calcium + Gut"
        ),
        MealPlanItem(
            id = "sen_d", persona = DietPersona.SENIOR_VITALITY, category = MealCategory.DINNER,
            name = "Herb Turkey & Mashed Root Veggies",
            description = "Tender rosemary turkey medallions with silky parsnip-carrot mash & steamed green beans.",
            calories = 460, proteinGrams = 36, carbsGrams = 44, fatGrams = 15, fiberGrams = 8, prepMinutes = 20,
            ingredients = listOf("140g turkey breast", "150g parsnip & carrot", "1 cup green beans", "1 tsp olive oil"),
            benefitTag = "Easy Digestion"
        ),

        // ---------------- BUSY DESK PRO ----------------
        MealPlanItem(
            id = "desk_b", persona = DietPersona.DESK_WORKER, category = MealCategory.BREAKFAST,
            name = "Overnight Protein Chia Oats",
            description = "Grab-and-go jar prepped the night before with Greek yogurt, oats, chia & berries.",
            calories = 420, proteinGrams = 32, carbsGrams = 46, fatGrams = 11, fiberGrams = 9, prepMinutes = 2,
            ingredients = listOf("1/2 cup rolled oats", "150g Greek yogurt", "1 tbsp chia seeds", "1/2 cup berries"),
            benefitTag = "2-Min Grab"
        ),
        MealPlanItem(
            id = "desk_l", persona = DietPersona.DESK_WORKER, category = MealCategory.LUNCH,
            name = "High-Protein Tuna Avocado Wrap",
            description = "Whole-wheat wrap stuffed with wild tuna, smashed avocado, crisp greens & lemon.",
            calories = 490, proteinGrams = 40, carbsGrams = 38, fatGrams = 20, fiberGrams = 8, prepMinutes = 6,
            ingredients = listOf("1 can wild tuna", "1/2 ripe avocado", "1 high-fiber tortilla", "Handful baby spinach"),
            benefitTag = "No Microwave"
        ),
        MealPlanItem(
            id = "desk_s", persona = DietPersona.DESK_WORKER, category = MealCategory.SNACK,
            name = "Roasted Almonds & String Cheese",
            description = "Zero-mess desk drawer protein pack to beat the 3 PM energy slump.",
            calories = 240, proteinGrams = 14, carbsGrams = 6, fatGrams = 18, fiberGrams = 3, prepMinutes = 1,
            ingredients = listOf("22g raw almonds", "1 part-skim mozzarella stick"),
            benefitTag = "Focus Fuel"
        ),
        MealPlanItem(
            id = "desk_d", persona = DietPersona.DESK_WORKER, category = MealCategory.DINNER,
            name = "10-Min Garlic Shrimp Stir-Fry",
            description = "Quick skillet shrimp tossed with snap peas, bell pepper, garlic & microwave brown rice.",
            calories = 470, proteinGrams = 38, carbsGrams = 46, fatGrams = 14, fiberGrams = 6, prepMinutes = 10,
            ingredients = listOf("170g peeled shrimp", "1.5 cups stir-fry veggies", "3/4 cup brown rice", "1 tbsp low-sodium soy & ginger"),
            benefitTag = "10-Min Skillet"
        )
    )

    fun mealsForPersona(persona: DietPersona): List<MealPlanItem> {
        return allMeals.filter { it.persona == persona }
            .sortedBy { it.category.sortOrder }
    }
}
