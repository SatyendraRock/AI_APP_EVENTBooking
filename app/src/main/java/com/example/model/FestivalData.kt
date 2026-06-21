package com.example.model

import androidx.compose.ui.graphics.Color

data class Artist(
    val id: String,
    val name: String,
    val genre: String,
    val day: Int, // 1, 2, or 3
    val time: String,
    val stage: String,
    val isHeadliner: Boolean = false,
    val isCoHeadliner: Boolean = false,
    val popularity: Int = 100, // For display ordering
    val gradientColors: List<Color> // Programmatic dynamic colorful thumbnail
)

data class ScheduleSlot(
    val time: String,
    val artistName: String,
    val subGenre: String,
    val isHeadliner: Boolean = false
)

data class FAQItem(
    val id: String,
    val question: String,
    val answer: String
)

data class Testimonial(
    val id: String,
    val name: String,
    val role: String, // e.g., "Regular Attendee", "VIP Pass Holder"
    val comment: String,
    val rating: Int, // 1 to 5
    val avatarGradient: List<Color>
)

data class TicketTier(
    val id: String,
    val name: String,
    val price: Double,
    val originalPrice: Double,
    val benefits: List<String>,
    val availabilityTag: String,
    val hexColor: Color,
    val isPopular: Boolean = false
)

object FestivalData {
    val ticketTiers = listOf(
        TicketTier(
            id = "early_bird",
            name = "EARLY BIRD PASS",
            price = 229.0,
            originalPrice = 349.0,
            benefits = listOf(
                "3-Day General Admission entry",
                "Full access to all 4 stages & main Oasis Garden",
                "Eco-friendly commemorative wristband",
                "Exclusive festival merch pre-order portal",
                "Special Early Bird desert welcome pack"
            ),
            availabilityTag = "Countdown Active - 35% OFF",
            hexColor = Color(0xFFFF007F), // Neon Pink
            isPopular = false
        ),
        TicketTier(
            id = "regular",
            name = "REGULAR GA PASS",
            price = 349.0,
            originalPrice = 349.0,
            benefits = listOf(
                "3-Day General Admission entry",
                "Full access to all 4 stages & main Oasis Garden",
                "Standard entry lanes",
                "Commemorative physical wristband"
            ),
            availabilityTag = "Selling Fast",
            hexColor = Color(0xFF00F2FE), // Neon Cyan
            isPopular = true
        ),
        TicketTier(
            id = "vip_pass",
            name = "VIP SUNRISE EXTRA",
            price = 799.0,
            originalPrice = 799.0,
            benefits = listOf(
                "3-Day VIP entry to all event grounds",
                "Premium elevated stage-front viewing decks",
                "Access to air-conditioned Desert Lounges",
                "Private complimentary organic cocktail bars",
                "Fast-track RFID VIP express entrance",
                "Premium clean restrooms & lockbox rentals",
                "Complimentary Day 1 Premium Parking Pass"
            ),
            availabilityTag = "Limited Quantity",
            hexColor = Color(0xFFFFD700), // Electric Gold
            isPopular = false
        )
    )

    val artists = listOf(
        Artist("1", "RUFUS DU SOL", "Melodic House & Techno", 1, "10:30 PM", "Mirage Main Stage", isHeadliner = true, gradientColors = listOf(Color(0xFF8B00FF), Color(0xFFFF007F))),
        Artist("2", "FLUME", "Future Bass & Electronic", 2, "11:00 PM", "Mirage Main Stage", isHeadliner = true, gradientColors = listOf(Color(0xFF00F2FE), Color(0xFF4FACFE))),
        Artist("3", "OODESZA", "Ambient Electronic Live", 3, "10:00 PM", "Mirage Main Stage", isHeadliner = true, gradientColors = listOf(Color(0xFFFF0844), Color(0xFFFFB199))),
        
        Artist("4", "PEGGY GOU", "Deep House & Acid Techno", 1, "09:00 PM", "Pulse Dome", isCoHeadliner = true, gradientColors = listOf(Color(0xFFFA709A), Color(0xFEE140))),
        Artist("5", "DISCLOSURE", "UK GARAGE / HOUSE", 2, "09:15 PM", "Pulse Dome", isCoHeadliner = true, gradientColors = listOf(Color(0xFF00223E), Color(0xFF1D976C))),
        Artist("6", "LANE 8", "Dreamy Progressive House", 3, "08:15 PM", "Oasis Garden", isCoHeadliner = true, gradientColors = listOf(Color(0xFF6B11FF), Color(0xFF00E5FF))),
        Artist("7", "FISHER", "Tech House & Minimal", 1, "07:30 PM", "Pulse Dome", isCoHeadliner = false, gradientColors = listOf(Color(0xFFED3B8B), Color(0xFFFFF000))),
        
        Artist("8", "FRED AGAIN.. [LIVE]", "House & Experimental Kinaesthetic", 2, "07:45 PM", "Mirage Main Stage", isCoHeadliner = true, gradientColors = listOf(Color(0xFF13547A), Color(0xFF80D0C7))),
        Artist("9", "BOILER ROOM CLIQUE", "Underground Industrial Techno", 3, "08:30 PM", "Pulse Dome", isCoHeadliner = false, gradientColors = listOf(Color(0xFF0D0B14), Color(0xFFFF007F))),
        
        Artist("10", "Elderbrook", "Live Indie Electronic", 1, "06:00 PM", "Oasis Garden", isCoHeadliner = false, gradientColors = listOf(Color(0xFF23074D), Color(0xFFCC533D))),
        Artist("11", "Yotto", "Deep Progressive", 1, "04:30 PM", "Oasis Garden", gradientColors = listOf(Color(0xFF381245), Color(0xFF00F2FE))),
        Artist("12", "Monolink", "Live Vocal Techno", 2, "06:00 PM", "Pulse Dome", gradientColors = listOf(Color(0xFF22C1C3), Color(0xFFFDBB2D))),
        Artist("13", "Sofi Tukker", "Dance Pop / Live", 2, "04:45 PM", "Mirage Main Stage", gradientColors = listOf(Color(0xFFFE0946), Color(0xFF9809FE))),
        Artist("14", "ZHU", "Synth Pop & Noir House", 3, "06:30 PM", "Pulse Dome", gradientColors = listOf(Color(0xFF3B41C5), Color(0xFFA9F1DF))),
        Artist("15", "Ben Böhmer", "Cinematic Melodic Techno", 3, "05:00 PM", "Oasis Garden", gradientColors = listOf(Color(0xFFA333FF), Color(0xFFFF007F)))
    )

