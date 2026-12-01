package com.example.data.local

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val subLabel: String,
    val score: Long,
    val isPlayer: Boolean = false
)

data class CareerRankInfo(
    val level: Int,
    val title: String,
    val minExp: Int,
    val nextExp: Int,
    val passiveBonusPercent: Int
)

object SeedData {

    val careerRanks = listOf(
        CareerRankInfo(1, "Indie Garasi", 0, 250, 0),
        CareerRankInfo(2, "Agensi Rintisan", 250, 700, 10),
        CareerRankInfo(3, "Studio Populer", 700, 1500, 25),
        CareerRankInfo(4, "Korporasi Idola", 1500, 3000, 45),
        CareerRankInfo(5, "Legenda VTuber Global", 3000, 6000, 75)
    )

    fun careerRankFor(exp: Int): CareerRankInfo {
        return careerRanks.lastOrNull { exp >= it.minExp } ?: careerRanks.first()
    }

    fun initialTalents(): List<TalentEntity> = listOf(
        TalentEntity(
            id = "talent_kiana",
            name = "Kiana Lumina",
            title = "Cyber Idol Neon",
            rarity = "SR",
            archetype = "Penyanyi & Interaksi",
            bio = "VTuber ceria dari distrik cyber yang hobi bernyanyi pop-synth sambil menyapa penggemar di chat larut malam.",
            voiceStat = 78,
            gamingStat = 64,
            charismaStat = 84,
            varietyStat = 72,
            stamina = 92,
            maxStamina = 100,
            mood = 88,
            subscribers = 12400L,
            peakCcv = 920,
            totalRevenue = 4200L,
            level = 3,
            exp = 40,
            dupes = 0,
            isUnlocked = true,
            accentHex = 0xFF00E5FF,
            portraitKey = "kiana",
            trendHistoryCsv = "6500,7900,9100,10400,11500,12400"
        ),
        TalentEntity(
            id = "talent_sora",
            name = "Sora Ryusei",
            title = "Vokalis Bintang Malam",
            rarity = "SR",
            archetype = "Musik & Akustik",
            bio = "Vokalis karismatik dengan suara hangat yang sering menggelar konser mini virtual dan sesi cerita santai.",
            voiceStat = 85,
            gamingStat = 58,
            charismaStat = 80,
            varietyStat = 66,
            stamina = 88,
            maxStamina = 100,
            mood = 84,
            subscribers = 9800L,
            peakCcv = 760,
            totalRevenue = 3100L,
            level = 2,
            exp = 65,
            dupes = 0,
            isUnlocked = true,
            accentHex = 0xFF9D6BFF,
            portraitKey = "sora",
            trendHistoryCsv = "4200,5300,6800,7700,8900,9800"
        ),
        TalentEntity(
            id = "talent_mika",
            name = "Mika Nekohime",
            title = "Gamer Kucing Hiperaktif",
            rarity = "R",
            archetype = "FPS & Speedrun",
            bio = "Kucing virtual penuh energi yang suka teriak panik saat bermain game horor dan kompetitif.",
            voiceStat = 54,
            gamingStat = 82,
            charismaStat = 71,
            varietyStat = 76,
            stamina = 100,
            maxStamina = 100,
            mood = 90,
            subscribers = 4500L,
            peakCcv = 410,
            totalRevenue = 1200L,
            level = 1,
            exp = 0,
            dupes = 0,
            isUnlocked = false,
            accentHex = 0xFF60A5FA,
            portraitKey = "mika",
            trendHistoryCsv = "1200,1900,2600,3200,3900,4500"
        ),
        TalentEntity(
            id = "talent_riko",
            name = "Riko Cyberbeat",
            title = "DJ Remix Retro",
            rarity = "R",
            archetype = "DJ & Musik Elektronik",
            bio = "Produser beat lofi dan eurobeat yang mengubah setiap livestream menjadi pesta dansa virtual.",
            voiceStat = 70,
            gamingStat = 61,
            charismaStat = 68,
            varietyStat = 79,
            stamina = 100,
            maxStamina = 100,
            mood = 85,
            subscribers = 3900L,
            peakCcv = 350,
            totalRevenue = 950L,
            level = 1,
            exp = 0,
            dupes = 0,
            isUnlocked = false,
            accentHex = 0xFF34D399,
            portraitKey = "riko",
            trendHistoryCsv = "1000,1500,2200,2800,3400,3900"
        ),
        TalentEntity(
            id = "talent_yuna",
            name = "Yuna Hoshikage",
            title = "Komedian & Talkshow",
            rarity = "SR",
            archetype = "Variety & Reaksi",
            bio = "Ratu obrolan spontan dengan tawa menular dan segmen ulasan meme yang selalu viral.",
            voiceStat = 74,
            gamingStat = 70,
            charismaStat = 86,
            varietyStat = 89,
            stamina = 100,
            maxStamina = 100,
            mood = 92,
            subscribers = 14200L,
            peakCcv = 1150,
            totalRevenue = 5100L,
            level = 1,
            exp = 0,
            dupes = 0,
            isUnlocked = false,
            accentHex = 0xFFC084FC,
            portraitKey = "yuna",
            trendHistoryCsv = "7200,8800,10100,11800,13000,14200"
        ),
        TalentEntity(
            id = "talent_aoi",
            name = "Aoi Velvet",
            title = "Diva Orkestra Digital",
            rarity = "SSR",
            archetype = "Konser & Operatik",
            bio = "Diva elegan dengan jangkauan vokal empat oktaf dan panggung holografis memukau.",
            voiceStat = 96,
            gamingStat = 66,
            charismaStat = 92,
            varietyStat = 81,
            stamina = 100,
            maxStamina = 100,
            mood = 95,
            subscribers = 28000L,
            peakCcv = 2400,
            totalRevenue = 11500L,
            level = 1,
            exp = 0,
            dupes = 0,
            isUnlocked = false,
            accentHex = 0xFFFBBF24,
            portraitKey = "aoi",
            trendHistoryCsv = "14000,17500,20200,23100,25600,28000"
        ),
        TalentEntity(
            id = "talent_kuroha",
            name = "Kuroha Eclipse",
            title = "Pro Gamer Bayangan",
            rarity = "SSR",
            archetype = "Esports & Strategi",
            bio = "Mantan juara turnamen rahasia yang menaklukkan game tersulit dengan komentar tajam dan lucu.",
            voiceStat = 76,
            gamingStat = 98,
            charismaStat = 88,
            varietyStat = 84,
            stamina = 100,
            maxStamina = 100,
            mood = 90,
            subscribers = 31500L,
            peakCcv = 2850,
            totalRevenue = 13200L,
            level = 1,
            exp = 0,
            dupes = 0,
            isUnlocked = false,
            accentHex = 0xFFFB7185,
            portraitKey = "kuroha",
            trendHistoryCsv = "15500,19000,22400,26000,28900,31500"
        ),
        TalentEntity(
            id = "talent_celeste",
            name = "Celeste Astral",
            title = "Bintang Utama Galaksi",
            rarity = "UR",
            archetype = "All-Rounder Superstar",
            bio = "Idol virtual legendaris edisi Musim Dingin yang mampu menjual habis konser stadion virtual dalam 3 menit.",
            voiceStat = 99,
            gamingStat = 94,
            charismaStat = 99,
            varietyStat = 96,
            stamina = 100,
            maxStamina = 100,
            mood = 98,
            subscribers = 55000L,
            peakCcv = 5400,
            totalRevenue = 25000L,
            level = 1,
            exp = 0,
            dupes = 0,
            isUnlocked = false,
            accentHex = 0xFFFF40A8,
            portraitKey = "celeste",
            trendHistoryCsv = "28000,34000,40500,46000,50800,55000"
        )
    )

