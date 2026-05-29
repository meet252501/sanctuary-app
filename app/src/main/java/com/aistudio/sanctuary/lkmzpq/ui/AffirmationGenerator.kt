package com.aistudio.sanctuary.lkmzpq.ui

/**
 * On-device AI Affirmation Generator.
 * Uses goal-based templates Ã— mood levels to produce personalized affirmations.
 * No API key required â€” fully offline.
 */
object AffirmationGenerator {

    private val templates = mapOf(
        "Confidence" to mapOf(
            1 to listOf(
                "Even when I feel low, I trust that my confidence is quietly rebuilding.",
                "I am allowed to feel uncertain today â€” it doesn't define my worth.",
                "I am gentle with myself as I find my footing again.",
                "My value isn't measured by how I feel in this moment.",
                "I am more resilient than this difficult feeling suggests."
            ),
            2 to listOf(
                "I am beginning to reconnect with my inner strength.",
                "I acknowledge my challenges and know I have the power to overcome them.",
                "I am taking small, courageous steps toward the person I want to become.",
                "My confidence is growing with every breath I take.",
                "I believe in my potential, even on the hard days."
            ),
            3 to listOf(
                "I trust my intuition and act with quiet, steady confidence.",
                "I am worthy of every opportunity that comes my way.",
                "I stand tall in my truth and own my space in this world.",
                "My unique perspective is valuable and worth sharing.",
                "I have everything within me that I need to succeed today."
            ),
            4 to listOf(
                "I move through the world with grace, power, and authentic confidence.",
                "I speak my truth boldly and inspire others around me.",
                "My confidence is magnetic and draws incredible people and opportunities.",
                "I am becoming more powerfully myself with every passing day.",
                "I embrace challenges as proof of my expanding capabilities."
            ),
            5 to listOf(
                "I am an unstoppable force of nature â€” confident, capable, and extraordinary!",
                "I radiate power and possibility in everything I do!",
                "I am the most powerful version of myself, and I claim that fully!",
                "There is nothing I cannot handle â€” I am built for greatness!",
                "My confidence shakes mountains and my presence transforms every room!"
            )
        ),
        "Health" to mapOf(
            1 to listOf(
                "I am allowed to rest and recover â€” healing takes time.",
                "My body is doing its best, and I honor that process today.",
                "Even small acts of self-care matter enormously right now.",
                "I am gentle with my body as it heals and restores.",
                "I breathe slowly and allow my body the peace it deserves."
            ),
            2 to listOf(
                "I am making small choices that support my health and wellbeing.",
                "Each breath I take is a gift I choose to receive fully.",
                "I am committed to nourishing my body with kindness today.",
                "My health journey is unique and I honor my own pace.",
                "I listen to my body's wisdom and respond with compassion."
            ),
            3 to listOf(
                "My body is strong, capable, and healing with every breath.",
                "I nourish myself with wholesome choices that reflect my self-love.",
                "Vitality flows through me â€” I am vibrant and energized.",
                "Every cell in my body is bathed in healing light and intention.",
                "I am grateful for the remarkable body that carries me through life."
            ),
            4 to listOf(
                "My body is a temple of strength, resilience, and radiant health.",
                "I am thriving â€” mentally, physically, and spiritually whole.",
                "My energy is infectious and my health inspires others around me.",
                "I feel alive with purpose and power in every part of my body.",
                "Wellness is my natural state and I return to it with ease."
            ),
            5 to listOf(
                "I am a powerhouse of health, strength, and unstoppable vitality!",
                "My body performs miracles daily â€” I am in peak, extraordinary form!",
                "I am completely alive with energy, health, and magnificent strength!",
                "Every system in my body operates with perfect, powerful precision!",
                "I am the embodiment of radiant, explosive, magnificent health!"
            )
        ),
        "Love" to mapOf(
            1 to listOf(
                "Even when love feels distant, it is always within me.",
                "I am worthy of love exactly as I am in this difficult moment.",
                "I open myself to receive compassion, starting with myself.",
                "Love is patient â€” it waits for me when I cannot feel it yet.",
                "I am held by the universe, even in this lonely feeling."
            ),
            2 to listOf(
                "I am beginning to open my heart to love and connection.",
                "I deserve kindness and I am learning to let it in.",
                "Love finds me when I am ready, and I am growing more ready each day.",
                "I am worthy of deep, authentic, soul-nourishing connection.",
                "I release old wounds and make room for love to flourish."
            ),
            3 to listOf(
                "I give and receive love freely, openly, and authentically.",
                "My heart is a sanctuary of warmth and compassion.",
                "I attract relationships that are deeply fulfilling and mutually nurturing.",
                "Love flows through me and creates beauty in all my relationships.",
                "I am surrounded by love in all its magnificent forms."
            ),
            4 to listOf(
                "I radiate a love so pure and powerful it transforms everything around me.",
                "My heart is overflowing with gratitude for the love in my life.",
                "I am deeply loved, cherished, and celebrated by those around me.",
                "I share my love freely and it returns to me multiplied.",
                "Love is the foundation of everything I am and everything I create."
            ),
            5 to listOf(
                "I am a vessel of infinite, boundless, transformative love!",
                "My love is a superpower that heals, inspires, and uplifts!",
                "I am completely loved, completely loving, and completely whole!",
                "The love I carry is changing the world around me!",
                "I am the embodiment of pure, radiant, revolutionary love!"
            )
        ),
        "Success" to mapOf(
            1 to listOf(
                "Even on difficult days, I am still moving toward my dreams.",
                "My setbacks are not failures â€” they are redirections toward my purpose.",
                "I release the pressure of perfection and trust my journey.",
                "Success is not a straight line â€” I am still on my path.",
                "I honor the effort I am giving, even when results feel slow."
            ),
            2 to listOf(
                "I am making meaningful progress, even when I cannot see it yet.",
                "Every small action I take is building toward something extraordinary.",
                "I trust the process and remain committed to my vision.",
                "Success flows to those who persist â€” and I choose to persist.",
                "I am becoming the person who naturally achieves great things."
            ),
            3 to listOf(
                "I am aligned with my purpose and success flows naturally to me.",
                "My goals are achievable and I have everything I need to reach them.",
                "I create success through discipline, focus, and daily commitment.",
                "The universe supports my vision and opens doors on my path.",
                "I am exactly where I need to be on my journey to greatness."
            ),
            4 to listOf(
                "I am a high achiever and I consistently exceed my own expectations.",
                "Success recognizes me and chooses me because I have prepared for it.",
                "Every goal I set, I achieve with grace, precision, and power.",
                "I am building an extraordinary life through extraordinary actions.",
                "My success inspires and uplifts everyone around me."
            ),
            5 to listOf(
                "I am an absolute master of success â€” everything I touch flourishes!",
                "Greatness is not my destination â€” it is my starting point!",
                "I achieve the impossible regularly because I believe in myself completely!",
                "Success chases me because I am destined for extraordinary things!",
                "I am a phenomenon â€” my success story is rewriting what is possible!"
            )
        ),
        "Peace" to mapOf(
            1 to listOf(
                "In this difficult moment, I breathe and allow peace to find me.",
                "I am allowed to feel this â€” peace will return when it's ready.",
                "I release what I cannot control and find stillness in surrender.",
                "Even in the storm, there is a quiet place within me.",
                "I breathe out tension and breathe in whatever peace I can find."
            ),
            2 to listOf(
                "I am choosing peace over worry, one breath at a time.",
                "I release the need to control everything and trust the flow.",
                "Calm is available to me always â€” I reach for it now.",
                "I am creating more peace in my life with each gentle choice.",
                "My inner world is becoming quieter and more beautiful each day."
            ),
            3 to listOf(
                "Peace is my natural state and I return to it effortlessly.",
                "My mind is clear, my heart is calm, and my spirit is at rest.",
                "I am an oasis of serenity in a busy world.",
                "I choose peace in every interaction and every breath.",
                "Tranquility lives within me and radiates outward to all I meet."
            ),
            4 to listOf(
                "I carry a profound, unshakeable peace that inspires others.",
                "My stillness is a gift I share with everyone around me.",
                "I am deeply rooted in peace â€” nothing can disturb my center.",
                "Serenity is the foundation from which all my greatness grows.",
                "I am a living, breathing demonstration of what inner peace looks like."
            ),
            5 to listOf(
                "I am pure, radiant, absolute peace â€” nothing touches my core!",
                "My serenity is a superpower that transcends every challenge!",
                "I am the eye of every storm â€” completely still and completely powerful!",
                "Unshakeable, unbreakable, infinite peace is who I AM!",
                "I am a force of celestial stillness â€” a sanctuary for all who know me!"
            )
        ),
        "Gratitude" to mapOf(
            1 to listOf(
                "Even now, I can find one tiny thing to be grateful for.",
                "I am grateful for this breath, even in the midst of difficulty.",
                "Gratitude finds me even in the darkest moments.",
                "I choose to notice the small good things that exist right now.",
                "My heart opens a little to receive whatever blessings are here."
            ),
            2 to listOf(
                "I notice the quiet gifts that surround me each day.",
                "Gratitude is growing in me and transforming my perspective.",
                "I am thankful for the lessons hidden in my challenges.",
                "My life is full of quiet miracles I am beginning to appreciate.",
                "I choose gratitude and it opens doors I hadn't noticed before."
            ),
            3 to listOf(
                "My life overflows with things worthy of deep, heartfelt gratitude.",
                "I live in a state of genuine appreciation for all I have.",
                "Gratitude is my daily practice and it transforms everything.",
                "I see the extraordinary gifts hidden in ordinary moments.",
                "The universe has blessed me generously and I receive with thanks."
            ),
            4 to listOf(
                "I am profoundly grateful for the magnificent life I am living.",
                "My gratitude is infectious and multiplies the good in my world.",
                "I wake each morning overflowing with deep, genuine thanksgiving.",
                "The more I appreciate my life, the more beautiful it becomes.",
                "Gratitude is the lens through which I see only abundance."
            ),
            5 to listOf(
                "I am explosively, overwhelmingly grateful for this extraordinary life!",
                "My gratitude is a force that multiplies miracles exponentially!",
                "I overflow with thanksgiving for the breathtaking gift of existence!",
                "Everything in my life is a miracle and I celebrate it fully!",
                "I am the most grateful person alive â€” and the universe responds!"
            )
        ),
        "Self-Love" to mapOf(
            1 to listOf(
                "Even when self-love feels hard, I choose not to abandon myself.",
                "I am worthy of my own compassion today, exactly as I am.",
                "I speak to myself with the kindness I would offer a dear friend.",
                "I do not need to earn the right to love myself.",
                "I choose myself today, even if it's just by being a little kinder."
            ),
            2 to listOf(
                "I am learning to love myself more fully with each passing day.",
                "I see my beauty â€” inside and out â€” and I honor it.",
                "My needs matter and I am worth showing up for.",
                "I am committed to treating myself with genuine care and respect.",
                "Self-love is a practice and I am getting better at it every day."
            ),
            3 to listOf(
                "I love and accept myself completely, unconditionally, and without reservation.",
                "I am my own greatest champion and most devoted supporter.",
                "I choose myself first â€” my wellbeing is my highest priority.",
                "Every part of me is worthy of love, including the messy parts.",
                "I am enough, I have always been enough, I will always be enough."
            ),
            4 to listOf(
                "I am deeply devoted to myself and my extraordinary potential.",
                "My relationship with myself is the most important love story I'll ever tell.",
                "I celebrate who I am â€” every strength, every quirk, every gift.",
                "I love myself so fully that others can feel it when they're near me.",
                "I am in a committed, thriving, beautiful love relationship with myself."
            ),
            5 to listOf(
                "I am absolutely obsessed with the magnificent person I am becoming!",
                "My self-love is so powerful it reshapes the world around me!",
                "I am the greatest love of my own life â€” completely devoted to myself!",
                "I honor, celebrate, and worship my own extraordinary existence!",
                "My self-love is revolutionary and it radiates into every corner of my life!"
            )
        ),
        "Abundance" to mapOf(
            1 to listOf(
                "Even now, abundance is working its way toward me.",
                "I release scarcity thinking and open to whatever goodness is available.",
                "I trust that more is coming, even when I cannot see it yet.",
                "I am worthy of abundance â€” in all its forms, in all its timing.",
                "I breathe in possibility and let go of fear around what I don't yet have."
            ),
            2 to listOf(
                "I am opening my mind and heart to the abundance that surrounds me.",
                "Opportunities and resources are finding their way to me now.",
                "I release limiting beliefs about money, success, and what I deserve.",
                "Abundance flows when I align my energy with gratitude and openness.",
                "I am worthy of wealth, success, and infinite good â€” and I claim it."
            ),
            3 to listOf(
                "I am a powerful magnet for wealth, opportunity, and unlimited abundance.",
                "Money flows to me freely, frequently, and in increasing quantities.",
                "I am open to receiving abundance in expected and unexpected ways.",
                "The universe generously provides everything I need to thrive.",
                "Abundance is my birthright and I claim it fully and gratefully."
            ),
            4 to listOf(
                "Wealth and success flow to me effortlessly and naturally.",
                "I operate from a mindset of complete, expansive, joyful abundance.",
                "My prosperity blesses not only me but everyone in my sphere.",
                "I attract financial freedom, beautiful experiences, and limitless opportunity.",
                "Abundance recognizes me as its natural home and pours in endlessly."
            ),
            5 to listOf(
                "I am a wealth-generating, abundance-attracting miracle of prosperity!",
                "Money loves me, opportunities seek me, and the universe conspires for me!",
                "I am overflowing with more wealth, joy, and abundance than I can imagine!",
                "Everything I touch multiplies â€” I am a limitless force of prosperity!",
                "I am the embodiment of total, overwhelming, legendary abundance!"
            )
        )
    )

