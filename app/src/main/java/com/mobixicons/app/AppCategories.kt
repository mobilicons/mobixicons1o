package com.mobixicons.app

enum class AppCategory(val title: String) {
    SOCIAL("شبکه‌های اجتماعی"),
    COMMUNICATION("ارتباطات"),
    PHOTO_VIDEO("عکس و فیلم"),
    MUSIC("موسیقی"),
    GAMES("بازی‌ها"),
    SHOPPING("خرید و فروش"),
    FINANCE("مالی و بانکی"),
    TOOLS("ابزارها"),
    OTHER("سایر برنامه‌ها")
}

object AppCategories {

    fun detect(app: InstalledApp): AppCategory {
        val value = (
            app.name + " " + app.packageName
        ).lowercase()

        return when {
            listOf(
                "instagram", "telegram", "whatsapp",
                "facebook", "tiktok", "twitter",
                "snapchat", "social"
            ).any { value.contains(it) } ->
                AppCategory.SOCIAL

            listOf(
                "phone", "dialer", "contact",
                "message", "messaging", "sms"
            ).any { value.contains(it) } ->
                AppCategory.COMMUNICATION

            listOf(
                "camera", "gallery", "photo",
                "video", "editor", "picsart"
            ).any { value.contains(it) } ->
                AppCategory.PHOTO_VIDEO

            listOf(
                "music", "spotify", "sound",
                "player", "audio"
            ).any { value.contains(it) } ->
                AppCategory.MUSIC

            listOf(
                "game", "games", "pubg",
                "freefire", "minecraft"
            ).any { value.contains(it) } ->
                AppCategory.GAMES

            listOf(
                "shop", "store", "market",
                "amazon", "digikala"
            ).any { value.contains(it) } ->
                AppCategory.SHOPPING

            listOf(
                "bank", "payment", "wallet",
                "finance", "credit"
            ).any { value.contains(it) } ->
                AppCategory.FINANCE

            listOf(
                "calculator", "calendar",
                "clock", "settings", "file",
                "browser", "weather"
            ).any { value.contains(it) } ->
                AppCategory.TOOLS

            else -> AppCategory.OTHER
        }
    }

    fun all(): List<AppCategory> = AppCategory.entries.toList()
}
