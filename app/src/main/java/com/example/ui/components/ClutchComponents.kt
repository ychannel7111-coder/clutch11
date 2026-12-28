package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppTab
import com.example.data.ToastMessage
import com.example.data.ToastType
import com.example.data.UserProfile
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.BrandOrangeGlow
import com.example.ui.theme.BrandOrangeLight
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Red400
import com.example.ui.theme.Red500
import com.example.ui.theme.Red950
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Surface950
import com.example.ui.theme.Zinc100
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc700
import com.example.ui.theme.Zinc800
import java.text.NumberFormat
import java.util.Locale

fun formatNumber(value: Int): String = NumberFormat.getNumberInstance(Locale.US).format(value)

@Composable
fun ClutchLogo(modifier: Modifier = Modifier.size(30.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val hex = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.89f, h * 0.26f)
            lineTo(w * 0.89f, h * 0.74f)
            lineTo(w * 0.5f, h * 0.94f)
            lineTo(w * 0.11f, h * 0.74f)
            lineTo(w * 0.11f, h * 0.26f)
            close()
        }
        drawPath(hex, color = Surface850)
        drawPath(hex, color = BrandOrange, style = Stroke(width = w * 0.06f))

        val leftBlade = Path().apply {
            moveTo(w * 0.36f, h * 0.33f)
            lineTo(w * 0.47f, h * 0.25f)
            lineTo(w * 0.47f, h * 0.75f)
            lineTo(w * 0.36f, h * 0.67f)
            close()
        }
        drawPath(leftBlade, color = BrandOrange)

        val rightBlade = Path().apply {
            moveTo(w * 0.55f, h * 0.33f)
            lineTo(w * 0.66f, h * 0.25f)
            lineTo(w * 0.66f, h * 0.75f)
            lineTo(w * 0.55f, h * 0.67f)
            close()
        }
        drawPath(rightBlade, color = Color.White)

        drawCircle(
            color = BrandOrange,
            radius = w * 0.06f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
    }
}

@Composable
fun CoinIcon(modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = BrandOrange.copy(alpha = 0.2f), radius = r * 0.9f, center = c)
        drawCircle(color = BrandOrange, radius = r * 0.82f, center = c, style = Stroke(width = r * 0.16f))
        // Vertical stem
        drawLine(
            color = BrandOrangeLight,
            start = Offset(c.x, c.y - r * 0.48f),
            end = Offset(c.x, c.y + r * 0.48f),
            strokeWidth = r * 0.14f,
            cap = StrokeCap.Round
        )
        // S-curve
        val sPath = Path().apply {
            moveTo(c.x + r * 0.22f, c.y - r * 0.22f)
            cubicTo(
                c.x + r * 0.18f, c.y - r * 0.38f,
                c.x - r * 0.26f, c.y - r * 0.34f,
                c.x - r * 0.22f, c.y - r * 0.06f
            )
            cubicTo(
                c.x - r * 0.18f, c.y + r * 0.1f,
                c.x + r * 0.26f, c.y + r * 0.02f,
                c.x + r * 0.22f, c.y + r * 0.24f
            )
            cubicTo(
                c.x + r * 0.18f, c.y + r * 0.38f,
                c.x - r * 0.18f, c.y + r * 0.36f,
                c.x - r * 0.22f, c.y + r * 0.2f
            )
        }
        drawPath(sPath, color = BrandOrangeLight, style = Stroke(width = r * 0.14f, cap = StrokeCap.Round))
    }
}

@Composable
fun PulsingDot(color: Color = BrandOrange, size: Dp = 7.dp) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .alpha(alpha)
            .background(color, CircleShape)
    )
}