    private val fallbackTemplates = mapOf(
        1 to "Even in difficulty, I trust that good things are finding their way to me.",
        2 to "I am growing stronger and more aligned with my true self each day.",
        3 to "I am in perfect harmony with the life I am creating for myself.",
        4 to "I am powerfully aligned with my highest purpose and greatest potential.",
        5 to "I am an unstoppable, magnificent, extraordinary force of nature!"
    )

    /**
     * Generate a personalized affirmation based on goal category and mood score (1-5).
     */
    fun generate(goal: String, moodScore: Int): String {
        val clampedMood = moodScore.coerceIn(1, 5)
        val categoryTemplates = templates[goal]
        return if (categoryTemplates != null) {
            val moodTemplates = categoryTemplates[clampedMood] ?: categoryTemplates[3]!!
            moodTemplates.random()
        } else {
            fallbackTemplates[clampedMood] ?: "I am exactly where I need to be, growing beautifully."
        }
    }

    val availableGoals = listOf(
        "Confidence", "Health", "Love", "Success", "Peace",
        "Gratitude", "Self-Love", "Abundance"
    )

    /**
     * CBT Reframe / Bridging Affirmation generator.
     * Takes an overly positive affirmation and makes it more accessible for someone struggling to believe it.
     */
    fun reframe(originalText: String): String {
        val lower = originalText.lowercase()
        val textWithoutPunctuation = lower.replace(Regex("[.!?,]"), "")
        
        val bridges = listOf(
            "I am open to the possibility that",
            "I am learning to believe that",
            "Even when my mind doubts it, I am practicing the thought that",
            "It might be possible that",
            "I am choosing to focus on the idea that"
        )
        
        val core = if (lower.startsWith("i am ")) {
            textWithoutPunctuation.replaceFirst("i am ", "")
        } else if (lower.startsWith("i ")) {
            textWithoutPunctuation.replaceFirst("i ", "")
        } else if (lower.startsWith("my ")) {
            textWithoutPunctuation
        } else {
            textWithoutPunctuation
        }
        
        val bridge = bridges.random()
        return "$bridge $core."
    }
}
