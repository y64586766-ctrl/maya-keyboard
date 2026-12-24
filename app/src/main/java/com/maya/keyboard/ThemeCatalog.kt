package com.maya.keyboard

import android.graphics.Color

data class KeyboardTheme(
    val id: String,
    val name: String,
    val category: String,
    val icon: String,
    val background: Int,
    val key: Int,
    val accent: Int,
    val text: Int = Color.WHITE,
    val wallpaperRes: Int? = null
)

object ThemeCatalog {
    val all: List<KeyboardTheme> by lazy { buildThemes() }

    private fun t(id: String, name: String, category: String, icon: String,
                  bg: String, key: String, accent: String, wallpaperRes: Int? = null): KeyboardTheme =
        KeyboardTheme(id, name, category, icon, Color.parseColor(bg), Color.parseColor(key), Color.parseColor(accent), Color.WHITE, wallpaperRes)

    private fun buildThemes(): List<KeyboardTheme> {
        val result = mutableListOf<KeyboardTheme>()
        val nature = listOf(
            Triple("Forest Mist", "🌲", listOf("#071D18", "#123B2C", "#65D6A0")),
            Triple("Ocean Deep", "🌊", listOf("#04172C", "#0B3150", "#18C9E8")),
            Triple("Sunset Glow", "🌅", listOf("#31142D", "#54233A", "#FF986B")),
            Triple("Mountain Blue", "🏔️", listOf("#101C35", "#263D5C", "#8BCBFF")),
            Triple("Aurora Night", "🌌", listOf("#10112D", "#22245A", "#57E5D1")),
            Triple("Desert Gold", "🏜️", listOf("#2D1C16", "#553A25", "#E9B66B")),
            Triple("Lavender Field", "🌸", listOf("#261B39", "#47305A", "#D4A7FF")),
            Triple("Rainforest", "🍃", listOf("#09251F", "#154A36", "#77E39B")),
            Triple("Ice Glacier", "🧊", listOf("#102A3C", "#234D65", "#A7EDFF")),
            Triple("Cherry Bloom", "🌺", listOf("#351528", "#5B2444", "#FF80B9")),
            Triple("Volcano", "🌋", listOf("#240B0B", "#4B1B18", "#FF6848")),
            Triple("Moonlight", "🌙", listOf("#11162D", "#242D4D", "#A9B9FF")),
            Triple("Green Valley", "🌿", listOf("#10251A", "#23442B", "#A7D46C")),
            Triple("Coral Reef", "🪸", listOf("#172238", "#25445C", "#FF8C9B")),
            Triple("Starry Sky", "✨", listOf("#080F26", "#17264D", "#9BBDFF"))
        )
        val natureWallpapers = listOf(
            R.drawable.nature_01, R.drawable.nature_02, R.drawable.nature_03, R.drawable.nature_04, R.drawable.nature_05,
            R.drawable.nature_06, R.drawable.nature_07, R.drawable.nature_08, R.drawable.nature_09, R.drawable.nature_10,
            R.drawable.nature_11, R.drawable.nature_12, R.drawable.nature_13, R.drawable.nature_14, R.drawable.nature_15
        )
        nature.forEachIndexed { i, v -> result += t("nature_$i", v.first, "Nature", v.second, v.third[0], v.third[1], v.third[2], natureWallpapers[i]) }

        val cars = listOf(
            Triple("Carbon Black", "🏎️", listOf("#090B10", "#20242C", "#38BDF8")),
            Triple("Racing Red", "🏎️", listOf("#26090D", "#51121B", "#FF465A")),
            Triple("Electric Blue", "🚙", listOf("#07172C", "#10345A", "#32B9FF")),
            Triple("Chrome Silver", "🚘", listOf("#171B21", "#39414B", "#D9E3F0")),
            Triple("Track Green", "🏁", listOf("#081D17", "#16412C", "#60D98B")),
            Triple("Turbo Purple", "🚗", listOf("#1B0D31", "#3D1B64", "#C68BFF")),
            Triple("Nitro Orange", "🏎️", listOf("#2B1608", "#593015", "#FF9A3C")),
            Triple("Midnight Gold", "🚘", listOf("#17140C", "#3D3218", "#E8C76A")),
            Triple("Drift Smoke", "🚗", listOf("#161820", "#333846", "#B8C0D0")),
            Triple("Neon Cyan", "🏎️", listOf("#061B24", "#0B3847", "#19E6F3")),
            Triple("Violet Speed", "🚙", listOf("#180E2D", "#332056", "#9C7CFF")),
            Triple("White Edition", "🚘", listOf("#1B2029", "#3A4656", "#F3F7FF")),
            Triple("Sunset Drive", "🌇", listOf("#2D1320", "#5B2941", "#FF9C70")),
            Triple("Rally Dust", "🏁", listOf("#2A2014", "#51402A", "#D8B477")),
            Triple("Cyber Engine", "⚙️", listOf("#07151E", "#133343", "#00E0B8"))
        )
        val carWallpapers = listOf(
            R.drawable.car_01, R.drawable.car_02, R.drawable.car_03, R.drawable.car_04, R.drawable.car_05,
            R.drawable.car_06, R.drawable.car_07, R.drawable.car_08, R.drawable.car_09, R.drawable.car_10,
            R.drawable.car_11, R.drawable.car_12, R.drawable.car_13, R.drawable.car_14, R.drawable.car_15
        )
        cars.forEachIndexed { i, v -> result += t("car_$i", v.first, "Cars", v.second, v.third[0], v.third[1], v.third[2], carWallpapers[i]) }

        val footballers = listOf(
            "Messi Magic" to "🇦🇷", "Ronaldo CR7" to "🇵🇹", "Mbappé Speed" to "🇫🇷",
            "Haaland Power" to "🇳🇴", "Neymar Flair" to "🇧🇷", "Salah King" to "🇪🇬",
            "Yamal Future" to "🇪🇸", "Vinícius Jr" to "🇧🇷", "Bellingham Star" to "🏴",
            "De Bruyne Vision" to "🇧🇪", "Kane Finisher" to "🏴", "Lewandowski 9" to "🇵🇱",
            "Son Heung-min" to "🇰🇷", "Modrić Maestro" to "🇭🇷", "Ronaldinho Smile" to "🇧🇷"
        )
        val footballColors = listOf(
            listOf("#10152B", "#25365D", "#5FA8FF"), listOf("#2B1015", "#5A1D26", "#F34D62"),
            listOf("#101B35", "#1E3A70", "#72A8FF"), listOf("#15200F", "#304821", "#B2E66F"),
            listOf("#142318", "#24583C", "#54D58B"), listOf("#24171A", "#51302B", "#F0B15C"),
            listOf("#17142B", "#32275F", "#C4A2FF"), listOf("#241316", "#4B202B", "#F17C76"),
            listOf("#101A26", "#27435B", "#D3E6FF"), listOf("#1C170B", "#49371A", "#E8C76A"),
            listOf("#0B1D2D", "#19415F", "#59C7FF"), listOf("#251515", "#552929", "#FF9A82"),
            listOf("#15231D", "#2D4C3D", "#A1D8BD"), listOf("#1A1C27", "#343B4D", "#ADB9D0"),
            listOf("#24132C", "#4A245A", "#DB9DFF")
        )
        val footballWallpapers = listOf(
            R.drawable.football_01, R.drawable.football_02, R.drawable.football_03, R.drawable.football_04, R.drawable.football_05,
            R.drawable.football_06, R.drawable.football_07, R.drawable.football_08, R.drawable.football_09, R.drawable.football_10,
            R.drawable.football_11, R.drawable.football_12, R.drawable.football_13, R.drawable.football_14, R.drawable.football_15
        )
        footballers.forEachIndexed { i, pair ->
            val c = footballColors[i]
            result += t("football_$i", pair.first, "Football", "⚽", c[0], c[1], c[2], footballWallpapers[i])
        }

        val extras = listOf(
            "Cyber Wave" to listOf("#050D1B", "#102440", "#00D8FF"),
            "Royal Purple" to listOf("#170C2A", "#342052", "#B78AFF"),
            "Ruby Glass" to listOf("#260C17", "#4C1B2C", "#FF7098"),
            "Emerald Glass" to listOf("#071E19", "#164438", "#5CE0B2"),
            "Ocean Pearl" to listOf("#0A1C30", "#1E405B", "#C6E8FF"),
            "Solar Flare" to listOf("#2A1708", "#57300C", "#FFCA62"),
            "Pink Pulse" to listOf("#291326", "#512743", "#FF8BD2"),
            "Arctic Glow" to listOf("#0E2535", "#254D66", "#8DEBFF"),
            "Matrix Green" to listOf("#031A12", "#0D3827", "#39E681"),
            "Galaxy Ink" to listOf("#100D2B", "#282056", "#9B8CFF")
        )
        val icons = listOf("💎", "✨", "🔮", "🌈", "⚡", "🪩")
        for (i in 0 until 60) {
            val item = extras[i % extras.size]
            val shift = (i / extras.size) + 1
            val colors = item.second
            result += t("extra_$i", "${item.first} ${shift.toString().padStart(2, '0')}", "Extra", icons[i % icons.size], colors[0], colors[1], colors[2])
        }
        return result
    }
}