@Composable
fun ClutchTopHeader(
    currentUser: UserProfile,
    isSelfBanned: Boolean,
    activeTab: AppTab,
    unreadNotifs: Int,
    pendingAdminAlerts: Int,
    onLogoClick: () -> Unit,
    onNotifClick: () -> Unit,
    onAdminClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val showAdmin = currentUser.role == "admin"
    val initial = currentUser.ign.firstOrNull()?.uppercaseChar()?.toString() ?: "C"

    Surface(
        color = Surface900.copy(alpha = 0.96f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onLogoClick)
                        .padding(end = 4.dp)
                        .testTag("header_logo_button")
                ) {
                    ClutchLogo(modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White)) { append("CLUTCH") }
                                withStyle(SpanStyle(color = BrandOrange)) { append("11") }
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                letterSpacing = 1.2.sp,
                                lineHeight = 18.sp
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "BGMI ESPORTS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                letterSpacing = 1.4.sp,
                                color = Zinc400
                            ),
                            maxLines = 1
                        )
                    }
                }

                // Right actions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Notifications button (48dp touch target)
                    Box(contentAlignment = Alignment.Center) {
                        IconButton(
                            onClick = onNotifClick,
                            modifier = Modifier.testTag("header_notif_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Surface800, RoundedCornerShape(10.dp))
                                    .border(1.dp, Zinc700.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Zinc300,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (unreadNotifs > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-10).dp, y = 10.dp)
                            ) { PulsingDot(BrandOrange, 7.dp) }
                        }
                    }

                    if (showAdmin) {
                        Box(contentAlignment = Alignment.Center) {
                            IconButton(
                                onClick = onAdminClick,
                                modifier = Modifier.testTag("header_admin_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (activeTab == AppTab.ADMIN) BrandOrange else Surface800,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (activeTab == AppTab.ADMIN) BrandOrange else Zinc700.copy(alpha = 0.7f),
                                            RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (activeTab == AppTab.ADMIN) Icons.Rounded.Shield else Icons.Outlined.Shield,
                                        contentDescription = "Admin dashboard",
                                        tint = if (activeTab == AppTab.ADMIN) Color.White else Zinc300,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (pendingAdminAlerts > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-10).dp, y = 10.dp)
                                ) { PulsingDot(Amber400, 7.dp) }
                            }
                        }
                    }

                    // Coins pill
                    Surface(
                        color = Surface800,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onCoinsClick)
                            .testTag("header_coins_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            CoinIcon(modifier = Modifier.size(16.dp))
                            Text(
                                text = formatNumber(currentUser.coins),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontSize = 13.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    // Avatar button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onProfileClick)
                            .testTag("header_profile_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        val avatarBrush = when {
                            isSelfBanned -> Brush.linearGradient(listOf(Red500, Red950))
                            currentUser.isPro -> Brush.linearGradient(listOf(Amber400, BrandOrange))
                            else -> Brush.linearGradient(listOf(BrandOrange, Color(0xFFC2410C)))
                        }
                        val borderColor = when {
                            isSelfBanned -> Red400
                            currentUser.isPro -> Amber300
                            else -> BrandOrange.copy(alpha = 0.5f)
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(avatarBrush, CircleShape)
                                .border(2.dp, borderColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = if (currentUser.isPro && !isSelfBanned) Color.Black else Color.White,
                                    fontSize = 13.sp
                                )
                            )
                        }
                        if (currentUser.isPro && !isSelfBanned) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-2).dp, y = (-4).dp)
                                    .background(Amber400, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "PRO",
                                    color = Color.Black,
                                    fontSize = 6.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 7.sp
                                )
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Zinc800.copy(alpha = 0.85f))
            )
        }
    }
}

@Composable
fun SponsorBottomBanner(
    text: String,
    onRemoveAdsClick: () -> Unit
) {
    Surface(
        color = Surface850.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        border = BorderStroke(1.dp, Zinc800),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Surface800, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "AD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Zinc300,
                            fontSize = 9.sp
                        )
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "Remove Ads (PRO)",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BrandOrange,
                    fontSize = 10.sp
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onRemoveAdsClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("sponsor_remove_ads_button")
            )
        }
    }
}

