package com.example.data

object SeedCatalog {
    const val BUILT_IN_TANPURA_URI = "android.resource://com.aistudio.namanmusic.kvrpzm/raw/sacred_tanpura_demo"

    val initialCategories: List<Pair<String, MusicCategory>> = listOf(
        "cat_kannada_devotional" to MusicCategory(
            name = "Kannada Devotional Songs",
            description = "Dasara padagalu, bhaktigeethe and classical Kannada compositions.",
            language = "Kannada", artworkKey = "temple", displayOrder = 1L,
        ),
        "cat_sanskrit_stotras" to MusicCategory(
            name = "Sanskrit Stotras",
            description = "Sacred hymns and rhythmic verses in classical Sanskrit.",
            language = "Sanskrit", artworkKey = "hero", displayOrder = 2L,
        ),
        "cat_hindi_bhajans" to MusicCategory(
            name = "Hindi Bhajans",
            description = "Soulful bhajans from Tulsidas, Mirabai, Surdas and Kabir.",
            language = "Hindi", artworkKey = "bhajan", displayOrder = 3L,
        ),
        "cat_telugu_devotional" to MusicCategory(
            name = "Telugu Devotional Songs",
            description = "Annamacharya keertanas and melodious Telugu stutis.",
            language = "Telugu", artworkKey = "temple", displayOrder = 4L,
        ),
        "cat_tamil_devotional" to MusicCategory(
            name = "Tamil Devotional Songs",
            description = "Thevaram, Thiruppavai and classical Tamil bhakti melodies.",
            language = "Tamil", artworkKey = "temple", displayOrder = 5L,
        ),
        "cat_english_spiritual" to MusicCategory(
            name = "English Spiritual Music",
            description = "Peaceful spiritual reflections and guided chanting in English.",
            language = "English", artworkKey = "mandala", displayOrder = 6L,
        ),
        "cat_suprabhatam" to MusicCategory(
            name = "Suprabhatam",
            description = "Auspicious dawn chants to awaken the day with grace.",
            language = "Sanskrit", artworkKey = "hero", displayOrder = 7L,
        ),
        "cat_vishnu_sahasranamam" to MusicCategory(
            name = "Vishnu Sahasranamam",
            description = "The thousand sacred names of Lord Maha Vishnu.",
            language = "Sanskrit", artworkKey = "temple", displayOrder = 8L,
        ),
        "cat_lalitha_sahasranamam" to MusicCategory(
            name = "Lalitha Sahasranamam",
            description = "Sacred hymn extolling the thousand names of Devi Lalitha.",
            language = "Sanskrit", artworkKey = "hero", displayOrder = 9L,
        ),
        "cat_shiva_stotras" to MusicCategory(
            name = "Shiva Stotras",
            description = "Rudrashtakam, Lingashtakam, Bilvashtakam and Tandava Stotram.",
            language = "Sanskrit", artworkKey = "mandala", displayOrder = 10L,
        ),
        "cat_hanuman_chalisa" to MusicCategory(
            name = "Hanuman Chalisa",
            description = "Devotional hymns dedicated to Lord Hanuman for strength and peace.",
            language = "Hindi", artworkKey = "hero", displayOrder = 11L,
        ),
        "cat_ganesh_bhajans" to MusicCategory(
            name = "Ganesh Bhajans",
            description = "Auspicious invocations and bhajans to Lord Vigneshwara.",
            language = "Multi-Language", artworkKey = "hero", displayOrder = 12L,
        ),
        "cat_devi_songs" to MusicCategory(
            name = "Devi Songs",
            description = "Hymns to Durga, Lakshmi, Saraswati and Chamundeshwari.",
            language = "Multi-Language", artworkKey = "mandala", displayOrder = 13L,
        ),
        "cat_krishna_bhajans" to MusicCategory(
            name = "Krishna Bhajans",
            description = "Enchanting melodies celebrating Sri Krishna and Vrindavan.",
            language = "Multi-Language", artworkKey = "bhajan", displayOrder = 14L,
        ),
        "cat_rama_bhajans" to MusicCategory(
            name = "Rama Bhajans",
            description = "Serene kirtans and bhajans in praise of Sri Rama.",
            language = "Multi-Language", artworkKey = "temple", displayOrder = 15L,
        ),
        "cat_aartis" to MusicCategory(
            name = "Aartis",
            description = "Traditional temple lamp offerings for morning and evening pooja.",
            language = "Multi-Language", artworkKey = "hero", displayOrder = 16L,
        ),
        "cat_vedic_chants" to MusicCategory(
            name = "Vedic Chants",
            description = "Traditional Suktas and Upanishadic peace invocations.",
            language = "Sanskrit", artworkKey = "mandala", displayOrder = 17L,
        ),
        "cat_mantras" to MusicCategory(
            name = "Mantras",
            description = "Sacred syllables and daily japa chants for clarity.",
            language = "Sanskrit", artworkKey = "mandala", displayOrder = 18L,
        ),
        "cat_meditation_music" to MusicCategory(
            name = "Meditation Music",
            description = "Calming tanpura drones and peaceful ambient ragas.",
            language = "Instrumental", artworkKey = "mandala", displayOrder = 19L,
        ),
        "cat_instrumental_devotional" to MusicCategory(
            name = "Instrumental Devotional Music",
            description = "Bansuri, veena, sitar and nadaswaram spiritual renderings.",
            language = "Instrumental", artworkKey = "bhajan", displayOrder = 20L,
        ),
        "cat_spiritual_discourses" to MusicCategory(
            name = "Spiritual Discourses",
            description = "Uplifting pravachanas and reflections from timeless scriptures.",
            language = "Multi-Language", artworkKey = "temple", displayOrder = 21L,
        ),
    )