    val scheduleByDayAndStage = mapOf(
        // Day 1
        1 to mapOf(
            "Mirage Main Stage" to listOf(
                ScheduleSlot("04:00 PM - 05:30 PM", "Golden Hour DJ Set", "Ambient Organic Warm"),
                ScheduleSlot("05:45 PM - 07:15 PM", "SG Lewis", "Disco Electronic"),
                ScheduleSlot("07:45 PM - 09:30 PM", "KAYTRANADA", "Hip-Hop / Electronic Beats"),
                ScheduleSlot("10:30 PM - Midnight", "RUFUS DU SOL", "Melodic House & Techno", isHeadliner = true)
            ),
            "Pulse Dome" to listOf(
                ScheduleSlot("03:30 PM - 05:00 PM", "Gorgon City Live Set", "Synth UK Tech House"),
                ScheduleSlot("05:15 PM - 07:00 PM", "Yotto", "Deep Progressive"),
                ScheduleSlot("07:30 PM - 09:00 PM", "FISHER", "Tech House & Minimal"),
                ScheduleSlot("09:15 PM - 11:30 PM", "PEGGY GOU", "Deep House & Acid Techno", isHeadliner = false)
            ),
            "Oasis Garden" to listOf(
                ScheduleSlot("03:00 PM - 04:30 PM", "LP Giobbi", "Piano Deep House"),
                ScheduleSlot("04:45 PM - 06:15 PM", "Elderbrook", "Live Indie Electronic"),
                ScheduleSlot("06:30 PM - 08:30 PM", "Nora En Pure", "Chilled Deep Progressive"),
                ScheduleSlot("08:45 PM - 11:00 PM", "Marsh Live Set", "Melodic Vocal House")
            )
        ),
        // Day 2
        2 to mapOf(
            "Mirage Main Stage" to listOf(
                ScheduleSlot("04:00 PM - 05:30 PM", "Sofi Tukker", "Dance Pop / Live"),
                ScheduleSlot("05:45 PM - 07:15 PM", "Bonobo Live", "Downtempo Orchestrated Electronic"),
                ScheduleSlot("07:45 PM - 09:30 PM", "FRED AGAIN.. [LIVE]", "House / Cinematic Beats"),
                ScheduleSlot("11:00 PM - Midnight", "FLUME", "Future Bass & Electronic", isHeadliner = true)
            ),
            "Pulse Dome" to listOf(
                ScheduleSlot("03:30 PM - 05:00 PM", "John Summit", "Vocal Tech House"),
                ScheduleSlot("05:15 PM - 07:00 PM", "Monolink", "Live Vocal Techno"),
                ScheduleSlot("07:30 PM - 09:00 PM", "ACRAZE", "Club House Beats"),
                ScheduleSlot("09:15 PM - 11:30 PM", "DISCLOSURE", "UK GARAGE / HOUSE")
            ),
            "Oasis Garden" to listOf(
                ScheduleSlot("03:00 PM - 04:30 PM", "Tourist", "Liquid Atmospheric Beats"),
                ScheduleSlot("04:45 PM - 06:15 PM", "Tinlicker [Live]", "Dream Trance & Progressive"),
                ScheduleSlot("06:30 PM - 08:30 PM", "Eli & Fur", "Melodic Vocal Indigo"),
                ScheduleSlot("08:45 PM - 11:00 PM", "Sultan + Shepard", "Ambient Organic Progressive")
            )
        ),
        // Day 3
        3 to mapOf(
            "Mirage Main Stage" to listOf(
                ScheduleSlot("03:30 PM - 05:00 PM", "Bob Moses Live Trio", "Dark Synth Indie Pop"),
                ScheduleSlot("05:15 PM - 06:45 PM", "Tycho Solo Set", "Chillwave Sunrise Vibe"),
                ScheduleSlot("07:15 PM - 09:00 PM", "Gorgon City Live Set II", "Summer Classic House"),
                ScheduleSlot("10:00 PM - Midnight", "ODESZA", "Ambient Electronic Live", isHeadliner = true)
            ),
            "Pulse Dome" to listOf(
                ScheduleSlot("03:30 PM - 05:00 PM", "Dom Dolla", "Raw Tech House"),
                ScheduleSlot("05:15 PM - 07:00 PM", "ZHU", "Synth Pop & Noir House"),
                ScheduleSlot("07:15 PM - 09:00 PM", "Amelie Lens", "Hard Rave Techno"),
                ScheduleSlot("09:15 PM - Midnight", "BOILER ROOM CLIQUE", "Underground Industrial Techno")
            ),
            "Oasis Garden" to listOf(
                ScheduleSlot("03:00 PM - 04:30 PM", "Jody Wisternoff", "Vocal Classic Progressive"),
                ScheduleSlot("04:45 PM - 06:15 PM", "Ben Böhmer", "Cinematic Melodic Techno"),
                ScheduleSlot("06:30 PM - 08:30 PM", "LANE 8", "Dreamy Progressive House"),
                ScheduleSlot("08:45 PM - 11:00 PM", "Le Youth", "Deep Organic House")
            )
        )
    )

