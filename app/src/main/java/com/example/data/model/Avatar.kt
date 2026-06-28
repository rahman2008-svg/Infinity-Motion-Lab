package com.example.data.model

import androidx.compose.ui.graphics.Color

data class AvatarConfig(
    val id: String,
    val name: String,
    val gender: String, // "Male", "Female", "Kids"
    val skinColorHex: String,
    val eyeStyle: String = "Classic", // "Classic", "Cute", "Cool", "Manga"
    val hairStyle: String, // "Crop", "Curly", "Short", "Long Flow", "Bangs", "Bald", "Traditional", "Modern Spikes"
    val hairColorHex: String,
    val clothingStyle: String, // "Panjabi", "Saree", "Suit", "Hoodie", "Shirt", "T-shirt"
    val clothingColorHex: String,
    val accessory: String = "None", // "None", "Glasses", "Hat", "Earrings", "Watch", "Mask"
    val accessoryColorHex: String = "#FFD700"
) {
    // Helper to serialize to key-value string
    fun serialize(): String {
        return listOf(
            "id=$id",
            "name=$name",
            "gender=$gender",
            "skinColorHex=$skinColorHex",
            "eyeStyle=$eyeStyle",
            "hairStyle=$hairStyle",
            "hairColorHex=$hairColorHex",
            "clothingStyle=$clothingStyle",
            "clothingColorHex=$clothingColorHex",
            "accessory=$accessory",
            "accessoryColorHex=$accessoryColorHex"
        ).joinToString(";")
    }

    companion object {
        fun deserialize(serialized: String, defaultId: String = "arif", defaultName: String = "Arif"): AvatarConfig {
            val map = mutableMapOf<String, String>()
            serialized.split(";").forEach { pair ->
                val parts = pair.split("=", limit = 2)
                if (parts.size == 2) {
                    map[parts[0]] = parts[1]
                }
            }
            return AvatarConfig(
                id = map["id"] ?: defaultId,
                name = map["name"] ?: defaultName,
                gender = map["gender"] ?: "Male",
                skinColorHex = map["skinColorHex"] ?: "#F1C27D",
                eyeStyle = map["eyeStyle"] ?: "Classic",
                hairStyle = map["hairStyle"] ?: "Short",
                hairColorHex = map["hairColorHex"] ?: "#000000",
                clothingStyle = map["clothingStyle"] ?: "Panjabi",
                clothingColorHex = map["clothingColorHex"] ?: "#1976D2",
                accessory = map["accessory"] ?: "None",
                accessoryColorHex = map["accessoryColorHex"] ?: "#FFD700"
            )
        }

        // Standard realistic human-like presets
        val PRESETS = listOf(
            AvatarConfig(
                id = "abdur_rahman",
                name = "Abdur Rahman (ডেভেলপার আবদুর রহমান)",
                gender = "Male",
                skinColorHex = "#E8AC7D",
                eyeStyle = "Cool",
                hairStyle = "Short Crop",
                hairColorHex = "#1C1C1C",
                clothingStyle = "Suit",
                clothingColorHex = "#1E293B", // classy dark suit
                accessory = "Glasses",
                accessoryColorHex = "#333333"
            ),
            AvatarConfig(
                id = "aisha",
                name = "Aisha (প্রেজেন্টার আয়েশা)",
                gender = "Female",
                skinColorHex = "#F5C396",
                eyeStyle = "Cute",
                hairStyle = "Long Flow",
                hairColorHex = "#0C0C0C",
                clothingStyle = "Saree",
                clothingColorHex = "#D32F2F", // beautiful red saree
                accessory = "Earrings",
                accessoryColorHex = "#FFD700"
            ),
            AvatarConfig(
                id = "kabir",
                name = "Kabir (এক্সিকিউটিভ কবীর)",
                gender = "Male",
                skinColorHex = "#E59E6E",
                eyeStyle = "Classic",
                hairStyle = "Modern Spikes",
                hairColorHex = "#2B1A0A",
                clothingStyle = "Suit",
                clothingColorHex = "#0D2540", // executive navy suit
                accessory = "Watch",
                accessoryColorHex = "#C0C0C0"
            ),
            AvatarConfig(
                id = "nisha",
                name = "Nisha (ক্রিয়েটর নিশা)",
                gender = "Female",
                skinColorHex = "#F8D1B4",
                eyeStyle = "Cool",
                hairStyle = "Bangs",
                hairColorHex = "#3E2723",
                clothingStyle = "Hoodie",
                clothingColorHex = "#7B1FA2", // rich purple hoodie
                accessory = "Hat",
                accessoryColorHex = "#FF4081"
            ),
            AvatarConfig(
                id = "tanvir",
                name = "Tanvir (প্রেজেন্টার তানভীর)",
                gender = "Male",
                skinColorHex = "#E8AC7D",
                eyeStyle = "Classic",
                hairStyle = "Short Crop",
                hairColorHex = "#1C1C1C",
                clothingStyle = "Shirt",
                clothingColorHex = "#1976D2", // smart blue shirt
                accessory = "None"
            )
        )

        fun generateFourHundredLibrary(): List<AvatarConfig> {
            val list = mutableListOf<AvatarConfig>()
            list.addAll(PRESETS)

            val banglaFirst = listOf("Abdur Rahman", "Aisha", "Kabir", "Nisha", "Tanvir", "Sujon", "Maya", "Sajib", "Runa", "Anis", "Farhana", "Imran", "Tasnim", "Milon", "Jahan", "Arif", "Shirin", "Sumon", "Tamanna", "Kamal", "Liton", "Sultana", "Fahad", "Sabina", "Masud")
            val westernFirst = listOf("John", "Emma", "David", "Sofia", "Michael", "Olivia", "James", "Isabella", "Robert", "Mia", "Carlos", "Elena", "Mateo", "Camila", "Lucas", "Lucia", "Thomas", "Charlotte", "William", "Amelie")
            val africanFirst = listOf("Kofi", "Amara", "Obinna", "Zola", "Binyam", "Nia", "Tunde", "Zuri", "Kwame", "Keisha", "Fatoumata", "Youssef", "Chidi", "Chioma")
            val asianFirst = listOf("Hiroto", "Mei", "Min-jun", "Ji-woo", "Ren", "Yuki", "Wei", "Xiao-ting", "Haruto", "Sakura", "Kenji", "Hana", "Joon", "Soo-min")

            val surnames = listOf("Khan", "Chowdhury", "Rahman", "Ahmed", "Smith", "Johnson", "Rodriguez", "Gomez", "Okeke", "Diallo", "Sato", "Kim", "Tanaka", "Lee", "Williams", "Brown", "Garcia", "Martinez", "Davis", "Chen", "Suzuki")

            val skinTones = listOf("#F5C396", "#E8AC7D", "#E59E6E", "#F2D2A9", "#F8D1B4", "#7E5131")
            val eyeStyles = listOf("Classic", "Cute", "Cool", "Manga")
            val clothingColors = listOf("#E0F2F1", "#D32F2F", "#1E293B", "#7B1FA2", "#FF9100", "#4CAF50", "#1976D2", "#E91E63", "#00897B", "#F4511E")

            var idCounter = 1
            for (i in 0 until 415) {
                val group = i % 4
                val firstName = when(group) {
                    0 -> banglaFirst[i % banglaFirst.size]
                    1 -> westernFirst[i % westernFirst.size]
                    2 -> africanFirst[i % africanFirst.size]
                    else -> asianFirst[i % asianFirst.size]
                }
                val surname = surnames[i % surnames.size]
                val fullName = "$firstName $surname"

                val gender = if (fullName.contains("Aisha") || fullName.contains("Nisha") || fullName.contains("Maya") || fullName.contains("Runa") || fullName.contains("Farhana") || fullName.contains("Tasnim") || fullName.contains("Shirin") || fullName.contains("Tamanna") || fullName.contains("Emma") || fullName.contains("Sofia") || fullName.contains("Olivia") || fullName.contains("Isabella") || fullName.contains("Mia") || fullName.contains("Elena") || fullName.contains("Camila") || fullName.contains("Lucia") || fullName.contains("Charlotte") || fullName.contains("Amelie") || fullName.contains("Amara") || fullName.contains("Zola") || fullName.contains("Nia") || fullName.contains("Zuri") || fullName.contains("Keisha") || fullName.contains("Fatoumata") || fullName.contains("Chioma") || fullName.contains("Mei") || fullName.contains("Ji-woo") || fullName.contains("Yuki") || fullName.contains("Xiao-ting") || fullName.contains("Sakura") || fullName.contains("Hana") || fullName.contains("Soo-min") || fullName.contains("Sultana") || fullName.contains("Sabina")) {
                    "Female"
                } else if (i % 20 == 0) {
                    "Kids"
                } else {
                    "Male"
                }

                val skinHex = when(group) {
                    0 -> skinTones[i % 3]
                    1 -> skinTones[(3 + i % 2) % skinTones.size]
                    2 -> skinTones[5]
                    else -> skinTones[i % 4]
                }

                val eyeStyle = eyeStyles[i % eyeStyles.size]
                val hairStyle = if (gender == "Female") {
                    listOf("Long Flow", "Bangs", "Curly")[i % 3]
                } else if (gender == "Kids") {
                    "Curly"
                } else {
                    listOf("Short Crop", "Modern Spikes", "Bald", "Short Crop")[i % 4]
                }

                val hairColor = if (fullName.contains("Smith") || fullName.contains("Johnson") || fullName.contains("Brown") || fullName.contains("Williams")) {
                    listOf("#3E2723", "#FFEB3B", "#1C1C1C")[i % 3]
                } else {
                    listOf("#1C1C1C", "#2B1A0A", "#3E2723")[i % 3]
                }

                val clothingStyle = if (gender == "Female") {
                    if (group == 0) "Saree" else listOf("Hoodie", "Shirt", "T-shirt", "Saree")[i % 4]
                } else if (gender == "Kids") {
                    listOf("T-shirt", "Hoodie")[i % 2]
                } else {
                    if (group == 0) listOf("Panjabi", "Suit", "Shirt")[i % 3] else listOf("Suit", "Shirt", "T-shirt", "Hoodie")[i % 4]
                }

                val clothingColorHex = clothingColors[i % clothingColors.size]
                val accessory = if (gender == "Female" && i % 3 == 0) {
                    "Earrings"
                } else if (i % 5 == 0) {
                    "Glasses"
                } else if (i % 7 == 0) {
                    "Hat"
                } else if (i % 9 == 0) {
                    "Watch"
                } else {
                    "None"
                }

                val id = "lib_char_${idCounter}"
                list.add(
                    AvatarConfig(
                        id = id,
                        name = fullName,
                        gender = gender,
                        skinColorHex = skinHex,
                        eyeStyle = eyeStyle,
                        hairStyle = hairStyle,
                        hairColorHex = hairColor,
                        clothingStyle = clothingStyle,
                        clothingColorHex = clothingColorHex,
                        accessory = accessory,
                        accessoryColorHex = "#FFD700"
                    )
                )
                idCounter++
            }
            return list
        }
    }
}
