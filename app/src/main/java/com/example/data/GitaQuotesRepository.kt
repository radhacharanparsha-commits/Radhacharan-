package com.example.data

import kotlin.math.abs

data class GitaQuote(
    val id: Int,
    val chapter: Int,
    val verse: Int,
    val sanskrit: String,
    val translation: String,
    val theme: String,
    val application: String
)

object GitaQuotesRepository {
    private val quotes = listOf(
        GitaQuote(
            id = 1,
            chapter = 2,
            verse = 47,
            sanskrit = "karmaṇy-evādhikāras te mā phaleṣhu kadāchana\nmā karma-phala-hetur bhūr mā te saṅgo ’stvakarmaṇi",
            translation = "You have a right to perform your prescribed actions, but you are not entitled to the fruits of your actions. Never consider yourself to be the cause of the results of your activities, and never be attached to not doing your duty.",
            theme = "Duty without Attachment (Karma Yoga)",
            application = "Focus strictly on the effort today. Let go of immediately counting YouTube views, checking subscriber rates, or worrying about test percentiles. In the gym, focus on executing your sets with perfect form. Actively perform your Sadhana; the results will manifest naturally in their own divine time."
        ),
        GitaQuote(
            id = 2,
            chapter = 2,
            verse = 48,
            sanskrit = "yoga-sthaḥ kuru karmāṇi saṅgaṁ tyaktvā dhanañjaya\nsiddhy-asiddhyoḥ samo bhūtvā samatvaṁ yoga uchyate",
            translation = "Be steadfast in yoga, O Arjun. Perform your duty and abandon all attachment to success or failure. Such evenness of mind is called Yoga.",
            theme = "Equanimity of Mind (Samatvam)",
            application = "Stay balanced whether your YouTube video goes viral or gets only a few views, and whether you solve all chemistry problems or get stuck. In gym training, some days are heavy and energized, while others feel sluggish. Perform with dedication, maintaining a cool, steady mind in all scenarios."
        ),
        GitaQuote(
            id = 3,
            chapter = 2,
            verse = 50,
            sanskrit = "buddhi-yukto jahātīha ubhe sukṛita-duṣhkṛite\ntasmād yogāya yujyasva yogaḥ karmasu kauśhalam",
            translation = "Endowed with equanimity, one sheds both good and evil deeds in this life. Therefore, strive for Yoga, which is the art of performing all work with skill.",
            theme = "Skill in Action (Karmasu Kaushalam)",
            application = "Yoga is perfect efficiency and craftsmanship in what you do. Strive to make your YouTube video editing as sharp and clean as possible. Solve maths, physics, & chemistry formulas with high accuracy. In the gym, make every single rep absolute poetry of motion."
        ),
        GitaQuote(
            id = 4,
            chapter = 6,
            verse = 5,
            sanskrit = "uddhared ātmanātmānaṁ nātmānam avasādayet\nātmaiva hyātmano bandhur ātmaiva ripur ātmanaḥ",
            translation = "Elevate yourself through your own mind, and do not degrade yourself. For the mind is the friend of the self, and the mind is the enemy of the self.",
            theme = "Mind Mastery",
            application = "Your mind is your ultimate training partner or your worst distraction. When laziness says 'skip the gym today' or procrastination lures you away from revising MPC chapters, conquer that whisper. Act as your own supreme guide and pull yourself upward."
        ),
        GitaQuote(
            id = 5,
            chapter = 6,
            verse = 6,
            sanskrit = "bandhur ātmātmanas tasya yenātmeivātmanā jitaḥ\nanātmanas tu śhatrutve vartetātmaiva śhatru-vat",
            translation = "For those who have conquered the mind, it is their best friend. But for those who have failed to do so, their mind remains their greatest enemy.",
            theme = "Conquering the Ego",
            application = "By disciplining your attention, your mind becomes a loyal friend that makes studying MPC effortless and gym routines consistent. If left wild, it gets distracted and becomes an adversary. Tame it step by step with daily habit tracking."
        ),
        GitaQuote(
            id = 6,
            chapter = 18,
            verse = 46,
            sanskrit = "yataḥ pravṛittir bhūtānāṁ yena sarvam idaṁ tatam\nsva-karmaṇā tam abhyarchya siddhiṁ vindati mānavaḥ",
            translation = "By performing one’s natural duty, through which all beings have emerged and by which the entire universe is pervaded, a human achieves perfection.",
            theme = "Duty as Worship",
            application = "Your workout, your YouTube videos, and your MPC textbooks are not separate from spiritual growth. Treat them as a sacred offering (Seva) to Sri Krishna. When you study chemistry or edit a video script in this attitude, your action becomes divine worship."
        ),
        GitaQuote(
            id = 7,
            chapter = 2,
            verse = 14,
            sanskrit = "mātrā-sparśhās tu kaunteya śhītoṣhṇa-sukha-duḥkha-dāḥ\nāgamāpāyino ’nityās tans-titikṣhasva bhārata",
            translation = "O son of Kunti, the contact between the senses and their objects gives rise to fleeting perceptions of heat and cold, pleasure and pain. They are temporary and come and go. Learn to tolerate them without being disturbed.",
            theme = "Tolerating Duality",
            application = "The burn in your muscles during a heavy squat or the mental fatigue of memorizing chemical reactions are only passing sensations. They are temporary states. Cultivate the spirit of endurance (titiksha) to break through plateaus."
        ),
        GitaQuote(
            id = 8,
            chapter = 3,
            verse = 19,
            sanskrit = "tasmād asaktaḥ satataṁ kāryaṁ karma samāchara\nasakto hyācharan karma param āpnoti pūruṣhaḥ",
            translation = "Therefore, without attachment to the fruits of activities, one should act as a matter of duty, for by working without attachment one attains the Supreme.",
            theme = "Selfless Dedication (Nishkama Karma)",
            application = "Do the work because it must of duty be done. Make a video because you love sharing your journey. Lift weights to respect your body's potential. Study mathematics to expand your intellect. When detached from pride, your productivity will double."
        ),
        GitaQuote(
            id = 9,
            chapter = 6,
            verse = 17,
            sanskrit = "yugtāhāra-vihārasya yukta-cheṣhṭasya karmasu\nyukta-svapnāvabodhasya yogo bhavati duḥkha-hā",
            translation = "Yoga becomes the destroyer of sorrow for those who are moderate in eating and recreation, regulated in work, and balanced in sleep and wakefulness.",
            theme = "Moderation and Balance",
            application = "Balance is essential! Clean nutrition for the gym, focused sleeping schedules for your brain to synthesize MPC concepts, and proper relaxation to avoid YouTube burnouts. A disciplined lifestyle forms the base of high achievements."
        ),
        GitaQuote(
            id = 10,
            chapter = 18,
            verse = 78,
            sanskrit = "yatra yogeśhvaraḥ kṛiṣhṇo yatra pārtho dhanur-dharaḥ\ntatra śhrīr vijayo bhūtir dhruvā nītir matir mama",
            translation = "Wherever there is Shree Krishna, the Lord of Yoga, and wherever there is Arjun, the supreme archer, there will also be prosperity, victory, extraordinary power, and morality. This is my firm opinion.",
            theme = "Devotion & Action Combined",
            application = "In your daily life, let Sri Krishna handle the spiritual steering (Yogeshvar) and you handle the effort (Arjuna, carrying the bow of determination). When you work hard in study, gym, and creation while seeking shelter in spiritual intelligence, victory and outstanding success are guaranteed."
        ),
        GitaQuote(
            id = 11,
            chapter = 9,
            verse = 22,
            sanskrit = "ananyāśh chintayanto māṁ ye janāḥ paryupāsate\nteṣhāṁ nityābhiyuktānāṁ yoga-kṣhemaṁ vahāmyaham",
            translation = "But those who always worship Me with exclusive devotion, meditating on My transcendental form—to them I carry what they lack, and I preserve what they have.",
            theme = "Divine Protection",
            application = "Cast off anxiety about the future. When you align your goals with pure devotion, and pray for strength, Lord Krishna clears away the clouds of self-doubt. He provides you with the focus, clarity, and energy needed to master your daily tasks."
        ),
        GitaQuote(
            id = 12,
            chapter = 3,
            verse = 30,
            sanskrit = "mayi sarvāṇi karmāṇi sannyasyādhyātma-chetasā\nnirāśhīr nirmamo bhūtvā yudhyasva vigata-jvaraḥ",
            translation = "Dedicating all your actions to Me, with your mind focused on the Divine, free from desire and possessiveness, fight without any mental grief.",
            theme = "Fight Without Grief",
            application = "When facing tough exam preparations or creative blocks, offer all challenges to Krishna. Leave anxiety in His hands, free your head of fear, and put up a glorious fight in your study room and your workouts!"
        )
    )

    fun getQuoteForDate(dateString: String): GitaQuote {
        val hash = abs(dateString.hashCode())
        val index = hash % quotes.size
        return quotes[index]
    }

    fun getAllQuotes(): List<GitaQuote> = quotes
}