    fun initialSchedules(): List<ScheduleTaskEntity> = listOf(
        ScheduleTaskEntity(
            id = "slot_pagi",
            talentId = "talent_kiana",
            slotLabel = "Pagi",
            activityType = "Latihan Vokal",
            title = "Pemanasan Vokal & Koreo",
            durationSeconds = 20,
            remainingSeconds = 20,
            rewardCoins = 900L,
            rewardSubs = 320L,
            rewardExp = 45,
            staminaCost = 12,
            isActive = false,
            isCompleted = false
        ),
        ScheduleTaskEntity(
            id = "slot_siang",
            talentId = "talent_sora",
            slotLabel = "Siang",
            activityType = "Live Gaming",
            title = "Turnamen Santai Bareng Fans",
            durationSeconds = 25,
            remainingSeconds = 25,
            rewardCoins = 1400L,
            rewardSubs = 540L,
            rewardExp = 65,
            staminaCost = 18,
            isActive = false,
            isCompleted = false
        ),
        ScheduleTaskEntity(
            id = "slot_sore",
            talentId = "talent_kiana",
            slotLabel = "Sore",
            activityType = "Karaoke Cover",
            title = "Sesi Karaoke Lagu Pop Hits",
            durationSeconds = 30,
            remainingSeconds = 30,
            rewardCoins = 1950L,
            rewardSubs = 780L,
            rewardExp = 80,
            staminaCost = 22,
            isActive = false,
            isCompleted = false
        ),
        ScheduleTaskEntity(
            id = "slot_malam",
            talentId = "talent_sora",
            slotLabel = "Malam",
            activityType = "Free Talk & Superchat",
            title = "Bincang Malam & Baca Surat Fans",
            durationSeconds = 22,
            remainingSeconds = 22,
            rewardCoins = 1650L,
            rewardSubs = 620L,
            rewardExp = 70,
            staminaCost = 14,
            isActive = false,
            isCompleted = false
        )
    )