    val initialSongs: List<Pair<String, Song>> = listOf(
        "song_sacred_tanpura" to Song(
            title = "Sacred Tanpura Shanti Drone",
            artist = "Naman Studio (Original Audio)",
            album = "Dhyana & Peace",
            categoryIds = listOf("cat_meditation_music", "cat_instrumental_devotional"),
            language = "Instrumental",
            description = "Built-in original royalty-free C–G–C tanpura drone generated specifically for peaceful meditation and verifying live audio streaming, seek, repeat, sleep timer, and background playback.",
            artworkKey = "mandala",
            audioUrl = BUILT_IN_TANPURA_URI,
            audioStoragePath = "res/raw/sacred_tanpura_demo.wav",
            durationSeconds = 12L,
            lyrics = """
                [00:00] ॐ शान्तिः शान्तिः शान्तिः
                [00:03] Sit gently, close your eyes, and breathe deeply.
                [00:06] Let the sacred Sa–Pa–Sa resonance calm the mind.
                [00:09] भक्ति • संगीत • शांति
            """.trimIndent(),
            releaseDate = "2026-01-01",
            playCount = 108L,
            isFeatured = true,
            isDailySong = true,
            isActive = true,
            isDemoPreview = false,
        ),
        "song_shanti_mantra_demo" to Song(
            title = "Om Shanti Peace Invocation (Preview)",
            artist = "Audio Upload Pending",
            album = "Vedic Peace Chants",
            categoryIds = listOf("cat_vedic_chants", "cat_mantras", "cat_sanskrit_stotras"),
            language = "Sanskrit",
            description = "Sample metadata entry showcasing synchronized Sanskrit Devanagari stotra lyrics. Admin can attach an MP3 file URL from the Admin Console.",
            artworkKey = "hero",
            audioUrl = "",
            durationSeconds = 0L,
            lyrics = """
                ॐ सर्वे भवन्तु सुखिनः
                सर्वे सन्तु निरामयाः।
                सर्वे भद्राणि पश्यन्तु
                मा कश्चिद्दुःखभाग्भवेत्॥
                ॐ शान्तिः शान्तिः शान्तिः॥

                Meaning: May all be happy, may all be free from illness,
                may all behold auspiciousness, may none suffer sorrow.
            """.trimIndent(),
            releaseDate = "2026-01-05",
            playCount = 54L,
            isFeatured = true,
            isDailySong = false,
            isActive = true,
            isDemoPreview = true,
        ),
        "song_kannada_dasa_demo" to Song(
            title = "Bhagyada Lakshmi Baramma (Lyrics Preview)",
            artist = "Traditional Dasara Composition",
            album = "Kannada Bhakti Classics",
            categoryIds = listOf("cat_kannada_devotional", "cat_devi_songs"),
            language = "Kannada",
            description = "Preview metadata with Kannada Unicode lyrics. No commercial audio included — upload licensed MP3 from Admin Console.",
            artworkKey = "temple",
            audioUrl = "",
            durationSeconds = 0L,
            lyrics = """
                ಭಾಗ್ಯದ ಲಕ್ಷ್ಮೀ ಬಾರಮ್ಮ
                ನಮ್ಮಮ್ಮ ನೀ ಸೌಭಾಗ್ಯದ ಲಕ್ಷ್ಮೀ ಬಾರಮ್ಮ ॥

                ಹೆಜ್ಜೆಯ ಮೇಲೆ ಹೆಜ್ಜೆಯನಿಕ್ಕುತ
                ಗೆಜ್ಜೆ ಕಾಲ್ಗಳ ಧ್ವನಿಯ ತೋರುತ
                ಸಜ್ಜನ ಸಾಧು ಪೂಜೆಯ ವೇಳೆಗೆ
                ಮಜ್ಜಿಗೆಯೊಳಗಿನ ಬೆಣ್ಣೆಯಂತೆ ॥
            """.trimIndent(),
            releaseDate = "2026-01-10",
            playCount = 42L,
            isFeatured = true,
            isDailySong = false,
            isActive = true,
            isDemoPreview = true,
        ),
        "song_hindi_hanuman_demo" to Song(
            title = "Shri Hanuman Chalisa (Lyrics Preview)",
            artist = "Goswami Tulsidas (Text Only)",
            album = "Bhajan Sangrah",
            categoryIds = listOf("cat_hanuman_chalisa", "cat_hindi_bhajans"),
            language = "Hindi",
            description = "Sample metadata showing Devanagari Hindi lyrics. Attach authorized audio in the Admin Console to enable streaming.",
            artworkKey = "hero",
            audioUrl = "",
            durationSeconds = 0L,
            lyrics = """
                श्रीगुरु चरन सरोज रज निज मनु मुकुरु सुधारि।
                बरनउँ रघुबर बिमल जसु जो दायकु फल चारि॥

                बुद्धिहीन तनु जानिके, सुमिरौं पवन-कुमार।
                बल बुधि बिद्या देहु मोहिं, हरहु कलेस बिकार॥
            """.trimIndent(),
            releaseDate = "2026-01-12",
            playCount = 76L,
            isFeatured = false,
            isDailySong = false,
            isActive = true,
            isDemoPreview = true,
        ),
        "song_telugu_stuti_demo" to Song(
            title = "Brahmamokkate (Lyrics Preview)",
            artist = "Saint Annamacharya (Text Only)",
            album = "Telugu Keertanas",
            categoryIds = listOf("cat_telugu_devotional", "cat_krishna_bhajans"),
            language = "Telugu",
            description = "Sample metadata showcasing Telugu Unicode rendering. Audio upload pending by administrator.",
            artworkKey = "bhajan",
            audioUrl = "",
            durationSeconds = 0L,
            lyrics = """
                బ్రహ్మమొక్కటే పరబ్రహ్మమొక్కటే
                పరబ్రహ్మమొక్కటే పరబ్రహ్మమొక్కటే ॥

                కందువగు హీనాధికము లిందు లేవు
                అందరికి శ్రీహరే అంతరాత్మ ॥
            """.trimIndent(),
            releaseDate = "2026-01-14",
            playCount = 29L,
            isFeatured = false,
            isDailySong = false,
            isActive = true,
            isDemoPreview = true,
        ),
        "song_tamil_bhakti_demo" to Song(
            title = "Thiruppavai Opening Verse (Lyrics Preview)",
            artist = "Andal (Text Only)",
            album = "Tamil Bhakti",
            categoryIds = listOf("cat_tamil_devotional", "cat_suprabhatam"),
            language = "Tamil",
            description = "Sample metadata showcasing Tamil Unicode rendering. Upload licensed audio in Admin Console.",
            artworkKey = "temple",
            audioUrl = "",
            durationSeconds = 0L,
            lyrics = """
                மார்கழித் திங்கள் மதிநிறைந்த நன்னாளால்
                நீராடப் போதுவீர் போதுமினோ நேரிழையீர்
                சீர்மல்கும் ஆய்ப்பாடிச் செல்வச் சிறுமீர்காள்
                கூர்வேல் கொடுந்தொழிலன் நந்தகோபன் குமரன்…
            """.trimIndent(),
            releaseDate = "2026-01-15",
            playCount = 24L,
            isFeatured = false,
            isDailySong = false,
            isActive = true,
            isDemoPreview = true,
        ),
    )

