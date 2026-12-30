package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.RewardRequest
import com.example.data.UcPack
import com.example.data.UserProfile
import com.example.ui.components.CoinIcon
import com.example.ui.components.StatusPill
import com.example.ui.components.clutchTextFieldColors
import com.example.ui.components.formatNumber
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.components.statusColorTriple
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Purple300
import com.example.ui.theme.Purple500
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc500
import com.example.ui.theme.Zinc700
import com.example.ui.theme.Zinc800
import com.example.utils.AppUpdateHelper

private data class GearDeal(
    val title: String,
    val priceHint: String,
    val subtitle: String,
    val url: String
)

private val DEFAULT_GEAR_DEALS = listOf(
    GearDeal(
        title = "Finger Sleeves",
        priceHint = "Under ₹149",
        subtitle = "Zero-sweat smooth aim",
        url = "https://www.amazon.in/s?k=bgmi+gaming+finger+sleeves"
    ),
    GearDeal(
        title = "Mobile Cooler",
        priceHint = "Under ₹599",
        subtitle = "Zero lag / frame drop",
        url = "https://www.amazon.in/s?k=mobile+gaming+cooling+fan"
    ),
    GearDeal(
        title = "L1/R1 Triggers",
        priceHint = "Under ₹249",
        subtitle = "Instant 4-finger spray",
        url = "https://www.amazon.in/s?k=bgmi+mobile+gaming+triggers"
    ),
    GearDeal(
        title = "Gaming Earphones",
        priceHint = "Under ₹399",
        subtitle = "Clear enemy footsteps",
        url = "https://www.amazon.in/s?k=wired+gaming+earphones+low+latency"
    )
)