    fun initialBrandCollabs(): List<BrandCollabEntity> = listOf(
        BrandCollabEntity(
            id = "collab_neobrew",
            brandName = "Kopi NeoBrew",
            productTitle = "Kopi Susu Gula Aren Edisi VTuber",
            category = "Kuliner & Minuman",
            description = "Kampanye review rasa kopi kekinian lengkap dengan kemasan stiker karakter talent.",
            minSubsRequired = 5000L,
            durationSeconds = 30,
            remainingSeconds = 30,
            rewardCoins = 4200L,
            rewardGems = 120,
            rewardSubs = 1100L,
            status = "AVAILABLE",
            assignedTalentId = null
        ),
        BrandCollabEntity(
            id = "collab_hyperklik",
            brandName = "HyperKlik Gear",
            productTitle = "Keyboard Mekanik RGB Custom Keycaps",
            category = "Periferal Gaming",
            description = "Unboxing dan uji ketik langsung saat livestream untuk mempromosikan keycap edisi terbatas.",
            minSubsRequired = 10000L,
            durationSeconds = 40,
            remainingSeconds = 40,
            rewardCoins = 6800L,
            rewardGems = 180,
            rewardSubs = 1850L,
            status = "AVAILABLE",
            assignedTalentId = null
        ),
        BrandCollabEntity(
            id = "collab_voltfizz",
            brandName = "VoltFizz Energy",
            productTitle = "Minuman Energi Neon Berry",
            category = "Minuman Energi",
            description = "Sponsor utama maraton gaming akhir pekan dengan target jutaan tayangan klip viral.",
            minSubsRequired = 18000L,
            durationSeconds = 45,
            remainingSeconds = 45,
            rewardCoins = 9500L,
            rewardGems = 240,
            rewardSubs = 2600L,
            status = "AVAILABLE",
            assignedTalentId = null
        ),
        BrandCollabEntity(
            id = "collab_luminaglow",
            brandName = "LuminaGlow",
            productTitle = "Skincare Serum Cahaya Bintang",
            category = "Kecantikan & Gaya Hidup",
            description = "Kolaborasi eksklusif produk perawatan wajah dengan filter AR spesial di konser mini.",
            minSubsRequired = 25000L,
            durationSeconds = 50,
            remainingSeconds = 50,
            rewardCoins = 14000L,
            rewardGems = 320,
            rewardSubs = 3900L,
            status = "AVAILABLE",
            assignedTalentId = null
        ),
        BrandCollabEntity(
            id = "collab_pedasx",
            brandName = "Mie PedasX",
            productTitle = "Tantangan Mie Ekstra Pedas Level 10",
            category = "Makanan Cepat Saji",
            description = "Konten tantangan mukbang paling ramai ditonton yang mendongkrak popularitas lintas platform.",
            minSubsRequired = 35000L,
            durationSeconds = 55,
            remainingSeconds = 55,
            rewardCoins = 19500L,
            rewardGems = 420,
            rewardSubs = 5400L,
            status = "AVAILABLE",
            assignedTalentId = null
        ),
        BrandCollabEntity(
            id = "collab_audiopulse",
            brandName = "AudioPulse Studio",
            productTitle = "Headset Studio Flagship X9",
            category = "Audio & Musik",
            description = "Endorsement perangkat audio kelas profesional dengan lagu jingle resmi karya agensi.",
            minSubsRequired = 50000L,
            durationSeconds = 60,
            remainingSeconds = 60,
            rewardCoins = 28000L,
            rewardGems = 600,
            rewardSubs = 8200L,
            status = "AVAILABLE",
            assignedTalentId = null
        )
    )

