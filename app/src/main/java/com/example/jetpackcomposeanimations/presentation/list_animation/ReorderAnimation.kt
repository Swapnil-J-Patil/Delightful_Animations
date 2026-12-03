package com.example.jetpackcomposeanimations.presentation.list_animation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import java.util.UUID


// MARK: - Model


data class InteractiveCard(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String,
    val category: String,
    val statusText: String,
    val icon: String,
    val colors: List<Color>,
    val shadowColor: Color
)

private fun defaultCards() = listOf(

    InteractiveCard(
        title = "Electric Sapphire",
        subtitle = "Global multi-currency digital vault",
        category = "Finance",
        statusText = "$8,420.50",
        icon = "💳",
        colors = listOf(
            Color(0xFF1F66F2),
            Color(0xFF0DB3F2)
        ),
        shadowColor = Color(0xFF1976FF)
    ),

    InteractiveCard(
        title = "Sunset Coral",
        subtitle = "Automated climate & mood lighting",
        category = "Smart Home",
        statusText = "6 Active",
        icon = "🏠",
        colors = listOf(
            Color(0xFFFF5940),
            Color(0xFFF02E8C)
        ),
        shadowColor = Color(0xFFFF453A)
    ),

    InteractiveCard(
        title = "Emerald Forest",
        subtitle = "Daily cardio & recovery tracking",
        category = "Health",
        statusText = "98% Score",
        icon = "❤️",
        colors = listOf(
            Color(0xFF15BF73),
            Color(0xFF008080)
        ),
        shadowColor = Color(0xFF10B981)
    ),

    InteractiveCard(
        title = "Royal Amethyst",
        subtitle = "Encrypted zero-knowledge synchronization",
        category = "Cloud",
        statusText = "256 GB Free",
        icon = "☁️",
        colors = listOf(
            Color(0xFF9145ED),
            Color(0xFF5926BF)
        ),
        shadowColor = Color(0xFF9333EA)
    ),

    InteractiveCard(
        title = "Golden Amber",
        subtitle = "Spatial audio lossless studio mastering",
        category = "Audio",
        statusText = "Lossless",
        icon = "🎧",
        colors = listOf(
            Color(0xFFF9A825),
            Color(0xFFE65B08)
        ),
        shadowColor = Color(0xFFF59E0B)
    ),

    InteractiveCard(
        title = "Cyberpunk Neon",
        subtitle = "Hardware biometric key & passkeys",
        category = "Security",
        statusText = "FIDO2 Active",
        icon = "🔐",
        colors = listOf(
            Color(0xFFD91AB3),
            Color(0xFF4033D9)
        ),
        shadowColor = Color(0xFFC026D3)
    ),

    InteractiveCard(
        title = "Lagoon Teal",
        subtitle = "Distributed edge neural agent runtime",
        category = "AI Engine",
        statusText = "120 t/s",
        icon = "⚡",
        colors = listOf(
            Color(0xFF14B8A6),
            Color(0xFF08718A)
        ),
        shadowColor = Color(0xFF0D9488)
    ),
    InteractiveCard(
        title = "Royal Amethyst",
        subtitle = "Encrypted zero-knowledge synchronization",
        category = "Cloud",
        statusText = "256 GB Free",
        icon = "☁️",
        colors = listOf(
            Color(0xFF9145ED),
            Color(0xFF5926BF)
        ),
        shadowColor = Color(0xFF9333EA)
    ),

    InteractiveCard(
        title = "Golden Amber",
        subtitle = "Spatial audio lossless studio mastering",
        category = "Audio",
        statusText = "Lossless",
        icon = "🎧",
        colors = listOf(
            Color(0xFFF9A825),
            Color(0xFFE65B08)
        ),
        shadowColor = Color(0xFFF59E0B)
    ),

    InteractiveCard(
        title = "Cyberpunk Neon",
        subtitle = "Hardware biometric key & passkeys",
        category = "Security",
        statusText = "FIDO2 Active",
        icon = "🔐",
        colors = listOf(
            Color(0xFFD91AB3),
            Color(0xFF4033D9)
        ),
        shadowColor = Color(0xFFC026D3)
    ),

    InteractiveCard(
        title = "Lagoon Teal",
        subtitle = "Distributed edge neural agent runtime",
        category = "AI Engine",
        statusText = "120 t/s",
        icon = "⚡",
        colors = listOf(
            Color(0xFF14B8A6),
            Color(0xFF08718A)
        ),
        shadowColor = Color(0xFF0D9488)
    )
)
// MARK: - Screen