    val faqItems = listOf(
        FAQItem("1", "Where is NeonOasis located and how can I get there?", "NeonOasis 2026 takes place at the pristine Empire Ranch Outdoor Event Grounds in Palm Springs, California. It is approximately a 2-hour drive from Los Angeles. Shuttles are available daily from designated LA and Palm Springs transit hubs."),
        FAQItem("2", "How does the Early Bird Offer countdown timer work?", "Our promotional Tier 1 Early Bird ticket is heavily discounted (35% off regular ticket rates) and is strictly available for the first 2 hours of app launch. Be sure to book before the live countdown timer on your screen reaches double zeros! Once expired, rates revert to standard festival prices."),
        FAQItem("3", "What is the parking map and how do I secure a parking spot?", "Parking lots are clearly mapped out into General Parking (Zone G), VIP Parking (Zone V - adjacent to direct main check-in), and Rideshare/Transit Dropoffs. We strongly recommend securing a parking pass on the app pre-emptively during the ticket booking checkout flow to guarantee a spot closer to the main gates!"),
        FAQItem("4", "Are food, water, and locker rentals available on-site?", "Yes! There will be multiple eco-oasis hydration stations (free clean drinking water, bring your reusable cups). There will be a massive organic food truck village with vegan, gluten-free, and gourmet desert culinary stands. Fast-charging lockers can also be booked ahead of time or on-site via RFID wristbands."),
        FAQItem("5", "What is the entry wristband policy?", "Wristbands will be shipped to your billing address 3-4 weeks prior to the festival. Early Bird buyers enjoy a unique biodegradable wristband design. Replacements on-site will require the booking ID and valid physical government ID verification.")
    )

    val testimonials = listOf(
        Testimonial("1", "Seraphina Vance", "VIP Pass Holder", "The laser lighting, sunset desert views, and effortless VIP deck access made last year absolute magic. Literally the cleanest sound design I have ever heard in a desert bowl! 11/10 experience.", 5, listOf(Color(0xFF00F2FE), Color(0xFF6B11FF))),
        Testimonial("2", "Marcus 'Koz' Landry", "3-Year Veteran", "Early Bird tickets are an absolute steal. The local parking pass integration on this app is extremely smooth. Pro-tip: get the Pulse Dome parking lot, it saves a 20min hike across dunes!", 5, listOf(Color(0xFFFF007F), Color(0xFFFFD700))),
        Testimonial("3", "Elena Rostova", "Regular GA Guest", "Rufus Du Sol performing under the desert moonlight was a spiritual rebirth. The Oasis Garden visuals are out of this world. Booking was so seamless and fast, I got early bird in 45 seconds!", 5, listOf(Color(0xFF13547A), Color(0xFF80D0C7)))
    )

    val galleryImages = listOf(
        Pair("MIRAGE INDIGO STAGE", "A towering neon structure mimicking a desert mirage, casting sharp magenta lasers into a starry Palm Springs night."),
        Pair("PULSE CYBER DOME", "An immersive hemispherical dome filled with interactive overhead screens, retro-future lasers, and high-density projection mapping."),
        Pair("THE OASIS GARDEN", "A chillout sanctuary glowing with luminescent faux-flora, ambient projection trails on palm trees, and cozy velvet beanbags."),
        Pair("COSMIC SUNSET SLATE", "Capturing that golden transition hour when light bounces off the San Jacinto Mountains and the desert sky explodes into electric lavender.")
    )
}