@Composable
fun RewardsScreen(
    currentUser: UserProfile,
    ucPacks: List<UcPack>,
    rewardRequests: List<RewardRequest>,
    proPriceINR: Int,
    partnerOfferTitle: String,
    partnerOfferUrl: String,
    onRedeem: (pack: UcPack, playerId: String, onSuccess: () -> Unit) -> Unit,
    onWatchAd: () -> Unit,
    onOpenRefer: () -> Unit,
    onOpenPro: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val openSafeUrl: (String) -> Unit = { url ->
        if (AppUpdateHelper.isValidHttpsUrl(url)) {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
                // Ignore if no browser handler is installed.
            }
        }
    }
    var selectedPack by remember { mutableStateOf<UcPack?>(null) }
    var playerIdInput by remember { mutableStateOf(currentUser.playerId) }

    LaunchedEffect(currentUser.playerId) {
        if (playerIdInput.isBlank()) playerIdInput = currentUser.playerId
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balance Header Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.4f)),
                color = Surface850,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(Surface850, Surface800)))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "AVAILABLE BALANCE",
                            style = MaterialTheme.typography.labelSmall.copy(color = Zinc400)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoinIcon(modifier = Modifier.size(26.dp))
                            Text(
                                text = formatNumber(currentUser.coins),
                                style = MaterialTheme.typography.displayMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "COINS",
                                style = MaterialTheme.typography.labelLarge.copy(color = BrandOrange)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = BrandOrangeDim,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onWatchAd)
                                .testTag("rewards_watch_ad_button")
                        ) {
                            Text(
                                text = "+25 Ad",
                                style = MaterialTheme.typography.labelSmall.copy(color = BrandOrange),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            color = Emerald500.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenRefer)
                                .testTag("rewards_refer_button")
                        ) {
                            Text(
                                text = "+100 Refer",
                                style = MaterialTheme.typography.labelSmall.copy(color = Emerald400),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // UC Packs 2-col Grid
        if (ucPacks.isEmpty()) {
            item {
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No UC packs available right now.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            val rows = ucPacks.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { pack ->
                        UcPackCard(
                            pack = pack,
                            canAfford = currentUser.coins >= pack.coinCost,
                            onRedeemClick = { selectedPack = pack },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // PRO Membership Pass (Zero UC payout cost, high recurring value)
        item {
            Surface(
                color = Surface850,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Purple500.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenPro)
                    .testTag("rewards_pro_pass_card")
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(Purple500.copy(alpha = 0.16f), Surface850)))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Purple500.copy(alpha = 0.22f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "PRO Pass",
                            tint = Purple300,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentUser.isPro) "PRO PASS ACTIVE" else "CLUTCH11 PRO PASS",
                            style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                        )
                        Text(
                            text = "Ad-Free • PRO Crown • Priority Slot Review",
                            style = MaterialTheme.typography.bodySmall.copy(color = Zinc300),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = if (currentUser.isPro) Emerald500.copy(alpha = 0.2f) else Purple500,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (currentUser.isPro) "ON" else "₹$proPriceINR/mo",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (currentUser.isPro) Emerald400 else Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Dynamic Sponsor / Partner Offer (Admin-controlled live URL)
        if (AppUpdateHelper.isValidHttpsUrl(partnerOfferUrl)) {
            item {
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { openSafeUrl(partnerOfferUrl) }
                        .testTag("rewards_partner_offer_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(BrandOrangeDim, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = "Partner Offer",
                                tint = BrandOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = partnerOfferTitle.ifBlank { "Special Partner Deal" },
                                style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Sponsored deal • Tap to check offer",
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open offer",
                            tint = BrandOrange,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // BGMI Pro Gaming Gear (Curated Affiliate Deals)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        tint = BrandOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "BGMI PRO GEAR DEALS",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Zinc300,
                            letterSpacing = 0.8.sp
                        )
                    )
                }
                if (AppUpdateHelper.isValidHttpsUrl(partnerOfferUrl)) {
                    Surface(
                        color = BrandOrangeDim,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { openSafeUrl(partnerOfferUrl) }
                            .testTag("rewards_all_partner_deals_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Top Offer",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BrandOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open top partner offer",
                                tint = BrandOrange,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Affiliate Picks",
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc500)
                    )
                }
            }
        }

        items(DEFAULT_GEAR_DEALS.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { deal ->
                    Surface(
                        color = Surface850,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Zinc800),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { openSafeUrl(deal.url) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = deal.priceHint,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Emerald400,
                                        fontSize = 10.sp
                                    )
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "Open ${deal.title}",
                                    tint = Zinc400,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = deal.title,
                                style = MaterialTheme.typography.titleSmall.copy(color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = deal.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Zinc400,
                                    fontSize = 11.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // My UC Requests History
        item {
            Text(
                text = "MY UC REQUESTS",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Zinc300,
                    letterSpacing = 0.8.sp
                )
            )
        }

        if (rewardRequests.isEmpty()) {
            item {
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No UC redemptions yet.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Zinc400),
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(rewardRequests, key = { it.id }) { req ->
                val (sBg, sBorder, sText) = statusColorTriple(req.status)
                Surface(
                    color = Surface850,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Zinc800),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${req.ucAmount} UC",
                                    style = MaterialTheme.typography.titleSmall.copy(color = Color.White)
                                )
                                Text(
                                    text = "• ID: ${req.playerId}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Zinc500)
                                )
                            }
                            Text(
                                text = req.createdAt,
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400)
                            )
                        }
                        StatusPill(req.status, sBg, sBorder, sText)
                    }
                }
            }
        }
    }

    selectedPack?.let { pack ->
        Dialog(onDismissRequest = { selectedPack = null }) {
            Surface(
                color = Surface850,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Zinc700),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Redeem ${pack.ucAmount} UC",
                            style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                        )
                        IconButton(onClick = { selectedPack = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Zinc400
                            )
                        }
                    }

                    OutlinedTextField(
                        value = playerIdInput,
                        onValueChange = { playerIdInput = it.filter(Char::isDigit).take(12) },
                        label = { Text("8–12 Digit BGMI ID") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = clutchTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_player_id_input")
                    )

                    Button(
                        onClick = {
                            onRedeem(pack, playerIdInput) {
                                selectedPack = null
                            }
                        },
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("redeem_confirm_button")
                    ) {
                        Text(
                            text = "CONFIRM (${formatNumber(pack.coinCost)} COINS)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UcPackCard(
    pack: UcPack,
    canAfford: Boolean,
    onRedeemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.padding(top = 6.dp)) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                1.dp,
                if (pack.popular) BrandOrange.copy(alpha = 0.65f) else Zinc800
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = pack.label,
                        style = MaterialTheme.typography.bodySmall.copy(color = Zinc400),
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${pack.ucAmount}",
                            style = MaterialTheme.typography.displayMedium.copy(color = Color.White)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "UC",
                            style = MaterialTheme.typography.titleSmall.copy(color = BrandOrange),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CoinIcon(modifier = Modifier.size(16.dp))
                        Text(
                            text = "${formatNumber(pack.coinCost)} Coins",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Zinc300)
                        )
                    }
                    Button(
                        onClick = onRedeemClick,
                        enabled = canAfford,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("uc_pack_redeem_${pack.id}")
                    ) {
                        Text(
                            text = if (canAfford) "REDEEM UC" else "NEED COINS",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp)
                        )
                    }
                }
            }
        }
        if (pack.popular) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-12).dp, y = (-8).dp)
                    .background(BrandOrange, RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "POPULAR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontSize = 8.5.sp
                    )
                )
            }
        }
    }
}