@Composable
fun ReorderAnimation() {


    var cards by remember { mutableStateOf(defaultCards()) }


    var selectedCardId by remember {
        mutableStateOf<String?>(null)
    }


    var draggingCardId by remember {
        mutableStateOf<String?>(null)
    }


    var dragOffset by remember {
        mutableFloatStateOf(0f)
    }


    var dragCurrentTargetIndex by remember {
        mutableIntStateOf(-1)
    }


    var dragSourceIndex by remember {
        mutableIntStateOf(-1)
    }


    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()


    val cardHeight = 92.dp
    val cardSpacing = 14.dp
    val slotHeight = cardHeight + cardSpacing


    val density = LocalDensity.current
    val slotHeightPx = with(density) {
        slotHeight.toPx()
    }


    val anyCardLifted =
        selectedCardId != null || draggingCardId != null


    // MARK: - Autoscroll during drag
//    LaunchedEffect(dragCurrentTargetIndex) {
//        if (draggingCardId == null || dragCurrentTargetIndex < 0) return@LaunchedEffect
//
//        val visibleItems = listState.layoutInfo.visibleItemsInfo
//        if (visibleItems.isEmpty()) return@LaunchedEffect
//
//        val firstVisible = visibleItems.first().index
//        val lastVisible = visibleItems.last().index
//
//        when {
//            dragCurrentTargetIndex <= firstVisible + 1 ->
//                listState.animateScrollToItem((dragCurrentTargetIndex - 1).coerceAtLeast(0))
//
//            dragCurrentTargetIndex >= lastVisible - 1 ->
//                listState.animateScrollToItem((dragCurrentTargetIndex + 1).coerceAtMost(cards.lastIndex))
//        }
//    }

    fun finishDrag() {
        val source = dragSourceIndex
        val target = dragCurrentTargetIndex


        if (
            source >= 0 &&
            target >= 0 &&
            source != target
        ) {
            cards = cards.toMutableList().apply {
                val temp = this[source]
                this[source] = this[target]
                this[target] = temp
            }


            haptic.performHapticFeedback(
                HapticFeedbackType.TextHandleMove
            )
        }


        draggingCardId = null
        dragSourceIndex = -1
        dragCurrentTargetIndex = -1
        dragOffset = 0f
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1219))
            .clickable(
                interactionSource = remember {
                    MutableInteractionSource()
                },
                indication = null
            ) {
                if (selectedCardId != null) {
                    selectedCardId = null
                }
            }
    ) {


        // MARK: Header


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 22.dp,
                    vertical = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {


            Column(
                modifier = Modifier.weight(1f)
            ) {


                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {


                    Text(
                        text = "Direct Card Swap",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )


                    Spacer(Modifier.width(8.dp))


                    if (
                        dragSourceIndex >= 0 &&
                        dragCurrentTargetIndex >= 0 &&
                        dragSourceIndex != dragCurrentTargetIndex
                    ) {
                        Text(
                            text = "SWAP #${dragSourceIndex + 1} ↔ #${dragCurrentTargetIndex + 1}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    } else if (anyCardLifted) {
                        Text(
                            text = "SELECTED",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }


                Spacer(Modifier.height(4.dp))


                Text(
                    text = "Drag a card over another to swap their positions",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }


            // Shuffle


            Text(
                text = "⤨",
                color = Color.White,
                fontSize = 23.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable {
                        cards = cards.shuffled()
                        selectedCardId = null
                    }
                    .padding(10.dp)
            )


            Spacer(Modifier.width(8.dp))


            // Reset


            Text(
                text = "↺",
                color = Color.White,
                fontSize = 23.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable {
                        cards = defaultCards()
                        selectedCardId = null
                        draggingCardId = null
                        dragOffset = 0f
                        dragSourceIndex = -1
                        dragCurrentTargetIndex = -1
                    }
                    .padding(10.dp)
            )
        }


        // MARK: Card List


        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(cardSpacing)
        ) {


            itemsIndexed(
                items = cards,
                key = { _, card -> card.id }
            ) { index, card ->


                val isSelected =
                    selectedCardId == card.id


                val isDragging =
                    draggingCardId == card.id


                val isLifted =
                    isSelected || isDragging


                val isSwapTarget =
                    draggingCardId != null &&
                            dragCurrentTargetIndex == index &&
                            dragSourceIndex != index


                // Calculate live preview offset.
                val targetOffset = if (isSwapTarget) {
                    (dragSourceIndex - index) * slotHeight.value
                } else {
                    0f
                }


                val animatedTargetOffset by animateFloatAsState(
                    targetValue = targetOffset,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "targetOffset"
                )


                // Scale animation
                val scale by animateFloatAsState(
                    targetValue = when {
                        isDragging -> 1.09f
                        isSelected -> 1.09f
                        isSwapTarget -> 1.03f
                        anyCardLifted -> 0.96f
                        else -> 1f
                    },
                    animationSpec = spring(
                        dampingRatio = 0.68f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "cardScale"
                )


                val alpha by animateFloatAsState(
                    targetValue = when {
                        isLifted || isSwapTarget -> 1f
                        anyCardLifted -> 0.78f
                        else -> 1f
                    },
                    label = "cardAlpha"
                )


                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cardHeight)
                        .zIndex(
                            when {
                                isLifted -> 999f
                                isSwapTarget -> 888f
                                else -> (cards.size - index).toFloat()
                            }
                        )
                        .graphicsLayer {
                            translationY = when {
                                isDragging -> dragOffset
                                isSwapTarget -> animatedTargetOffset *
                                        density.density
                                else -> 0f
                            }


                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha


                            rotationZ = if (isDragging) {
                                (dragOffset / 36f)
                                    .coerceIn(-2.5f, 2.5f)
                            } else {
                                0f
                            }


                            shadowElevation = if (isLifted) {
                                24.dp.toPx()
                            } else {
                                4.dp.toPx()
                            }


                            shape = RoundedCornerShape(22.dp)
                        }
                        .pointerInput(card.id) {
                            detectTapGestures(
                                onTap = {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.TextHandleMove
                                    )


                                    selectedCardId =
                                        if (selectedCardId == card.id) {
                                            null
                                        } else {
                                            card.id
                                        }
                                }
                            )
                        }
                        .pointerInput(card.id, slotHeightPx) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    val source = cards.indexOfFirst {
                                        it.id == card.id
                                    }


                                    if (source >= 0) {
                                        haptic.performHapticFeedback(
                                            HapticFeedbackType.LongPress
                                        )


                                        selectedCardId = card.id
                                        draggingCardId = card.id
                                        dragSourceIndex = source
                                        dragCurrentTargetIndex = source
                                        dragOffset = 0f
                                    }
                                },
                                onDrag = { change, amount ->


                                    change.consume()


                                    if (draggingCardId != card.id) {
                                        return@detectDragGesturesAfterLongPress
                                    }


                                    dragOffset += amount.y


                                    val rawTarget =
                                        dragSourceIndex +
                                                (dragOffset / slotHeightPx)
                                                    .roundToInt()


                                    val newTarget = rawTarget.coerceIn(
                                        0,
                                        cards.lastIndex
                                    )


                                    if (
                                        newTarget !=
                                        dragCurrentTargetIndex
                                    ) {
                                        dragCurrentTargetIndex = newTarget


                                        haptic.performHapticFeedback(
                                            HapticFeedbackType.TextHandleMove
                                        )
                                    }
                                },
                                onDragEnd = {
                                    finishDrag()
                                    selectedCardId = null
                                },
                                onDragCancel = {
                                    finishDrag()
                                    selectedCardId = null
                                }
                            )
                        }
                ) {


                    SwapCardContent(
                        card = card,
                        isLifted = isLifted,
                        isSwapTarget = isSwapTarget
                    )
                }
            }
        }
    }
}


