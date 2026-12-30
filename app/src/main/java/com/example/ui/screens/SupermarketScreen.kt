package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.curriculum.CurriculumRepository
import com.example.data.model.ShopItem
import com.example.ui.MainUiState
import com.example.ui.components.DiamondIconCanvas
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DiamondCyan
import com.example.ui.theme.InkDark
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SunshineGold
import com.example.ui.theme.SunshineSoft
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.SupermarketSoft
import com.example.ui.theme.SupermarketTeal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupermarketScreen(
    uiState: MainUiState,
    onAddToCart: (String) -> Unit,
    onRemoveFromCart: (String) -> Unit,
    onCheckout: () -> Unit,
    onBackToMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlocked = uiState.supermarketUnlocked
    val diamonds = uiState.diamondCount
    val remainingXuAfterCart = uiState.xuBalance - uiState.cartTotalXu
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_supermarket)
    } else {
        null
    }

    val colors = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val coinPillBg = if (isDark) SunshineGold.copy(alpha = 0.22f) else SunshineSoft
    val trackBg = if (isDark) SupermarketTeal.copy(alpha = 0.22f) else SupermarketSoft
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (uiState.settings.testModeEnabled && !uiState.hasAllRealDiamonds) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.secondaryContainer,
                        border = BorderStroke(1.5.dp, colors.secondary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.Filled.Science,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Chế độ Test đang mở khóa Siêu Thị để bố mẹ xem trước (kim cương thật của bé vẫn giữ nguyên).",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSecondaryContainer,
                            )
                        }
                    }
                }
            }
            // Supermarket Header Banner
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = colors.surface,
                    border = BorderStroke(2.dp, if (unlocked) SupermarketTeal else SunshineGold),
                    shadowElevation = 3.dp,
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_supermarket,
                                contentDescription = stringResource(R.string.cd_supermarket_banner),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(if (unlocked) 1f else 0.72f),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, InkDark.copy(alpha = 0.65f)),
                                            startY = 90f,
                                        ),
                                    ),
                            )
                            if (!unlocked) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = InkDark.copy(alpha = 0.75f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Lock,
                                            contentDescription = stringResource(R.string.cd_lock),
                                            tint = SunshineYellow,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Đang khóa",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CardWhite,
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.supermarket_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CardWhite,
                                )
                                Text(
                                    text = if (unlocked) {
                                        stringResource(R.string.supermarket_unlocked_hint)
                                    } else {
                                        stringResource(R.string.supermarket_locked_hint)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SunshineYellow,
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    DiamondIconCanvas(unlocked = unlocked, modifier = Modifier.size(22.dp))
                                    Text(
                                        text = "$diamonds / ${CurriculumRepository.TOTAL_DIAMONDS} kim cương",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface,
                                    )
                                }
                                Surface(shape = RoundedCornerShape(50), color = coinPillBg) {
                                    Text(
                                        text = "🪙 ${uiState.xuBalance} xu",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (diamonds.toFloat() / CurriculumRepository.TOTAL_DIAMONDS).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (unlocked) MintSuccess else DiamondCyan,
                                trackColor = trackBg,
                                strokeCap = StrokeCap.Round,
                            )
                            if (!unlocked) {
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = onBackToMap,
                                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("go_collect_diamonds_button"),
                                ) {
                                    Text("Quay về bản đồ săn kim cương!")
                                }
                            }
                        }
                    }
                }
            }

            // Checkout Feedback Message
            if (uiState.lastCheckoutMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.tertiaryContainer,
                        border = BorderStroke(2.dp, MintSuccess),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = uiState.lastCheckoutMessage,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onTertiaryContainer,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            // Active Cart Card when unlocked and non-empty
            if (unlocked && uiState.cart.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colors.surfaceVariant,
                        border = BorderStroke(2.dp, SupermarketTeal),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = SupermarketTeal)
                                    Text(
                                        text = stringResource(R.string.supermarket_cart_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface,
                                    )
                                }
                                Text(
                                    text = "Tổng: ${uiState.cartTotalXu} xu",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CoralAccent,
                                )
                            }
                            Text(
                                text = "Số xu còn lại sau khi mua: $remainingXuAfterCart xu",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                            Button(
                                onClick = onCheckout,
                                colors = ButtonDefaults.buttonColors(containerColor = SupermarketTeal),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("checkout_button"),
                            ) {
                                Icon(Icons.Filled.Storefront, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Tít tít! ${stringResource(R.string.supermarket_checkout)}")
                            }
                        }
                    }
                }
            }

            // Shelves Title
            item {
                Text(
                    text = if (unlocked) "Kệ quà & Đồ chơi cho bé" else "Xem trước quà đang chờ bé bên trong ✨",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground,
                )
            }

            // 2-column Shelf Grid
            item {
                val rows = CurriculumRepository.shopItems.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { shopItem ->
                                ShopItemCard(
                                    item = shopItem,
                                    unlocked = unlocked,
                                    inCartQty = uiState.cart[shopItem.id] ?: 0,
                                    onAdd = { onAddToCart(shopItem.id) },
                                    onRemove = { onRemoveFromCart(shopItem.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Owned Trophy / Gift Shelf
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface,
                    border = BorderStroke(2.dp, SunshineGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🎁 ${stringResource(R.string.supermarket_bag_title)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(10.dp))
                        val owned = uiState.ownedQuantities.filter { it.value > 0 }
                        if (owned.isEmpty()) {
                            Text(
                                text = stringResource(R.string.supermarket_empty_bag),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                owned.forEach { (itemId, qty) ->
                                    val info = CurriculumRepository.shopItems.firstOrNull { it.id == itemId } ?: return@forEach
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = coinPillBg,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(text = info.emoji, fontSize = 20.sp)
                                            Text(
                                                text = "×$qty",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    unlocked: Boolean,
    inCartQty: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.alpha(if (unlocked) 1f else 0.78f),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (inCartQty > 0) 2.5.dp else 1.5.dp,
            color = if (inCartQty > 0) SupermarketTeal else colors.outline,
        ),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = item.accentColor.copy(alpha = 0.16f),
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = item.emoji, fontSize = 32.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Text(
                text = "🪙 ${item.priceXu} xu",
                style = MaterialTheme.typography.labelLarge,
                color = SunshineGold,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            if (!unlocked) {
                Surface(shape = RoundedCornerShape(12.dp), color = colors.outline.copy(alpha = 0.45f)) {
                    Text(
                        text = "🔒 Mở ở 21💎",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            } else if (inCartQty == 0) {
                Button(
                    onClick = onAdd,
                    colors = ButtonDefaults.buttonColors(containerColor = item.accentColor),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("shop_add_${item.id}"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Chọn", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Filled.Remove, contentDescription = "Bớt 1", tint = CoralAccent)
                    }
                    Text(
                        text = "$inCartQty",
                        style = MaterialTheme.typography.titleMedium,
                        color = SupermarketTeal,
                    )
                    IconButton(onClick = onAdd) {
                        Icon(Icons.Filled.Add, contentDescription = "Thêm 1", tint = MintSuccess)
                    }
                }
            }
        }
    }
}