    fun initialCrewMembers(): List<CrewMemberEntity> = listOf(
        CrewMemberEntity(
            id = "crew_raka",
            name = "Raka Pratama",
            role = "Ahli Strategi Konten",
            specialty = "+15% Subs Livestream",
            powerScore = 88,
            morale = 92,
            allocatedResource = "Paket Promo",
            badgeTag = "STRATEGIST"
        ),
        CrewMemberEntity(
            id = "crew_nadia",
            name = "Nadia Kusuma",
            role = "Editor Klip Viral",
            specialty = "+20% Pendapatan Iklan",
            powerScore = 84,
            morale = 88,
            allocatedResource = "Kit Editing",
            badgeTag = "EDITOR"
        ),
        CrewMemberEntity(
            id = "crew_dimas",
            name = "Dimas Wijaya",
            role = "Kapten Hype & Komunitas",
            specialty = "+18% Superchat Fans",
            powerScore = 91,
            morale = 95,
            allocatedResource = "Dana Event",
            badgeTag = "HYPE"
        ),
        CrewMemberEntity(
            id = "crew_sinta",
            name = "Sinta Lestari",
            role = "Teknisi Audio & MoCap",
            specialty = "-20% Konsumsi Stamina",
            powerScore = 86,
            morale = 90,
            allocatedResource = "Stamina Booster",
            badgeTag = "AUDIO"
        )
    )

    fun initialAchievements(): List<AchievementEntity> = listOf(
        AchievementEntity(
            id = "ach_first_stream",
            title = "Siaran Perdana Sukses",
            description = "Selesaikan total 5 sesi live atau jadwal kegiatan talent.",
            category = "Karier",
            progress = 3,
            target = 5,
            rewardGems = 200,
            isClaimed = false
        ),
        AchievementEntity(
            id = "ach_gacha_scout",
            title = "Pencari Bakat Handal",
            description = "Lakukan 10 kali audisi gacha untuk merekrut talent baru.",
            category = "Koleksi",
            progress = 0,
            target = 10,
            rewardGems = 350,
            isClaimed = false
        ),
        AchievementEntity(
            id = "ach_subs_50k",
            title = "Agensi Viral 50K",
            description = "Capai total 50.000 subscriber gabungan di seluruh talent.",
            category = "Popularitas",
            progress = 22200,
            target = 50000,
            rewardGems = 500,
            isClaimed = false
        ),
        AchievementEntity(
            id = "ach_collab_master",
            title = "Mitra Merek Ternama",
            description = "Selesaikan 2 kontrak kolaborasi produk ternama.",
            category = "Ekonomi",
            progress = 0,
            target = 2,
            rewardGems = 400,
            isClaimed = false
        ),
        AchievementEntity(
            id = "ach_crew_teamwork",
            title = "Solidaritas Kru AstraNova",
            description = "Selesaikan tantangan mingguan kru sebanyak 1 kali.",
            category = "Kru",
            progress = 0,
            target = 1,
            rewardGems = 450,
            isClaimed = false
        )
    )

    fun initialCollectionItems(): List<CollectionItemEntity> = listOf(
        CollectionItemEntity(
            id = "item_mic_starter",
            name = "Mikrofon Studio Kondenser V1",
            category = "Perangkat",
            rarity = "SR",
            description = "Peralatan audio pertama yang menjadi saksi berdirinya VStar Studio.",
            isUnlocked = true,
            unlockedAtDay = 1
        ),
        CollectionItemEntity(
            id = "item_plakat_10k",
            name = "Plakat Perak 10K Subscriber",
            category = "Trofi",
            rarity = "SR",
            description = "Penghargaan resmi komunitas atas pencapaian 10.000 penggemar setia.",
            isUnlocked = true,
            unlockedAtDay = 1
        ),
        CollectionItemEntity(
            id = "item_kostum_winter",
            name = "Kostum Bintang Musim Dingin",
            category = "Kostum",
            rarity = "SSR",
            description = "Busana panggung holografis dengan aksen kristal salju berkilau.",
            isUnlocked = false,
            unlockedAtDay = 0
        ),
        CollectionItemEntity(
            id = "item_merch_neobrew",
            name = "Gantungan Kunci NeoBrew Edisi Terbatas",
            category = "Merch",
            rarity = "SR",
            description = "Cenderamata kolaborasi spesial bersama Kopi NeoBrew.",
            isUnlocked = false,
            unlockedAtDay = 0
        ),
        CollectionItemEntity(
            id = "item_trofi_kru",
            name = "Piala Solidaritas Kru Emas",
            category = "Trofi",
            rarity = "SSR",
            description = "Diberikan kepada kru yang berhasil menuntaskan target mingguan.",
            isUnlocked = false,
            unlockedAtDay = 0
        ),
        CollectionItemEntity(
            id = "item_mahkota_ur",
            name = "Mahkota Astral UR",
            category = "Kostum",
            rarity = "UR",
            description = "Aksesori ikonik milik superstar puncak papan peringkat.",
            isUnlocked = false,
            unlockedAtDay = 0
        )
    )