private data class NavTabItem(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badge: Int = 0
)

@Composable
fun ClutchBottomNav(
    activeTab: AppTab,
    joinedMatchesCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    val items = listOf(
        NavTabItem(AppTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
        NavTabItem(AppTab.MY_MATCHES, Icons.Rounded.GpsFixed, Icons.Outlined.GpsFixed, joinedMatchesCount),
        NavTabItem(AppTab.REWARDS, Icons.Rounded.CardGiftcard, Icons.Outlined.CardGiftcard),
        NavTabItem(AppTab.LEADERBOARD, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
        NavTabItem(AppTab.PROFILE, Icons.Rounded.Person, Icons.Outlined.Person)
    )

    Surface(
        color = Surface900.copy(alpha = 0.98f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Zinc800)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = activeTab == item.tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(item.tab) }
                            .testTag("nav_${item.tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .width(30.dp)
                                    .height(3.dp)
                                    .background(
                                        BrandOrange,
                                        RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)
                                    )
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.tab.label,
                                    tint = if (isSelected) BrandOrange else Zinc400,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (item.badge > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 8.dp, y = (-4).dp)
                                            .background(BrandOrange, CircleShape)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = item.badge.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 10.sp
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = item.tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) BrandOrange else Zinc400,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToastOverlay(toast: ToastMessage?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = toast != null,
        enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        if (toast != null) {
            val (bg, border, dot) = when (toast.type) {
                ToastType.ERROR -> Triple(Red950.copy(alpha = 0.96f), Red500.copy(alpha = 0.7f), Red400)
                ToastType.INFO -> Triple(Surface800.copy(alpha = 0.97f), Zinc500, Zinc300)
                ToastType.SUCCESS -> Triple(Surface800.copy(alpha = 0.97f), BrandOrange, BrandOrange)
            }
            Surface(
                color = bg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, border),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(12.dp, RoundedCornerShape(14.dp), ambientColor = BrandOrangeGlow)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(dot, CircleShape)
                    )
                    Text(
                        text = toast.message,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (toast.type == ToastType.ERROR) Color(0xFFFEE2E2) else Color.White,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun clutchTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Surface950,
    unfocusedContainerColor = Surface950,
    disabledContainerColor = Surface900,
    focusedIndicatorColor = BrandOrange,
    unfocusedIndicatorColor = Zinc700,
    focusedTextColor = Color.White,
    unfocusedTextColor = Zinc100,
    cursorColor = BrandOrange,
    focusedPlaceholderColor = Zinc500,
    unfocusedPlaceholderColor = Zinc500,
    focusedLabelColor = BrandOrange,
    unfocusedLabelColor = Zinc400
)

@Composable
fun primaryBrandButtonColors() = ButtonDefaults.buttonColors(
    containerColor = BrandOrange,
    contentColor = Color.White,
    disabledContainerColor = Zinc800,
    disabledContentColor = Zinc500
)

@Composable
fun StatusPill(text: String, bg: Color, border: Color, textColor: Color) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = textColor,
                fontSize = 10.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

fun statusColorTriple(status: String): Triple<Color, Color, Color> = when (status.uppercase(Locale.US)) {
    "LIVE" -> Triple(Red500.copy(alpha = 0.16f), Red500.copy(alpha = 0.45f), Red400)
    "COMPLETED", "DELIVERED", "APPROVED" -> Triple(Emerald400.copy(alpha = 0.15f), Emerald400.copy(alpha = 0.45f), Emerald400)
    "REJECTED", "BANNED" -> Triple(Red500.copy(alpha = 0.15f), Red500.copy(alpha = 0.45f), Red400)
    "PENDING", "OPEN" -> Triple(Amber400.copy(alpha = 0.16f), Amber400.copy(alpha = 0.45f), Amber300)
    else -> Triple(BrandOrangeDim, BrandOrange.copy(alpha = 0.4f), BrandOrange)
}

fun compactButtonPadding() = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
