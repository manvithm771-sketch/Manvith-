package com.pixel.callreminderprototype.feature.dropbuy

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.RemindoEmptyState
import com.pixel.callreminderprototype.core.designsystem.components.RemindoErrorBanner
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.util.DateTimeFormatters
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.DropbuyProductWithHistory
import com.pixel.callreminderprototype.domain.model.ExtractedProductInfo
import com.pixel.callreminderprototype.domain.policy.DropbuyAlertPolicy
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropbuyScreen(
    uiState: DropbuyUiState,
    onAddProduct: () -> Unit,
    onOpenDetail: (DropbuyProduct) -> Unit,
    onRefreshAll: () -> Unit,
    onDeleteProduct: (String) -> Unit,
) {
    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Column {
                    Text(
                        text = "Dropbuy",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "Product link price tracker & target alerts",
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.6f),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = RemindoColors.UniverseCard,
                        border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                        modifier = Modifier.size(42.dp),
                    ) {
                        IconButton(
                            onClick = onRefreshAll,
                            enabled = !uiState.isCheckingAll,
                        ) {
                            if (uiState.isCheckingAll) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = RemindoColors.TanAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Check all prices",
                                    tint = RemindoColors.TanAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = RemindoColors.TanAccent,
                        modifier = Modifier.size(42.dp),
                    ) {
                        IconButton(onClick = onAddProduct) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Track product",
                                tint = RemindoColors.TanInk,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                DropbuyStatCard(
                    label = "Tracked",
                    value = "${uiState.items.size}",
                    accent = RemindoColors.TanAccent,
                    modifier = Modifier.weight(1f),
                )
                DropbuyStatCard(
                    label = "Target Reached",
                    value = "${uiState.targetReachedCount}",
                    accent = RemindoColors.StatusEnabledMint,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!uiState.isOnline) {
                RemindoErrorBanner(
                    message = "Offline mode: live price checks are paused, but your tracked items and history remain available.",
                    darkTheme = true,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            if (uiState.items.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = 96.dp),
                ) {
                    RemindoEmptyState(
                        title = "No tracked products yet",
                        subtitle = "Paste a shopping link and set your target price to get notified on drops.",
                        icon = Icons.Rounded.LocalOffer,
                        darkTheme = true,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    itemsIndexed(uiState.items, key = { _, item -> item.product.id }) { _, entry ->
                        val product = entry.product
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                    onDeleteProduct(product.id)
                                    true
                                } else {
                                    false
                                }
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    contentAlignment = Alignment.CenterEnd,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(RemindoColors.StatusMissed)
                                        .padding(horizontal = 20.dp),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.White)
                                }
                            },
                        ) {
                            DropbuyProductCard(
                                product = product,
                                onClick = { onOpenDetail(product) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DropbuyStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = RemindoColors.UniverseCard,
        border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = FontFamily.Monospace,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
        }
    }
}

@Composable
private fun DropbuyProductCard(
    product: DropbuyProduct,
    onClick: () -> Unit,
) {
    val dropPct = DropbuyAlertPolicy.discountPercentFromInitial(product.initialPrice, product.currentPrice)
    val hitTarget = product.isTargetReached

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (hitTarget) RemindoColors.CardForestGreen else RemindoColors.UniverseCard,
        border = BorderStroke(
            1.dp,
            if (hitTarget) Color(0xFF2E6343) else RemindoColors.UniverseDivider,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = product.storeName.ifBlank { "Online Store" },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = RemindoColors.TanAccent,
                )
                if (hitTarget) {
                    Text(
                        text = "Target Reached",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = RemindoColors.StatusEnabledMint,
                    )
                } else if (!product.monitoringEnabled) {
                    Text(
                        text = "Paused",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                } else if (dropPct > 0) {
                    Text(
                        text = "-$dropPct%",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RemindoColors.StatusEnabledMint,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = product.title,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Text(
                        text = "Current",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                    Text(
                        text = DateTimeFormatters.formatPrice(product.currentPrice, product.currencySymbol),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Target Alert",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                    Text(
                        text = DateTimeFormatters.formatPrice(product.targetPrice, product.currencySymbol),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hitTarget) RemindoColors.StatusEnabledMint else RemindoColors.TanAccent,
                    )
                }
            }
        }
    }
}

@Composable
fun DropbuyEditorScreen(
    existingProduct: DropbuyProduct?,
    isExtracting: Boolean,
    extractError: String?,
    onExtractUrl: (String, (ExtractedProductInfo) -> Unit) -> Unit,
    onBack: () -> Unit,
    onSave: (DropbuyProduct) -> Unit,
    onToast: (String) -> Unit,
) {
    var productUrl by remember(existingProduct) { mutableStateOf(existingProduct?.productUrl.orEmpty()) }
    var title by remember(existingProduct) { mutableStateOf(existingProduct?.title.orEmpty()) }
    var storeName by remember(existingProduct) { mutableStateOf(existingProduct?.storeName.orEmpty()) }
    var imageUrl by remember(existingProduct) { mutableStateOf(existingProduct?.imageUrl.orEmpty()) }
    var currencySymbol by remember(existingProduct) { mutableStateOf(existingProduct?.currencySymbol ?: "₹") }
    var currentPriceText by remember(existingProduct) {
        mutableStateOf(existingProduct?.currentPrice?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }.orEmpty())
    }
    var targetPriceText by remember(existingProduct) {
        mutableStateOf(existingProduct?.targetPrice?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }.orEmpty())
    }
    var monitoringEnabled by remember(existingProduct) { mutableStateOf(existingProduct?.monitoringEnabled ?: true) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = RemindoColors.TanAccent,
        unfocusedBorderColor = RemindoColors.UniverseDivider,
        focusedLabelColor = RemindoColors.TanAccent,
        unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
        cursorColor = RemindoColors.TanAccent,
        focusedContainerColor = Color(0xFF0E0E11),
        unfocusedContainerColor = Color(0xFF0E0E11),
    )

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 14.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = if (existingProduct == null) "Track Product" else "Edit Tracked Product",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = productUrl,
                    onValueChange = { productUrl = it },
                    label = { Text("Product Link (URL)") },
                    placeholder = { Text("https://store.example/product...") },
                    leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = RemindoColors.TanAccent) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedButton(
                    onClick = {
                        if (!DropbuyAlertPolicy.isValidHttpUrl(productUrl)) {
                            onToast("Enter a valid http:// or https:// product URL first.")
                        } else {
                            onExtractUrl(productUrl) { info ->
                                if (info.title.isNotBlank()) title = info.title
                                if (info.storeName.isNotBlank()) storeName = info.storeName
                                if (info.imageUrl.isNotBlank()) imageUrl = info.imageUrl
                                if (info.currencySymbol.isNotBlank()) currencySymbol = info.currencySymbol
                                info.price?.let { p ->
                                    currentPriceText = if (p % 1.0 == 0.0) p.toLong().toString() else p.toString()
                                    if (targetPriceText.isBlank()) {
                                        val suggested = (p * 0.90).toLong().coerceAtLeast(1L)
                                        targetPriceText = suggested.toString()
                                    }
                                }
                                onToast("Product details fetched!")
                            }
                        }
                    },
                    enabled = !isExtracting,
                    border = BorderStroke(1.dp, RemindoColors.TanAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    if (isExtracting) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = RemindoColors.TanAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Fetching product metadata...", color = RemindoColors.TanAccent)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RemindoColors.TanAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Fetch Product Info & Price", color = RemindoColors.TanAccent, fontWeight = FontWeight.Bold)
                    }
                }

                if (!extractError.isNullOrBlank()) {
                    RemindoErrorBanner(
                        message = "$extractError You can still enter the title and price manually below.",
                        darkTheme = true,
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Product Name") },
                    placeholder = { Text("e.g. Sony WH-1000XM5 Headphones") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Column {
                    Text("Currency", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.75f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        listOf("₹", "$", "€", "£").forEach { sym ->
                            FilterChip(
                                selected = currencySymbol == sym,
                                onClick = { currencySymbol = sym },
                                label = { Text(sym, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RemindoColors.TanAccent,
                                    selectedLabelColor = RemindoColors.TanInk,
                                ),
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = currentPriceText,
                        onValueChange = { currentPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Current Price ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = targetPriceText,
                        onValueChange = { targetPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Target Price ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RemindoColors.UniverseCard,
                    border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Background Price Alerts", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Notify automatically when price reaches or drops below target.", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                        }
                        Switch(
                            checked = monitoringEnabled,
                            onCheckedChange = { monitoringEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = RemindoColors.TanInk,
                                checkedTrackColor = RemindoColors.TanAccent,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        when (val result = DropbuyAlertPolicy.validateProductInput(
                            title = title,
                            url = productUrl,
                            currentPriceRaw = currentPriceText,
                            targetPriceRaw = targetPriceText,
                        )) {
                            is ValidationResult.Invalid -> onToast(result.message)
                            is ValidationResult.Valid -> {
                                val current = currentPriceText.toDouble()
                                val target = targetPriceText.toDouble()
                                val resolvedStore = storeName.ifBlank {
                                    if (productUrl.isNotBlank()) DropbuyAlertPolicy.extractStoreName(productUrl) else "Custom Store"
                                }
                                onSave(
                                    DropbuyProduct(
                                        id = existingProduct?.id ?: UUID.randomUUID().toString(),
                                        title = title.trim(),
                                        productUrl = productUrl.trim(),
                                        storeName = resolvedStore,
                                        imageUrl = imageUrl.trim(),
                                        currencySymbol = currencySymbol,
                                        currentPrice = current,
                                        targetPrice = target,
                                        initialPrice = existingProduct?.initialPrice ?: current,
                                        monitoringEnabled = monitoringEnabled,
                                        lastCheckedAt = System.currentTimeMillis(),
                                        createdAt = existingProduct?.createdAt ?: System.currentTimeMillis(),
                                    )
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RemindoColors.TanAccent,
                        contentColor = RemindoColors.TanInk,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                ) {
                    Text(
                        text = if (existingProduct == null) "Start Tracking" else "Save Changes",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DropbuyDetailScreen(
    item: DropbuyProductWithHistory,
    isCheckingPrice: Boolean,
    loadThumbnail: suspend (String) -> Bitmap?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleMonitoring: (Boolean) -> Unit,
    onCheckPriceNow: () -> Unit,
    onRecordManualPrice: (Double) -> Unit,
    onToast: (String) -> Unit,
) {
    val product = item.product
    var thumbnail by remember(product.imageUrl) { mutableStateOf<Bitmap?>(null) }
    var priceDialogOpen by remember { mutableStateOf(false) }
    var manualPriceInput by remember(product.currentPrice) {
        mutableStateOf(
            if (product.currentPrice % 1.0 == 0.0) product.currentPrice.toLong().toString() else product.currentPrice.toString()
        )
    }

    LaunchedEffect(product.imageUrl) {
        thumbnail = loadThumbnail(product.imageUrl)
    }

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("Tracked Product", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit product", tint = RemindoColors.TanAccent)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete product", tint = Color(0xFFFCA5A5))
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF0E0E11),
                            border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                            modifier = Modifier.size(72.dp),
                        ) {
                            if (thumbnail != null) {
                                Image(
                                    bitmap = thumbnail!!.asImageBitmap(),
                                    contentDescription = product.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalOffer,
                                        contentDescription = null,
                                        tint = RemindoColors.TanAccent,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.storeName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = RemindoColors.TanAccent,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = product.title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = RemindoColors.UniverseDivider)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text("Current Price", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.55f))
                            Text(
                                text = DateTimeFormatters.formatPrice(product.currentPrice, product.currencySymbol),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Target Price", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.55f))
                            Text(
                                text = DateTimeFormatters.formatPrice(product.targetPrice, product.currencySymbol),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (product.isTargetReached) RemindoColors.StatusEnabledMint else RemindoColors.TanAccent,
                            )
                        }
                    }

                    if (!product.lastError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = product.lastError,
                            fontSize = 12.sp,
                            color = RemindoColors.StatusWarningAmber,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onCheckPriceNow,
                    enabled = !isCheckingPrice && product.productUrl.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RemindoColors.TanAccent,
                        contentColor = RemindoColors.TanInk,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    if (isCheckingPrice) {
                        CircularProgressIndicator(strokeWidth = 2.dp, color = RemindoColors.TanInk, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Check Live", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { priceDialogOpen = true },
                    border = BorderStroke(1.dp, RemindoColors.TanAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.TrendingDown, contentDescription = null, tint = RemindoColors.TanAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Price", color = RemindoColors.TanAccent, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = RemindoColors.TanAccent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Price Drop Alerts", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Notify when price reaches target", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                    }
                    Switch(
                        checked = product.monitoringEnabled,
                        onCheckedChange = onToggleMonitoring,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = RemindoColors.TanInk,
                            checkedTrackColor = RemindoColors.TanAccent,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PriceHistoryGraph(
                history = item.history,
                targetPrice = product.targetPrice,
                currencySymbol = product.currencySymbol,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RemindoColors.UniverseCard,
                border = BorderStroke(1.dp, RemindoColors.UniverseDivider),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Recorded Snapshots", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(10.dp))
                    item.history.reversed().forEachIndexed { idx, pt ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        ) {
                            Column {
                                Text(pt.note.ifBlank { "Price check" }, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    text = "${DateTimeFormatters.formatCardDate(pt.recordedAt)} · ${DateTimeFormatters.formatTime12(pt.recordedAt)}",
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.55f),
                                )
                            }
                            Text(
                                text = DateTimeFormatters.formatPrice(pt.price, product.currencySymbol),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (pt.price <= product.targetPrice) RemindoColors.StatusEnabledMint else Color.White,
                            )
                        }
                        if (idx < item.history.lastIndex) {
                            HorizontalDivider(color = RemindoColors.UniverseDivider)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (priceDialogOpen) {
        AlertDialog(
            onDismissRequest = { priceDialogOpen = false },
            containerColor = RemindoColors.UniverseCard,
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = { Text("Log Price Snapshot", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = manualPriceInput,
                    onValueChange = { manualPriceInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Observed Price (${product.currencySymbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = RemindoColors.TanAccent,
                        unfocusedBorderColor = RemindoColors.UniverseDivider,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = manualPriceInput.toDoubleOrNull()
                    if (parsed == null || parsed <= 0.0) {
                        onToast("Enter a valid positive price.")
                    } else {
                        onRecordManualPrice(parsed)
                        priceDialogOpen = false
                    }
                }) {
                    Text("Save", color = RemindoColors.TanAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { priceDialogOpen = false }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.65f))
                }
            },
        )
    }
}
