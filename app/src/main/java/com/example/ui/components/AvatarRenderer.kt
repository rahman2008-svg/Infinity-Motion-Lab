package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.data.model.AvatarConfig
import kotlin.math.sin

@Composable
fun AvatarRenderer(
    config: AvatarConfig,
    action: String = "Neutral", // "Neutral", "Smile", "Nod", "Wave", "Blink", "Talk", "Jump", "Laugh", "Surprised", "Dance"
    isSpeaking: Boolean = false,
    isFullBody: Boolean = true, // Force full body rendering
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatar")

    // Speech mouth oscillation
    val speechCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(140, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speech"
    )

    // Hand waving animation
    val waveRotation by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(220, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    // Dancing / Swaying animation
    val swayOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    // Jumping animation
    val jumpOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -25f,
        animationSpec = infiniteRepeatable(
            animation = tween(280, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jump"
    )

    // Nodding animation
    val nodOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(180, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nod"
    )

    // Auto-blinking
    val blinkProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                0.0f at 0
                0.0f at 3000
                1.0f at 3100
                0.0f at 3200
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val skinColor = parseColor(config.skinColorHex)
        val hairColor = parseColor(config.hairColorHex)
        val clothingColor = parseColor(config.clothingColorHex)
        val accessoryColor = parseColor(config.accessoryColorHex)

        // Translation offset for animation
        val globalYOffset = when (action.lowercase()) {
            "jump" -> jumpOffset
            "nod" -> nodOffset
            "dance" -> sin(swayOffset) * 4f
            else -> 0f
        }

        val globalRotation = when (action.lowercase()) {
            "dance" -> swayOffset
            else -> 0f
        }

        withTransform({
            translate(top = globalYOffset)
            rotate(globalRotation, pivot = Offset(width / 2f, height))
        }) {
            if (isFullBody) {
                // RENDER FULL BODY (Detailed hands, feet, legs, pants, clothing, head)
                drawFullBodyAvatar(
                    width = width,
                    height = height,
                    config = config,
                    action = action,
                    isSpeaking = isSpeaking,
                    speechCycle = speechCycle,
                    waveRotation = waveRotation,
                    blinkProgress = blinkProgress,
                    skinColor = skinColor,
                    hairColor = hairColor,
                    clothingColor = clothingColor,
                    accessoryColor = accessoryColor
                )
            } else {
                // RENDER HALF BODY (Legacy zoomed face/shoulders layout)
                drawHalfBodyAvatar(
                    width = width,
                    height = height,
                    config = config,
                    action = action,
                    isSpeaking = isSpeaking,
                    speechCycle = speechCycle,
                    waveRotation = waveRotation,
                    blinkProgress = blinkProgress,
                    skinColor = skinColor,
                    hairColor = hairColor,
                    clothingColor = clothingColor,
                    accessoryColor = accessoryColor
                )
            }
        }
    }
}

// ==========================================
// FULL BODY AVATAR DRAWING ENGINE
// ==========================================
private fun DrawScope.drawFullBodyAvatar(
    width: Float,
    height: Float,
    config: AvatarConfig,
    action: String,
    isSpeaking: Boolean,
    speechCycle: Float,
    waveRotation: Float,
    blinkProgress: Float,
    skinColor: Color,
    hairColor: Color,
    clothingColor: Color,
    accessoryColor: Color
) {
    // 3D Shadow underneath the feet
    drawOval(
        color = Color(0x22000000),
        topLeft = Offset(width * 0.28f, height * 0.92f),
        size = Size(width * 0.44f, height * 0.04f)
    )

    // Base body scales for full body
    val headY = height * 0.18f
    val faceRx = width * 0.09f
    val faceRy = width * 0.11f
    val headCenter = Offset(width / 2f, headY)

    val bodyTop = height * 0.28f
    val bodyHeight = height * 0.32f
    val shoulderWidth = width * 0.36f

    // Shaded neck
    val neckColor = Color(
        red = (skinColor.red * 0.82f).coerceIn(0f, 1f),
        green = (skinColor.green * 0.82f).coerceIn(0f, 1f),
        blue = (skinColor.blue * 0.82f).coerceIn(0f, 1f),
        alpha = skinColor.alpha
    )
    drawRect(
        color = neckColor,
        topLeft = Offset(width * 0.46f, bodyTop - height * 0.05f),
        size = Size(width * 0.08f, height * 0.06f)
    )

    // Draw Legs & Pants before outer clothing layers
    val legsTop = bodyTop + bodyHeight
    val legsBottom = height * 0.85f
    val leftLegX = width * 0.37f
    val rightLegX = width * 0.52f
    val legWidth = width * 0.11f

    val isFemaleSaree = config.clothingStyle.lowercase() == "saree"

    if (isFemaleSaree) {
        // Draw Saree Lower Pleats/Drape covering legs
        val sareeSkirtPath = Path().apply {
            moveTo(width * 0.33f, legsTop)
            lineTo(width * 0.67f, legsTop)
            lineTo(width * 0.70f, legsBottom)
            lineTo(width * 0.30f, legsBottom)
            close()
        }
        drawPath(sareeSkirtPath, clothingColor)

        // Intricate Gold border decoration on Saree Hem
        drawRect(
            color = Color(0xFFD4AF37),
            topLeft = Offset(width * 0.30f, legsBottom - 12f),
            size = Size(width * 0.40f, 12f)
        )
    } else {
        // Draw normal pants / trousers (e.g. Suit/Hoodie/Shirt/T-shirt/Panjabi pajama)
        val pantsColor = when (config.clothingStyle.lowercase()) {
            "suit" -> Color(0xFF131A26) // Executive dark trousers
            "panjabi" -> Color(0xFFECEFF1) // White soft pajama pants
            "hoodie" -> Color(0xFF37474F) // Cozy slate blue cargo pants
            "shirt" -> Color(0xFF263238) // Neat formal grey pants
            else -> Color(0xFF0D47A1) // Blue jeans for T-shirt
        }

        // Left Leg
        drawRoundRect(
            color = pantsColor,
            topLeft = Offset(leftLegX, legsTop),
            size = Size(legWidth, legsBottom - legsTop),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Right Leg
        drawRoundRect(
            color = pantsColor,
            topLeft = Offset(rightLegX, legsTop),
            size = Size(legWidth, legsBottom - legsTop),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Jeans creases/details
        if (config.clothingStyle.lowercase() == "t-shirt" || config.clothingStyle.lowercase() == "hoodie") {
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(leftLegX + legWidth / 2f, legsTop + 40f),
                end = Offset(leftLegX + legWidth / 2f, legsBottom - 30f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(rightLegX + legWidth / 2f, legsTop + 40f),
                end = Offset(rightLegX + legWidth / 2f, legsBottom - 30f),
                strokeWidth = 3f
            )
        }
    }

    // Draw Feet and Shoes
    val shoeWidth = width * 0.13f
    val shoeHeight = height * 0.06f
    val shoeY = legsBottom

    val shoeColor = when (config.clothingStyle.lowercase()) {
        "suit", "shirt" -> Color(0xFF1A1A1A) // Elegant black leather shoes
        "panjabi" -> Color(0xFF8D6E63) // Traditional brown sandals
        "saree" -> Color(0xFFE91E63) // Festive pink sandals
        else -> Color(0xFFECEFF1) // Modern white sneakers
    }

    // Left Shoe
    drawRoundRect(
        color = shoeColor,
        topLeft = Offset(leftLegX - width * 0.02f, shoeY),
        size = Size(shoeWidth, shoeHeight),
        cornerRadius = CornerRadius(16f, 16f)
    )
    // Left Shoe white sole
    if (config.clothingStyle.lowercase() == "t-shirt" || config.clothingStyle.lowercase() == "hoodie") {
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(leftLegX - width * 0.02f, shoeY + shoeHeight - 12f),
            size = Size(shoeWidth, 12f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    // Right Shoe
    drawRoundRect(
        color = shoeColor,
        topLeft = Offset(rightLegX, shoeY),
        size = Size(shoeWidth, shoeHeight),
        cornerRadius = CornerRadius(16f, 16f)
    )
    // Right Shoe white sole
    if (config.clothingStyle.lowercase() == "t-shirt" || config.clothingStyle.lowercase() == "hoodie") {
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(rightLegX, shoeY + shoeHeight - 12f),
            size = Size(shoeWidth, 12f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    // Draw Upper Torso (Clothing Chest/Shoulder overlay)
    val upperBodyPath = Path().apply {
        moveTo(width / 2f - shoulderWidth / 2f, bodyTop + bodyHeight)
        lineTo(width / 2f - shoulderWidth / 2f + 5f, bodyTop + 15f)
        quadraticTo(width / 2f, bodyTop, width / 2f + shoulderWidth / 2f - 5f, bodyTop + 15f)
        lineTo(width / 2f + shoulderWidth / 2f, bodyTop + bodyHeight)
        close()
    }
    drawPath(upperBodyPath, clothingColor)

    // Specific dress designs inside chest area
    drawOutfitDetails(width, bodyTop, bodyHeight, shoulderWidth, config.clothingStyle, clothingColor, skinColor)

    // Draw Belt / Waist
    if (!isFemaleSaree && config.clothingStyle.lowercase() != "panjabi") {
        drawRect(
            color = Color(0xFF212121),
            topLeft = Offset(width * 0.33f, legsTop - 10f),
            size = Size(width * 0.34f, 14f)
        )
        // Buckle
        drawRect(
            color = Color(0xFFFFD700),
            topLeft = Offset(width * 0.47f, legsTop - 13f),
            size = Size(width * 0.06f, 20f),
            style = Stroke(width = 4f)
        )
    }

    // Draw Left and Right Arms/Sleeves and Hands (Waving logic included)
    val armWidth = width * 0.075f
    val armLength = height * 0.22f

    // LEFT ARM (At Side)
    val leftArmPath = Path().apply {
        moveTo(width * 0.32f, bodyTop + 15f)
        lineTo(width * 0.26f, bodyTop + armLength)
        lineTo(width * 0.26f + armWidth, bodyTop + armLength)
        lineTo(width * 0.32f + armWidth, bodyTop + 15f)
        close()
    }
    // Draw sleeve
    drawPath(leftArmPath, clothingColor)
    // Left hand
    val leftHandCenter = Offset(width * 0.297f, bodyTop + armLength + 10f)
    drawCircle(skinColor, radius = width * 0.04f, center = leftHandCenter)
    // Left fingers
    for (i in 0 until 5) {
        drawCircle(
            color = skinColor,
            radius = 4f,
            center = Offset(leftHandCenter.x - 12f + (i * 6f), leftHandCenter.y + 12f)
        )
    }

    // RIGHT ARM (Normal or Waving)
    val isWaving = action.lowercase() == "wave" || action.lowercase() == "hand wave"
    if (isWaving) {
        // Wave Arm bent upwards
        withTransform({
            translate(left = width * 0.68f, top = bodyTop + 20f)
            rotate(waveRotation, pivot = Offset(0f, 0f))
        }) {
            // Sleeve up
            drawRoundRect(
                color = clothingColor,
                topLeft = Offset(-width * 0.02f, -height * 0.16f),
                size = Size(armWidth, height * 0.18f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // Hand up
            val rightHandWavingCenter = Offset(0f, -height * 0.18f)
            drawCircle(skinColor, radius = width * 0.04f, center = rightHandWavingCenter)
            // Waving Fingers
            for (i in 0 until 5) {
                drawCircle(
                    color = skinColor,
                    radius = 4f,
                    center = Offset(rightHandWavingCenter.x - 12f + (i * 6f), rightHandWavingCenter.y - 12f)
                )
            }
        }
    } else {
        // Normal side Arm
        val rightArmPath = Path().apply {
            moveTo(width * 0.68f, bodyTop + 15f)
            lineTo(width * 0.74f - armWidth, bodyTop + armLength)
            lineTo(width * 0.74f, bodyTop + armLength)
            lineTo(width * 0.68f + armWidth, bodyTop + 15f)
            close()
        }
        drawPath(rightArmPath, clothingColor)
        // Hand
        val rightHandCenter = Offset(width * 0.703f, bodyTop + armLength + 10f)
        drawCircle(skinColor, radius = width * 0.04f, center = rightHandCenter)
        // Fingers
        for (i in 0 until 5) {
            drawCircle(
                color = skinColor,
                radius = 4f,
                center = Offset(rightHandCenter.x - 12f + (i * 6f), rightHandCenter.y + 12f)
            )
        }
    }

    // Ears
    val earRadius = faceRx * 0.32f
    drawCircle(skinColor, radius = earRadius, center = Offset(headCenter.x - faceRx, headCenter.y))
    drawCircle(skinColor, radius = earRadius, center = Offset(headCenter.x + faceRx, headCenter.y))

    if (config.accessory.lowercase() == "earrings") {
        drawCircle(accessoryColor, radius = 5f, center = Offset(headCenter.x - faceRx, headCenter.y + 10f))
        drawCircle(accessoryColor, radius = 5f, center = Offset(headCenter.x + faceRx, headCenter.y + 10f))
    }

    // Head/Face shape
    drawOval(
        color = skinColor,
        topLeft = Offset(headCenter.x - faceRx, headCenter.y - faceRy),
        size = Size(faceRx * 2f, faceRy * 2f)
    )

    // Face blushes
    if (config.eyeStyle.lowercase() == "cute" || config.gender.lowercase() == "kids") {
        drawCircle(Color(0xFFFF8A80), radius = width * 0.016f, center = Offset(headCenter.x - faceRx * 0.45f, headCenter.y + 10f), alpha = 0.5f)
        drawCircle(Color(0xFFFF8A80), radius = width * 0.016f, center = Offset(headCenter.x + faceRx * 0.45f, headCenter.y + 10f), alpha = 0.5f)
    }

    // Draw Hair
    drawHair(width, height, config.hairStyle, hairColor, headCenter, faceRx, faceRy)

    // Eyes
    val eyeY = headCenter.y - 10f
    val leftEyeX = headCenter.x - faceRx * 0.4f
    val rightEyeX = headCenter.x + faceRx * 0.4f
    val eyeW = width * 0.02f
    val eyeH = width * 0.025f

    val isBlinking = action.lowercase() == "blink" || blinkProgress > 0.82f

    if (isBlinking) {
        drawLine(Color.Black, start = Offset(leftEyeX - eyeW, eyeY), end = Offset(leftEyeX + eyeW, eyeY), strokeWidth = 4f)
        drawLine(Color.Black, start = Offset(rightEyeX - eyeW, eyeY), end = Offset(rightEyeX + eyeW, eyeY), strokeWidth = 4f)
    } else {
        when (config.eyeStyle.lowercase()) {
            "cute" -> {
                drawCircle(Color.Black, radius = eyeH * 1.1f, center = Offset(leftEyeX, eyeY))
                drawCircle(Color.Black, radius = eyeH * 1.1f, center = Offset(rightEyeX, eyeY))
                drawCircle(Color.White, radius = 4f, center = Offset(leftEyeX - 3f, eyeY - 3f))
                drawCircle(Color.White, radius = 4f, center = Offset(rightEyeX - 3f, eyeY - 3f))
            }
            "cool" -> {
                val leftPath = Path().apply {
                    moveTo(leftEyeX - eyeW, eyeY + 1f)
                    lineTo(leftEyeX + eyeW, eyeY - 2f)
                    lineTo(leftEyeX + eyeW * 0.7f, eyeY + 3f)
                    close()
                }
                val rightPath = Path().apply {
                    moveTo(rightEyeX - eyeW, eyeY - 2f)
                    lineTo(rightEyeX + eyeW, eyeY + 1f)
                    lineTo(rightEyeX - eyeW * 0.7f, eyeY + 3f)
                    close()
                }
                drawPath(leftPath, Color.Black)
                drawPath(rightPath, Color.Black)
            }
            "manga" -> {
                drawOval(Color.Black, topLeft = Offset(leftEyeX - eyeW, eyeY - eyeH), size = Size(eyeW * 2f, eyeH * 2f))
                drawOval(Color.Black, topLeft = Offset(rightEyeX - eyeW, eyeY - eyeH), size = Size(eyeW * 2f, eyeH * 2f))
                drawCircle(Color.White, radius = 3f, center = Offset(leftEyeX - 2f, eyeY - 3f))
                drawCircle(Color.White, radius = 3f, center = Offset(rightEyeX - 2f, eyeY - 3f))
            }
            else -> { // Classic
                drawOval(Color.Black, topLeft = Offset(leftEyeX - eyeW * 0.8f, eyeY - eyeH * 0.8f), size = Size(eyeW * 1.6f, eyeH * 1.6f))
                drawOval(Color.Black, topLeft = Offset(rightEyeX - eyeW * 0.8f, eyeY - eyeH * 0.8f), size = Size(eyeW * 1.6f, eyeH * 1.6f))
            }
        }
    }

    // Eyebrows
    val browY = eyeY - 12f
    drawLine(Color.Black, start = Offset(leftEyeX - eyeW * 1.1f, browY), end = Offset(leftEyeX + eyeW * 0.7f, browY - 2f), strokeWidth = 3f)
    drawLine(Color.Black, start = Offset(rightEyeX - eyeW * 0.7f, browY - 2f), end = Offset(rightEyeX + eyeW * 1.1f, browY), strokeWidth = 3f)

    // Nose line
    drawLine(Color(0x30000000), start = Offset(headCenter.x, headCenter.y - 12f), end = Offset(headCenter.x, headCenter.y + 6f), strokeWidth = 3f)
    drawLine(Color(0x30000000), start = Offset(headCenter.x, headCenter.y + 6f), end = Offset(headCenter.x + 4f, headCenter.y + 6f), strokeWidth = 3f)

    // Mouth / Lips
    val mouthY = headCenter.y + faceRy * 0.35f
    val mouthW = width * 0.035f
    drawMouthFullBody(width, headCenter.x, mouthY, mouthW, action, isSpeaking, speechCycle)

    // Beard/Mustache
    if (config.id == "abdur_rahman" || config.id == "kabir" || config.name.contains("কবীর") || config.name.contains("রহমান")) {
        // Mustache
        drawOval(Color(0xFF212121), topLeft = Offset(headCenter.x - 12f, mouthY - 10f), size = Size(24f, 6f), alpha = 0.9f)
        // Shaded Beard
        val beardPath = Path().apply {
            moveTo(headCenter.x - faceRx * 0.7f, headCenter.y + 10f)
            lineTo(headCenter.x, headCenter.y + faceRy)
            lineTo(headCenter.x + faceRx * 0.7f, headCenter.y + 10f)
            lineTo(headCenter.x + faceRx * 0.4f, headCenter.y + faceRy * 1.1f)
            lineTo(headCenter.x - faceRx * 0.4f, headCenter.y + faceRy * 1.1f)
            close()
        }
        drawPath(beardPath, Color(0xFF212121), alpha = 0.85f)
    }

    // Accessories overlay
    drawAccessoriesFullBody(width, headCenter, faceRx, faceRy, config.accessory, accessoryColor)
}

// Draw outfit decorations
private fun DrawScope.drawOutfitDetails(
    width: Float,
    bodyTop: Float,
    bodyHeight: Float,
    shoulderWidth: Float,
    style: String,
    color: Color,
    skinColor: Color
) {
    when (style.lowercase()) {
        "panjabi" -> {
            // Mandarins high collar & traditional buttons
            val collar = Path().apply {
                moveTo(width * 0.45f, bodyTop + 5f)
                lineTo(width * 0.5f, bodyTop + 14f)
                lineTo(width * 0.55f, bodyTop + 5f)
                close()
            }
            drawPath(collar, color.copy(red = color.red * 0.85f, green = color.green * 0.85f, blue = color.blue * 0.85f))
            // Center embroidery placket
            drawRect(
                color = Color(0xFFD4AF37),
                topLeft = Offset(width * 0.495f, bodyTop + 14f),
                size = Size(5f, 60f)
            )
            drawCircle(Color.White, radius = 2.5f, center = Offset(width * 0.5f, bodyTop + 24f))
            drawCircle(Color.White, radius = 2.5f, center = Offset(width * 0.5f, bodyTop + 40f))
            drawCircle(Color.White, radius = 2.5f, center = Offset(width * 0.5f, bodyTop + 56f))
        }
        "suit" -> {
            // Collar white shirt underneath and red tie
            val whiteShirt = Path().apply {
                moveTo(width * 0.47f, bodyTop)
                lineTo(width * 0.53f, bodyTop)
                lineTo(width * 0.5f, bodyTop + 32f)
                close()
            }
            drawPath(whiteShirt, Color.White)

            // Red tie
            val redTie = Path().apply {
                moveTo(width * 0.49f, bodyTop + 10f)
                lineTo(width * 0.51f, bodyTop + 10f)
                lineTo(width * 0.515f, bodyTop + 35f)
                lineTo(width * 0.5f, bodyTop + 42f)
                lineTo(width * 0.485f, bodyTop + 35f)
                close()
            }
            drawPath(redTie, Color(0xFFC62828))

            // Lapels (black jacket overlay)
            val leftLapel = Path().apply {
                moveTo(width / 2f - shoulderWidth / 2f + 5f, bodyTop + 10f)
                lineTo(width * 0.46f, bodyTop)
                lineTo(width * 0.46f, bodyTop + 18f)
                lineTo(width * 0.5f, bodyTop + 44f)
                lineTo(width * 0.44f, bodyTop + 44f)
                close()
            }
            val rightLapel = Path().apply {
                moveTo(width / 2f + shoulderWidth / 2f - 5f, bodyTop + 10f)
                lineTo(width * 0.54f, bodyTop)
                lineTo(width * 0.54f, bodyTop + 18f)
                lineTo(width * 0.5f, bodyTop + 44f)
                lineTo(width * 0.56f, bodyTop + 44f)
                close()
            }
            drawPath(leftLapel, Color(0xFF131A26))
            drawPath(rightLapel, Color(0xFF131A26))

            // Gold pocket square
            drawRect(
                color = Color(0xFFFFD700),
                topLeft = Offset(width * 0.38f, bodyTop + 34f),
                size = Size(14f, 6f)
            )
        }
        "saree" -> {
            // Elegant drape folding stripes across the front
            val foldPath = Path().apply {
                moveTo(width * 0.34f, bodyTop + 24f)
                quadraticTo(width * 0.45f, bodyTop + 10f, width * 0.52f, bodyTop + 48f)
                lineTo(width * 0.46f, bodyTop + bodyHeight)
                lineTo(width * 0.36f, bodyTop + bodyHeight)
                close()
            }
            drawPath(foldPath, Color(0xFFAD1457)) // contrasting rich crimson border drape

            drawLine(
                color = Color(0xFFFFD700),
                start = Offset(width * 0.34f, bodyTop + 24f),
                end = Offset(width * 0.46f, bodyTop + bodyHeight),
                strokeWidth = 4f
            )
        }
        "hoodie" -> {
            // draw hoodie drawstrings
            drawCircle(color, radius = width * 0.05f, center = Offset(width / 2f, bodyTop + 8f))
            drawLine(Color.White, start = Offset(width * 0.485f, bodyTop + 10f), end = Offset(width * 0.485f, bodyTop + 35f), strokeWidth = 2f)
            drawLine(Color.White, start = Offset(width * 0.515f, bodyTop + 10f), end = Offset(width * 0.515f, bodyTop + 35f), strokeWidth = 2f)
            drawCircle(Color.White, radius = 3.5f, center = Offset(width * 0.485f, bodyTop + 35f))
            drawCircle(Color.White, radius = 3.5f, center = Offset(width * 0.515f, bodyTop + 35f))
        }
        else -> {
            // Shirt & T-Shirt collar line
            drawCircle(Color(0x33000000), radius = width * 0.06f, center = Offset(width / 2f, bodyTop), alpha = 0.25f)
        }
    }
}

private fun DrawScope.drawMouthFullBody(
    width: Float,
    centerX: Float,
    mouthY: Float,
    mouthW: Float,
    action: String,
    isSpeaking: Boolean,
    speechCycle: Float
) {
    if (isSpeaking) {
        val openFactor = 4f + speechCycle * 8f
        drawOval(
            color = Color(0xFFC2185B),
            topLeft = Offset(centerX - mouthW, mouthY - openFactor / 2f),
            size = Size(mouthW * 2f, openFactor)
        )
    } else {
        when (action.lowercase()) {
            "smile", "laugh" -> {
                val p = Path().apply {
                    moveTo(centerX - mouthW * 1.1f, mouthY - 2f)
                    quadraticTo(centerX, mouthY + 8f, centerX + mouthW * 1.1f, mouthY - 2f)
                    if (action.lowercase() == "laugh") {
                        lineTo(centerX + mouthW * 0.8f, mouthY + 10f)
                        lineTo(centerX - mouthW * 0.8f, mouthY + 10f)
                        close()
                    }
                }
                if (action.lowercase() == "laugh") {
                    drawPath(p, Color(0xFFC2185B))
                    drawLine(Color.White, start = Offset(centerX - mouthW, mouthY + 1f), end = Offset(centerX + mouthW, mouthY + 1f), strokeWidth = 2.5f)
                } else {
                    drawPath(p, Color(0xFFC2185B), style = Stroke(width = 3.5f))
                }
            }
            "surprised" -> {
                drawCircle(Color(0xFF37474F), radius = width * 0.02f, center = Offset(centerX, mouthY + 2f))
            }
            else -> {
                // Calm flat friendly lip
                drawLine(Color(0xFFC2185B), start = Offset(centerX - mouthW * 0.9f, mouthY + 1f), end = Offset(centerX + mouthW * 0.9f, mouthY + 1f), strokeWidth = 3f)
            }
        }
    }
}

private fun DrawScope.drawAccessoriesFullBody(
    width: Float,
    headCenter: Offset,
    rx: Float,
    ry: Float,
    accessory: String,
    color: Color
) {
    when (accessory.lowercase()) {
        "glasses" -> {
            val frameRadius = width * 0.028f
            val leftCenter = Offset(headCenter.x - rx * 0.4f, headCenter.y - 10f)
            val rightCenter = Offset(headCenter.x + rx * 0.4f, headCenter.y - 10f)

            drawCircle(Color.Black, radius = frameRadius, center = leftCenter, style = Stroke(width = 3.5f))
            drawCircle(Color.Black, radius = frameRadius, center = rightCenter, style = Stroke(width = 3.5f))
            // Bridge
            drawLine(Color.Black, start = Offset(headCenter.x - rx * 0.15f, headCenter.y - 10f), end = Offset(headCenter.x + rx * 0.15f, headCenter.y - 10f), strokeWidth = 4f)
        }
        "hat" -> {
            // Beautiful modern cap
            val hatPath = Path().apply {
                moveTo(headCenter.x - rx * 1.1f, headCenter.y - ry * 0.7f)
                lineTo(headCenter.x + rx * 1.1f, headCenter.y - ry * 0.7f)
                quadraticTo(headCenter.x, headCenter.y - ry * 1.7f, headCenter.x - rx * 1.1f, headCenter.y - ry * 0.7f)
                close()
            }
            drawPath(hatPath, color)
            // brim
            val brim = Path().apply {
                moveTo(headCenter.x - rx * 1.3f, headCenter.y - ry * 0.65f)
                quadraticTo(headCenter.x, headCenter.y - ry * 0.8f, headCenter.x + rx * 1.3f, headCenter.y - ry * 0.65f)
                quadraticTo(headCenter.x, headCenter.y - ry * 0.5f, headCenter.x - rx * 1.3f, headCenter.y - ry * 0.65f)
                close()
            }
            drawPath(brim, color.copy(red = color.red * 0.8f, green = color.green * 0.8f, blue = color.blue * 0.8f))
        }
    }
}

// ==========================================
// LEGACY HALF BODY DRAWING ENGINE
// ==========================================
private fun DrawScope.drawHalfBodyAvatar(
    width: Float,
    height: Float,
    config: AvatarConfig,
    action: String,
    isSpeaking: Boolean,
    speechCycle: Float,
    waveRotation: Float,
    blinkProgress: Float,
    skinColor: Color,
    hairColor: Color,
    clothingColor: Color,
    accessoryColor: Color
) {
    // 1. Draw Body/Shoulders and Clothing
    drawBodyHalfBody(width, height, config.clothingStyle, clothingColor, skinColor)

    // 2. Draw Ears
    val earRadius = width * 0.07f
    drawCircle(skinColor, radius = earRadius, center = Offset(width * 0.28f, height * 0.45f))
    drawCircle(skinColor, radius = earRadius, center = Offset(width * 0.72f, height * 0.45f))

    if (config.accessory.lowercase() == "earrings") {
        drawCircle(accessoryColor, radius = width * 0.02f, center = Offset(width * 0.27f, height * 0.5f))
        drawCircle(accessoryColor, radius = width * 0.02f, center = Offset(width * 0.73f, height * 0.5f))
    }

    // 3. Draw Head/Face
    val faceRadiusX = width * 0.22f
    val faceRadiusY = width * 0.26f
    val headCenter = Offset(width / 2f, height * 0.44f)
    drawOval(
        color = skinColor,
        topLeft = Offset(headCenter.x - faceRadiusX, headCenter.y - faceRadiusY),
        size = Size(faceRadiusX * 2f, faceRadiusY * 2f)
    )

    // Cheek blush
    if (config.eyeStyle.lowercase() == "cute" || config.gender.lowercase() == "kids") {
        drawCircle(Color(0xFFFF8A80), radius = width * 0.03f, center = Offset(width * 0.4f, height * 0.48f), alpha = 0.5f)
        drawCircle(Color(0xFFFF8A80), radius = width * 0.03f, center = Offset(width * 0.6f, height * 0.48f), alpha = 0.5f)
    }

    // 4. Draw Hair
    drawHair(width, height, config.hairStyle, hairColor, headCenter, faceRadiusX, faceRadiusY)

    // 5. Draw Eyes
    val eyeY = height * 0.42f
    val leftEyeX = width * 0.42f
    val rightEyeX = width * 0.58f
    val eyeWidth = width * 0.04f
    val eyeHeight = width * 0.05f

    val isBlinking = action.lowercase() == "blink" || blinkProgress > 0.8f

    if (isBlinking) {
        drawLine(Color.Black, start = Offset(leftEyeX - eyeWidth, eyeY), end = Offset(leftEyeX + eyeWidth, eyeY), strokeWidth = 5f)
        drawLine(Color.Black, start = Offset(rightEyeX - eyeWidth, eyeY), end = Offset(rightEyeX + eyeWidth, eyeY), strokeWidth = 5f)
    } else {
        when (config.eyeStyle.lowercase()) {
            "cute" -> {
                drawCircle(Color.Black, radius = eyeHeight * 1.2f, center = Offset(leftEyeX, eyeY))
                drawCircle(Color.Black, radius = eyeHeight * 1.2f, center = Offset(rightEyeX, eyeY))
                drawCircle(Color.White, radius = eyeHeight * 0.4f, center = Offset(leftEyeX - 3f, eyeY - 3f))
                drawCircle(Color.White, radius = eyeHeight * 0.4f, center = Offset(rightEyeX - 3f, eyeY - 3f))
            }
            "cool" -> {
                val leftPath = Path().apply {
                    moveTo(leftEyeX - eyeWidth * 1.2f, eyeY + 2f)
                    lineTo(leftEyeX + eyeWidth * 1.2f, eyeY - 3f)
                    lineTo(leftEyeX + eyeWidth * 0.8f, eyeY + 5f)
                    close()
                }
                val rightPath = Path().apply {
                    moveTo(rightEyeX - eyeWidth * 1.2f, eyeY - 3f)
                    lineTo(rightEyeX + eyeWidth * 1.2f, eyeY + 2f)
                    lineTo(rightEyeX - width * 0.01f, eyeY + 5f)
                    close()
                }
                drawPath(leftPath, Color.Black)
                drawPath(rightPath, Color.Black)
            }
            "manga" -> {
                drawOval(Color.Black, topLeft = Offset(leftEyeX - eyeWidth, eyeY - eyeHeight), size = Size(eyeWidth * 2f, eyeHeight * 2f))
                drawOval(Color.Black, topLeft = Offset(rightEyeX - eyeWidth, eyeY - eyeHeight), size = Size(eyeWidth * 2f, eyeHeight * 2f))
                drawCircle(Color.White, radius = 4f, center = Offset(leftEyeX - 2f, eyeY - 4f))
                drawCircle(Color.White, radius = 4f, center = Offset(rightEyeX - 2f, eyeY - 4f))
            }
            else -> {
                drawOval(Color.Black, topLeft = Offset(leftEyeX - eyeWidth * 0.8f, eyeY - eyeHeight * 0.8f), size = Size(eyeWidth * 1.6f, eyeHeight * 1.6f))
                drawOval(Color.Black, topLeft = Offset(rightEyeX - eyeWidth * 0.8f, eyeY - eyeHeight * 0.8f), size = Size(eyeWidth * 1.6f, eyeHeight * 1.6f))
            }
        }
    }

    // Eyebrows
    val browY = eyeY - width * 0.05f
    drawLine(Color.Black, start = Offset(leftEyeX - eyeWidth * 1.2f, browY), end = Offset(leftEyeX + eyeWidth * 0.8f, browY - 3f), strokeWidth = 5f)
    drawLine(Color.Black, start = Offset(rightEyeX - eyeWidth * 0.8f, browY - 3f), end = Offset(rightEyeX + eyeWidth * 1.2f, browY), strokeWidth = 5f)

    // Nose
    drawLine(Color(0x30000000), start = Offset(width / 2f, height * 0.42f), end = Offset(width / 2f, height * 0.46f), strokeWidth = 4f)
    drawLine(Color(0x30000000), start = Offset(width / 2f, height * 0.46f), end = Offset(width * 0.52f, height * 0.46f), strokeWidth = 4f)

    // 6. Draw Mouth
    drawMouthHalfBody(width, height, action, isSpeaking, speechCycle)

    // Beard/Mustache
    if (config.id == "abdur_rahman" || config.id == "kabir" || config.name.contains("কবীর") || config.name.contains("রহমান")) {
        drawOval(Color(0xFF263238), topLeft = Offset(width * 0.46f, height * 0.47f), size = Size(width * 0.08f, width * 0.02f), alpha = 0.85f)
        val beardPath = Path().apply {
            moveTo(width * 0.38f, height * 0.48f)
            lineTo(width * 0.5f, height * 0.55f)
            lineTo(width * 0.62f, height * 0.48f)
            lineTo(width * 0.58f, height * 0.58f)
            lineTo(width * 0.42f, height * 0.58f)
            close()
        }
        drawPath(beardPath, Color(0xFF263238), alpha = 0.9f)
    }

    // 7. Draw Accessories
    drawAccessoryHalfBody(width, height, config.accessory, accessoryColor)

    // 8. Draw Animated Arm
    if (action.lowercase() == "wave" || action.lowercase() == "hand wave") {
        withTransform({
            translate(left = width * 0.22f, top = height * 0.65f)
            rotate(waveRotation, pivot = Offset(0f, 0f))
        }) {
            drawRoundRect(
                color = clothingColor,
                topLeft = Offset(-width * 0.05f, 0f),
                size = Size(width * 0.09f, height * 0.18f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            drawCircle(skinColor, radius = width * 0.05f, center = Offset(0f, height * 0.18f))
        }
    }
}

private fun DrawScope.drawBodyHalfBody(width: Float, height: Float, style: String, color: Color, skinColor: Color) {
    val shoulderWidth = width * 0.54f
    val bodyTop = height * 0.55f
    val bodyHeight = height * 0.45f

    val neckColor = Color(
        red = (skinColor.red * 0.84f).coerceIn(0f, 1f),
        green = (skinColor.green * 0.84f).coerceIn(0f, 1f),
        blue = (skinColor.blue * 0.84f).coerceIn(0f, 1f),
        alpha = skinColor.alpha
    )

    drawRect(
        color = neckColor,
        topLeft = Offset(width * 0.45f, bodyTop - height * 0.06f),
        size = Size(width * 0.1f, height * 0.08f)
    )

    val bodyPath = Path().apply {
        moveTo(width / 2f - shoulderWidth / 2f, bodyTop + bodyHeight)
        lineTo(width / 2f - shoulderWidth / 2f + 10f, bodyTop + 20f)
        quadraticTo(width / 2f, bodyTop, width / 2f + shoulderWidth / 2f - 10f, bodyTop + 20f)
        lineTo(width / 2f + shoulderWidth / 2f, bodyTop + bodyHeight)
        close()
    }
    drawPath(bodyPath, color)

    when (style.lowercase()) {
        "panjabi" -> {
            val collarPath = Path().apply {
                moveTo(width * 0.43f, bodyTop)
                lineTo(width * 0.5f, bodyTop + 15f)
                lineTo(width * 0.57f, bodyTop)
                lineTo(width * 0.53f, bodyTop - 15f)
                lineTo(width * 0.47f, bodyTop - 15f)
                close()
            }
            drawPath(collarPath, color.copy(red = color.red * 0.9f, green = color.green * 0.9f, blue = color.blue * 0.9f))
            drawLine(Color(0xFFBCAAA4), start = Offset(width / 2f, bodyTop + 15f), end = Offset(width / 2f, bodyTop + 75f), strokeWidth = 5f)
            drawCircle(Color(0xFFFFD700), radius = 3f, center = Offset(width / 2f, bodyTop + 30f))
            drawCircle(Color(0xFFFFD700), radius = 3f, center = Offset(width / 2f, bodyTop + 50f))
            drawCircle(Color(0xFFFFD700), radius = 3f, center = Offset(width / 2f, bodyTop + 70f))
        }
        "saree" -> {
            val palluPath = Path().apply {
                moveTo(width * 0.32f, bodyTop + 25f)
                quadraticTo(width * 0.45f, bodyTop + 10f, width * 0.52f, bodyTop + 60f)
                lineTo(width * 0.42f, bodyTop + bodyHeight)
                lineTo(width * 0.28f, bodyTop + bodyHeight)
                close()
            }
            drawPath(palluPath, Color(0xFFC2185B))
            drawLine(Color(0xFFFFD700), start = Offset(width * 0.32f, bodyTop + 25f), end = Offset(width * 0.42f, bodyTop + bodyHeight), strokeWidth = 6f)
        }
        "suit" -> {
            val shirtPath = Path().apply {
                moveTo(width * 0.46f, bodyTop)
                lineTo(width * 0.54f, bodyTop)
                lineTo(width * 0.5f, bodyTop + 55f)
                close()
            }
            drawPath(shirtPath, Color.White)
            val tiePath = Path().apply {
                moveTo(width * 0.49f, bodyTop + 10f)
                lineTo(width * 0.51f, bodyTop + 10f)
                lineTo(width * 0.52f, bodyTop + 45f)
                lineTo(width * 0.5f, bodyTop + 55f)
                lineTo(width * 0.48f, bodyTop + 45f)
                close()
            }
            drawPath(tiePath, Color(0xFFD32F2F))
            val leftLapel = Path().apply {
                moveTo(width / 2f - shoulderWidth / 2f + 10f, bodyTop + 20f)
                lineTo(width * 0.45f, bodyTop)
                lineTo(width * 0.45f, bodyTop + 30f)
                lineTo(width * 0.5f, bodyTop + 60f)
                lineTo(width * 0.42f, bodyTop + 60f)
                close()
            }
            val rightLapel = Path().apply {
                moveTo(width / 2f + shoulderWidth / 2f - 10f, bodyTop + 20f)
                lineTo(width * 0.55f, bodyTop)
                lineTo(width * 0.55f, bodyTop + 30f)
                lineTo(width * 0.5f, bodyTop + 60f)
                lineTo(width * 0.58f, bodyTop + 60f)
                close()
            }
            drawPath(leftLapel, Color(0xFF1E293B))
            drawPath(rightLapel, Color(0xFF1E293B))
        }
        "hoodie" -> {
            drawCircle(color, radius = width * 0.08f, center = Offset(width / 2f, bodyTop + 10f))
            drawLine(Color.White, start = Offset(width * 0.48f, bodyTop + 10f), end = Offset(width * 0.48f, bodyTop + 45f), strokeWidth = 3f)
            drawLine(Color.White, start = Offset(width * 0.52f, bodyTop + 10f), end = Offset(width * 0.52f, bodyTop + 45f), strokeWidth = 3f)
            drawCircle(Color.White, radius = 5f, center = Offset(width * 0.48f, bodyTop + 45f))
            drawCircle(Color.White, radius = 5f, center = Offset(width * 0.52f, bodyTop + 45f))
        }
        else -> {
            drawCircle(Color(0xFF455A64), radius = width * 0.08f, center = Offset(width / 2f, bodyTop), alpha = 0.3f)
        }
    }
}

private fun DrawScope.drawHair(
    width: Float, height: Float, style: String, color: Color,
    headCenter: Offset, rx: Float, ry: Float
) {
    val hairPath = Path()
    when (style.lowercase()) {
        "crop", "short crop", "short" -> {
            hairPath.moveTo(headCenter.x - rx - 5f, headCenter.y - 10f)
            hairPath.quadraticTo(headCenter.x - rx, headCenter.y - ry - 15f, headCenter.x, headCenter.y - ry - 20f)
            hairPath.quadraticTo(headCenter.x + rx, headCenter.y - ry - 15f, headCenter.x + rx + 5f, headCenter.y - 10f)
            hairPath.lineTo(headCenter.x + rx, headCenter.y - ry * 0.3f)
            hairPath.lineTo(headCenter.x + rx - 10f, headCenter.y - ry * 0.5f)
            hairPath.quadraticTo(headCenter.x, headCenter.y - ry * 0.8f, headCenter.x - rx + 10f, headCenter.y - ry * 0.5f)
            hairPath.lineTo(headCenter.x - rx, headCenter.y - ry * 0.3f)
            hairPath.close()
            drawPath(hairPath, color)
        }
        "long flow" -> {
            hairPath.moveTo(headCenter.x - rx - 10f, headCenter.y + ry * 0.5f)
            hairPath.quadraticTo(headCenter.x - rx - 15f, headCenter.y - ry - 20f, headCenter.x, headCenter.y - ry - 25f)
            hairPath.quadraticTo(headCenter.x + rx + 15f, headCenter.y - ry - 20f, headCenter.x + rx + 10f, headCenter.y + ry * 0.5f)
            hairPath.lineTo(headCenter.x + rx + 18f, headCenter.y + ry * 1.5f)
            hairPath.quadraticTo(headCenter.x + rx * 0.8f, headCenter.y + ry * 1.2f, headCenter.x + rx * 0.8f, headCenter.y)
            hairPath.quadraticTo(headCenter.x, headCenter.y - ry * 0.5f, headCenter.x - rx * 0.8f, headCenter.y)
            hairPath.quadraticTo(headCenter.x - rx * 0.8f, headCenter.y + ry * 1.2f, headCenter.x - rx - 18f, headCenter.y + ry * 1.5f)
            hairPath.close()
            drawPath(hairPath, color)
        }
        "bangs" -> {
            hairPath.moveTo(headCenter.x - rx - 8f, headCenter.y - 5f)
            hairPath.quadraticTo(headCenter.x - rx, headCenter.y - ry - 22f, headCenter.x, headCenter.y - ry - 24f)
            hairPath.quadraticTo(headCenter.x + rx, headCenter.y - ry - 22f, headCenter.x + rx + 8f, headCenter.y - 5f)
            hairPath.lineTo(headCenter.x + rx, headCenter.y + ry * 0.4f)
            hairPath.lineTo(headCenter.x + rx * 0.5f, headCenter.y - ry * 0.2f)
            hairPath.lineTo(headCenter.x, headCenter.y - ry * 0.1f)
            hairPath.lineTo(headCenter.x - rx * 0.5f, headCenter.y - ry * 0.2f)
            hairPath.lineTo(headCenter.x - rx, headCenter.y + ry * 0.4f)
            hairPath.close()
            drawPath(hairPath, color)
        }
        "modern spikes" -> {
            hairPath.moveTo(headCenter.x - rx - 5f, headCenter.y - 10f)
            hairPath.lineTo(headCenter.x - rx - 15f, headCenter.y - ry - 5f)
            hairPath.lineTo(headCenter.x - rx * 0.7f, headCenter.y - ry)
            hairPath.lineTo(headCenter.x - rx * 0.5f, headCenter.y - ry - 25f)
            hairPath.lineTo(headCenter.x, headCenter.y - ry - 15f)
            hairPath.lineTo(headCenter.x + rx * 0.5f, headCenter.y - ry - 25f)
            hairPath.lineTo(headCenter.x + rx * 0.7f, headCenter.y - ry)
            hairPath.lineTo(headCenter.x + rx + 15f, headCenter.y - ry - 5f)
            hairPath.lineTo(headCenter.x + rx + 5f, headCenter.y - 10f)
            hairPath.close()
            drawPath(hairPath, color)
        }
        "curly" -> {
            drawCircle(color, radius = rx * 0.4f, center = Offset(headCenter.x - rx, headCenter.y - ry * 0.5f))
            drawCircle(color, radius = rx * 0.5f, center = Offset(headCenter.x - rx * 0.8f, headCenter.y - ry))
            drawCircle(color, radius = rx * 0.5f, center = Offset(headCenter.x, headCenter.y - ry * 1.2f))
            drawCircle(color, radius = rx * 0.5f, center = Offset(headCenter.x + rx * 0.8f, headCenter.y - ry))
            drawCircle(color, radius = rx * 0.4f, center = Offset(headCenter.x + rx, headCenter.y - ry * 0.5f))
        }
        "bald" -> {}
        else -> {
            hairPath.moveTo(headCenter.x - rx - 4f, headCenter.y - 15f)
            hairPath.quadraticTo(headCenter.x, headCenter.y - ry - 18f, headCenter.x + rx + 4f, headCenter.y - 15f)
            hairPath.quadraticTo(headCenter.x, headCenter.y - ry * 0.4f, headCenter.x - rx, headCenter.y - 15f)
            hairPath.close()
            drawPath(hairPath, color)
        }
    }
}

private fun DrawScope.drawMouthHalfBody(width: Float, height: Float, action: String, isSpeaking: Boolean, speechCycle: Float) {
    val mouthY = height * 0.49f
    val mouthCenterX = width / 2f
    val mouthWidth = width * 0.05f

    if (isSpeaking) {
        val openFactor = 5f + speechCycle * 10f
        drawOval(
            color = Color(0xFFD32F2F),
            topLeft = Offset(mouthCenterX - mouthWidth, mouthY - openFactor / 2f),
            size = Size(mouthWidth * 2f, openFactor)
        )
    } else {
        when (action.lowercase()) {
            "smile", "laugh" -> {
                val path = Path().apply {
                    moveTo(mouthCenterX - mouthWidth * 1.2f, mouthY - 3f)
                    quadraticTo(mouthCenterX, mouthY + 12f, mouthCenterX + mouthWidth * 1.2f, mouthY - 3f)
                    if (action.lowercase() == "laugh") {
                        lineTo(mouthCenterX + mouthWidth * 0.8f, mouthY + 15f)
                        lineTo(mouthCenterX - mouthWidth * 0.8f, mouthY + 15f)
                        close()
                    }
                }
                if (action.lowercase() == "laugh") {
                    drawPath(path, Color(0xFFD32F2F))
                    drawLine(Color.White, start = Offset(mouthCenterX - mouthWidth, mouthY + 1f), end = Offset(mouthCenterX + mouthWidth, mouthY + 1f), strokeWidth = 3f)
                } else {
                    drawPath(path, Color(0xFFD32F2F), style = Stroke(width = 5f))
                }
            }
            "surprised" -> {
                drawCircle(Color(0xFF37474F), radius = width * 0.035f, center = Offset(mouthCenterX, mouthY + 3f))
            }
            else -> {
                drawLine(Color(0xFFD32F2F), start = Offset(mouthCenterX - mouthWidth, mouthY + 2f), end = Offset(mouthCenterX + mouthWidth, mouthY + 2f), strokeWidth = 4f)
            }
        }
    }
}

private fun DrawScope.drawAccessoryHalfBody(width: Float, height: Float, accessory: String, color: Color) {
    val headY = height * 0.44f
    when (accessory.lowercase()) {
        "glasses" -> {
            val frameRadius = width * 0.05f
            val leftFrameCenter = Offset(width * 0.41f, height * 0.42f)
            val rightFrameCenter = Offset(width * 0.59f, height * 0.42f)

            drawCircle(Color.Black, radius = frameRadius, center = leftFrameCenter, style = Stroke(width = 4f))
            drawCircle(Color.Black, radius = frameRadius, center = rightFrameCenter, style = Stroke(width = 4f))
            drawLine(Color.Black, start = Offset(width * 0.46f, height * 0.42f), end = Offset(width * 0.54f, height * 0.42f), strokeWidth = 5f)
            drawLine(Color.Black, start = Offset(width * 0.36f, height * 0.42f), end = Offset(width * 0.29f, height * 0.44f), strokeWidth = 4f)
            drawLine(Color.Black, start = Offset(width * 0.64f, height * 0.42f), end = Offset(width * 0.71f, height * 0.44f), strokeWidth = 4f)
        }
        "hat" -> {
            val hatPath = Path().apply {
                moveTo(width * 0.23f, headY - width * 0.18f)
                lineTo(width * 0.77f, headY - width * 0.18f)
                quadraticTo(width / 2f, headY - width * 0.38f, width * 0.23f, headY - width * 0.18f)
                close()
            }
            drawPath(hatPath, color)
            val brimPath = Path().apply {
                moveTo(width * 0.18f, headY - width * 0.16f)
                quadraticTo(width / 2f, headY - width * 0.19f, width * 0.82f, headY - width * 0.16f)
                quadraticTo(width / 2f, headY - width * 0.12f, width * 0.18f, headY - width * 0.16f)
                close()
            }
            drawPath(brimPath, color.copy(red = color.red * 0.8f, green = color.green * 0.8f, blue = color.blue * 0.8f))
        }
        "watch" -> {
            drawRoundRect(Color(0xFF37474F), topLeft = Offset(width * 0.76f, height * 0.85f), size = Size(width * 0.08f, 15f), cornerRadius = CornerRadius(5f, 5f))
            drawCircle(color, radius = width * 0.03f, center = Offset(width * 0.8f, height * 0.86f))
        }
    }
}

private fun parseColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color.Gray
    }
}
