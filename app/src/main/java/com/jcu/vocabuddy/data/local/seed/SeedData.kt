package com.jcu.vocabuddy.data.local.seed

data class SeedWord(val term: String, val fallbackExample: String)

data class SeedTopic(
    val slug: String,
    val name: String,
    val description: String,
    val iconKey: String,
    val words: List<SeedWord>
)

/** A word with no topic yet — gets assigned to the topic matching [tag] the first time it's swiped. */
data class UnassignedSeedWord(val term: String, val fallbackExample: String, val tag: String)

object SeedData {
    val topics = listOf(
        SeedTopic(
            slug = "travel",
            name = "Travel",
            description = "Words for getting around and exploring new places.",
            iconKey = "flight",
            words = listOf(
                SeedWord("itinerary", "Our itinerary includes three cities in two weeks."),
                SeedWord("layover", "We had a six-hour layover in Singapore."),
                SeedWord("passport", "Make sure your passport hasn't expired before you fly."),
                SeedWord("souvenir", "She bought a souvenir from every country she visited."),
                SeedWord("excursion", "The hotel organised a day excursion to the old town."),
                SeedWord("hostel", "We stayed in a cheap hostel near the train station."),
                SeedWord("currency", "You should exchange currency before you leave the airport."),
                SeedWord("wanderlust", "His wanderlust took him to over forty countries."),
                SeedWord("landmark", "The clock tower is the city's most famous landmark."),
                SeedWord("voyage", "The voyage across the Atlantic took eight days."),
                SeedWord("luggage", "Please keep your luggage with you at all times."),
                SeedWord("customs", "It took an hour to clear customs at the border.")
            )
        ),
        SeedTopic(
            slug = "food",
            name = "Food & Cooking",
            description = "Vocabulary for the kitchen and the dinner table.",
            iconKey = "restaurant",
            words = listOf(
                SeedWord("simmer", "Let the sauce simmer for twenty minutes."),
                SeedWord("garnish", "Garnish the plate with a sprig of mint."),
                SeedWord("marinate", "Marinate the chicken overnight for the best flavour."),
                SeedWord("saute", "Saute the onions until they turn golden."),
                SeedWord("whisk", "Whisk the eggs until they are light and fluffy."),
                SeedWord("appetizer", "We shared an appetizer before the main course."),
                SeedWord("cuisine", "The restaurant specialises in regional cuisine."),
                SeedWord("seasoning", "A pinch of seasoning brings out the flavour."),
                SeedWord("texture", "The cake has a wonderfully soft texture."),
                SeedWord("ingredient", "Fresh basil is the key ingredient in this dish."),
                SeedWord("delicacy", "Fried crickets are considered a delicacy in some regions."),
                SeedWord("savory", "I prefer savory snacks over sweet ones.")
            )
        ),
        SeedTopic(
            slug = "business",
            name = "Business & Work",
            description = "Everyday vocabulary for the workplace.",
            iconKey = "work",
            words = listOf(
                SeedWord("negotiate", "They spent hours negotiating the contract terms."),
                SeedWord("deadline", "The report is due before Friday's deadline."),
                SeedWord("revenue", "Revenue increased by ten percent last quarter."),
                SeedWord("colleague", "My colleague helped me finish the presentation."),
                SeedWord("entrepreneur", "She became an entrepreneur after leaving her corporate job."),
                SeedWord("invoice", "Please send the invoice by the end of the month."),
                SeedWord("strategy", "The team developed a new marketing strategy."),
                SeedWord("merger", "The merger created one of the largest firms in the industry."),
                SeedWord("productivity", "Working from home improved his productivity."),
                SeedWord("salary", "Her salary increased after the promotion."),
                SeedWord("overtime", "He worked overtime to finish the project on time."),
                SeedWord("resign", "She decided to resign after ten years at the company.")
            )
        ),
        SeedTopic(
            slug = "science",
            name = "Science & Technology",
            description = "Words for talking about how things work.",
            iconKey = "science",
            words = listOf(
                SeedWord("hypothesis", "The scientist tested her hypothesis with a controlled experiment."),
                SeedWord("algorithm", "The app uses an algorithm to recommend new songs."),
                SeedWord("molecule", "A water molecule is made of hydrogen and oxygen."),
                SeedWord("gravity", "Gravity pulls objects toward the centre of the Earth."),
                SeedWord("bandwidth", "The video kept buffering because of low bandwidth."),
                SeedWord("encryption", "The app uses encryption to protect your messages."),
                SeedWord("evolution", "The theory of evolution explains how species change over time."),
                SeedWord("prototype", "Engineers built a prototype before mass production."),
                SeedWord("synthesis", "Plants use photosynthesis to convert sunlight into energy."),
                SeedWord("velocity", "The car's velocity increased as it went downhill."),
                SeedWord("catalyst", "A catalyst speeds up a chemical reaction."),
                SeedWord("ecosystem", "Coral reefs support a rich and fragile ecosystem.")
            )
        ),
        SeedTopic(
            slug = "everyday",
            name = "Everyday Life",
            description = "Common words for describing daily routines.",
            iconKey = "home",
            words = listOf(
                SeedWord("routine", "Waking up early is part of her daily routine."),
                SeedWord("errand", "I need to run a few errands this afternoon."),
                SeedWord("leisure", "He spends his leisure time reading novels."),
                SeedWord("chore", "Taking out the trash is my least favourite chore."),
                SeedWord("neighbor", "Our neighbor waters our plants when we're away."),
                SeedWord("commute", "Her commute to work takes about forty minutes."),
                SeedWord("appliance", "The washing machine is an essential household appliance."),
                SeedWord("grocery", "We do our grocery shopping every Sunday."),
                SeedWord("habit", "Drinking water first thing in the morning is a healthy habit."),
                SeedWord("weather", "The weather changed suddenly from sunny to rainy."),
                SeedWord("schedule", "My schedule is packed with meetings this week."),
                SeedWord("hobby", "Painting has become her favourite hobby.")
            )
        )
    )

    val unassignedWords = listOf(
        UnassignedSeedWord("stopover", "We had a short stopover before the connecting flight.", "travel"),
        UnassignedSeedWord("expedition", "The team planned a two-week expedition into the mountains.", "travel"),
        UnassignedSeedWord("condiment", "Ketchup is a popular condiment in many countries.", "food"),
        UnassignedSeedWord("leftover", "We ate the leftover pasta for lunch.", "food"),
        UnassignedSeedWord("freelancer", "She works as a freelancer designing logos.", "business"),
        UnassignedSeedWord("quota", "The sales team met its quota for the month.", "business"),
        UnassignedSeedWord("circuit", "The engineer traced a fault in the circuit.", "science"),
        UnassignedSeedWord("genome", "Scientists mapped the entire human genome.", "science"),
        UnassignedSeedWord("houseplant", "She waters her houseplant every morning.", "everyday"),
        UnassignedSeedWord("reminder", "I set a reminder to call the dentist.", "everyday")
    )
}