// MARK: - Card UI


@Composable
private fun SwapCardContent(
    card: InteractiveCard,
    isLifted: Boolean,
    isSwapTarget: Boolean
) {


    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(card.colors)
            )
            .padding(horizontal = 18.dp)
            .then(
                Modifier
            )
    ) {


        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {


            Box(
                modifier = Modifier
                    .size(if (isLifted) 50.dp else 46.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isSwapTarget) "⇄" else card.icon,
                    fontSize = if (isLifted) 22.sp else 20.sp
                )
            }


            Spacer(Modifier.width(16.dp))


            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {


                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {


                    Text(
                        text = card.category.uppercase(),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )


                    Text(
                        text = "  •  ",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )


                    Text(
                        text = when {
                            isLifted -> "READY TO SWAP"
                            isSwapTarget -> "SWAP TARGET"
                            else -> card.statusText
                        },
                        color = if (isSwapTarget) {
                            Color.Yellow
                        } else {
                            Color.White
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }


                Text(
                    text = card.title,
                    color = Color.White,
                    fontSize = if (isLifted) 18.sp else 17.sp,
                    fontWeight = FontWeight.Bold
                )


                Text(
                    text = card.subtitle,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }


            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(if (isLifted) 22.dp else 18.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.7f))
                    )
                }
            }
        }


        // Swap target border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .then(
                    Modifier.background(Color.Transparent)
                )
        )
    }
}