    fun initialChatMessages(): List<ChatMessageEntity> = listOf(
        ChatMessageEntity(
            channel = "FAN_STREAM",
            talentId = "talent_kiana",
            senderName = "NekoLover99",
            senderBadge = "Member",
            message = "Kiana hari ini kostumnya keren banget! Semangat live-nya!",
            superchatAmount = 0L,
            timeLabel = "09:00",
            isFromPlayer = false
        ),
        ChatMessageEntity(
            channel = "FAN_STREAM",
            talentId = "talent_kiana",
            senderName = "StarlightID",
            senderBadge = "VIP",
            message = "Dukung terus VStar Studio! Tolong nyanyiin lagu cyber pop dong~",
            superchatAmount = 250L,
            timeLabel = "09:01",
            isFromPlayer = false
        ),
        ChatMessageEntity(
            channel = "GLOBAL_LOUNGE",
            talentId = "",
            senderName = "Produser Kenji",
            senderBadge = "Top 5",
            message = "Baru saja dapat Aoi Velvet SSR di pull ke-20! Gacha banner dingin lagi gacor nih.",
            superchatAmount = 0L,
            timeLabel = "08:55",
            isFromPlayer = false
        ),
        ChatMessageEntity(
            channel = "GLOBAL_LOUNGE",
            talentId = "",
            senderName = "MiraAgency",
            senderBadge = "Pro",
            message = "Tips cepat naik level karier: aktifkan mode 5x pas lagi jalanin kontrak Kopi NeoBrew!",
            superchatAmount = 0L,
            timeLabel = "08:58",
            isFromPlayer = false
        ),
        ChatMessageEntity(
            channel = "CREW_CHAT",
            talentId = "",
            senderName = "Raka Pratama",
            senderBadge = "Strategist",
            message = "Halo Bos! Alokasi promo sudah siap, tinggal selesaikan jadwal hari ini buat target kru.",
            superchatAmount = 0L,
            timeLabel = "08:50",
            isFromPlayer = false
        ),
        ChatMessageEntity(
            channel = "CREW_CHAT",
            talentId = "",
            senderName = "Dimas Wijaya",
            senderBadge = "Hype",
            message = "Tantangan mingguan kru butuh 8 aktivitas lagi, ayo kebut bareng!",
            superchatAmount = 0L,
            timeLabel = "08:59",
            isFromPlayer = false
        )
    )

    fun initialNotifications(): List<NotificationLogEntity> = listOf(
        NotificationLogEntity(
            title = "Event Musim Dingin Dimulai!",
            message = "Festival Bintang Musim Dingin 2026 hadir! Kumpulkan Token Event & raih Celeste Astral (UR).",
            category = "EVENT",
            timeLabel = "Hari 1 • 09:00",
            isRead = false
        ),
        NotificationLogEntity(
            title = "Tantangan Mingguan Kru Aktif",
            message = "Kru AstraNova menargetkan 8 jadwal/kolaborasi selesai minggu ini untuk hadiah 300 Star Gems.",
            category = "KRU",
            timeLabel = "Hari 1 • 09:00",
            isRead = false
        )
    )

    val simulatedRivalAgencies = listOf(
        Triple("HoloNusantara Corp", "14 Talent • Korporasi Idola", 185400L),
        Triple("NeonPulse Ent.", "11 Talent • Studio Populer", 142900L),
        Triple("AetherIdol Project", "9 Talent • Studio Populer", 98200L),
        Triple("SakuraWave Studio", "7 Talent • Agensi Rintisan", 64500L),
        Triple("PixelDream Agency", "5 Talent • Agensi Rintisan", 38100L),
        Triple("KopiBeat Creators", "3 Talent • Indie Garasi", 15800L)
    )

    val simulatedRivalCrews = listOf(
        Triple("Eclipse Vanguard", "Strategi: Monetisasi Maksimal • 24 Anggota", 420800L),
        Triple("Prism Starlight", "Strategi: Fokus Konten Kualitas • 22 Anggota", 315200L),
        Triple("CyberNeko Syndicate", "Strategi: Ekspansi Agresif • 19 Anggota", 248900L),
        Triple("Melody Forge", "Strategi: Fokus Konten Kualitas • 15 Anggota", 132400L),
        Triple("Garasi Idola ID", "Strategi: Ekspansi Agresif • 12 Anggota", 74600L)
    )
}