    val initialCollections: List<Pair<String, DevotionalCollection>> = listOf(
        "col_diwali_deepavali" to DevotionalCollection(
            title = "Diwali Sacred Lights",
            description = "Peaceful chants, Lakshmi invocations, and evening meditation drones for Deepavali.",
            type = CollectionType.FESTIVAL.name,
            festivalName = "Diwali",
            artworkKey = "hero",
            songIds = listOf("song_sacred_tanpura", "song_shanti_mantra_demo", "song_kannada_dasa_demo"),
            isPublished = true,
            displayOrder = 1L,
        ),
        "col_shivaratri" to DevotionalCollection(
            title = "Maha Shivaratri Vigil",
            description = "Meditative tanpura ambience and Vedic peace invocations for night-long devotion.",
            type = CollectionType.FESTIVAL.name,
            festivalName = "Shivaratri",
            artworkKey = "mandala",
            songIds = listOf("song_sacred_tanpura", "song_shanti_mantra_demo"),
            isPublished = true,
            displayOrder = 2L,
        ),
        "col_ganesh_chaturthi" to DevotionalCollection(
            title = "Ganesh Chaturthi Celebrations",
            description = "Curated auspicious hymns and stotras for Ganesha festival.",
            type = CollectionType.FESTIVAL.name,
            festivalName = "Ganesh Chaturthi",
            artworkKey = "temple",
            songIds = listOf("song_shanti_mantra_demo", "song_hindi_hanuman_demo"),
            isPublished = true,
            displayOrder = 3L,
        ),
        "col_navaratri" to DevotionalCollection(
            title = "Navaratri Devi Darshan",
            description = "Nine sacred nights celebrating Devi bhakti across Indian languages.",
            type = CollectionType.FESTIVAL.name,
            festivalName = "Navaratri",
            artworkKey = "hero",
            songIds = listOf("song_kannada_dasa_demo", "song_tamil_bhakti_demo"),
            isPublished = true,
            displayOrder = 4L,
        ),
        "col_krishna_janmashtami" to DevotionalCollection(
            title = "Krishna Janmashtami Melodies",
            description = "Peaceful bansuri mood, keertanas, and devotional lyrics.",
            type = CollectionType.FESTIVAL.name,
            festivalName = "Krishna Janmashtami",
            artworkKey = "bhajan",
            songIds = listOf("song_telugu_stuti_demo", "song_sacred_tanpura"),
            isPublished = true,
            displayOrder = 5L,
        ),
        "col_rama_navami" to DevotionalCollection(
            title = "Sri Rama Navami Bhajans",
            description = "Devotional tributes in praise of Maryada Purushottama Sri Rama.",
            type = CollectionType.FESTIVAL.name,
            festivalName = "Rama Navami",
            artworkKey = "temple",
            songIds = listOf("song_hindi_hanuman_demo", "song_shanti_mantra_demo"),
            isPublished = true,
            displayOrder = 6L,
        ),
        "col_ugadi" to DevotionalCollection(
            title = "Ugadi Auspicious Mornings",
            description = "Dawn prayers and Kannada & Telugu classics for the New Year.",
            type = CollectionType.FESTIVAL.name,
            festivalName = "Ugadi",
            artworkKey = "temple",
            songIds = listOf("song_kannada_dasa_demo", "song_telugu_stuti_demo"),
            isPublished = true,
            displayOrder = 7L,
        ),
    )

    val initialNotifications: List<Pair<String, NotificationItem>> = listOf(
        "notif_welcome_naman" to NotificationItem(
            title = "Welcome to Naman Music",
            message = "भक्ति • संगीत • शांति — Enjoy devotional chants, stotras, and playlists free forever with no subscription.",
            type = NotificationType.ANNOUNCEMENT.name,
            targetAudience = "ALL",
        ),
        "notif_festival_seed" to NotificationItem(
            title = "Festival Collections Added",
            message = "Explore curated Diwali, Navaratri, Shivaratri, Ganesh Chaturthi, Janmashtami, Rama Navami, and Ugadi collections.",
            type = NotificationType.FESTIVAL.name,
            targetAudience = "ALL",
        ),
    )
}
