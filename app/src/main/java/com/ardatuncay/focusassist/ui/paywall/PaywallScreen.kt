package com.ardatuncay.focusassist.ui.paywall

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ardatuncay.focusassist.R
import com.ardatuncay.focusassist.domain.billing.SubscriptionTier
import com.ardatuncay.focusassist.ui.theme.focusAssistSwitchColors

// Faz 5 karar: fiyatlar henüz gerçek RevenueCat ürünlerinden gelmiyor (bkz. CLAUDE.md), placeholder
// olarak sabitlendi. Gerçek ürünler tanımlandığında bunun yerine offering.annual/.lifetime
// üzerinden StoreProduct.price.formatted kullanılmalı (yerel para birimine göre doğru gösterim için).
private const val PLACEHOLDER_ANNUAL_PRICE = "$49.99"
private const val PLACEHOLDER_LIFETIME_PRICE = "$89.99"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(viewModel: PaywallViewModel, onClose: () -> Unit) {
    val status by viewModel.status.collectAsState()
    val purchaseState by viewModel.purchaseState.collectAsState()
    val activity = LocalContext.current as Activity

    LaunchedEffect(purchaseState) {
        if (purchaseState is PurchaseUiState.Success) onClose()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.paywall_title)) },
                actions = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.paywall_close_cd))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (status.tier == SubscriptionTier.PREMIUM || status.tier == SubscriptionTier.TRIAL) {
                Text(stringResource(R.string.paywall_already_premium_title), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.paywall_already_premium_body))
            } else {
                Text(stringResource(R.string.paywall_subtitle), style = MaterialTheme.typography.bodyMedium)

                PlanCard(
                    title = stringResource(R.string.paywall_annual_title),
                    priceLabel = stringResource(R.string.paywall_annual_price_format, PLACEHOLDER_ANNUAL_PRICE),
                    enabled = purchaseState != PurchaseUiState.InProgress,
                    onClick = { viewModel.purchaseAnnual(activity) }
                )
                PlanCard(
                    title = stringResource(R.string.paywall_lifetime_title),
                    priceLabel = stringResource(R.string.paywall_lifetime_price_format, PLACEHOLDER_LIFETIME_PRICE),
                    enabled = purchaseState != PurchaseUiState.InProgress,
                    onClick = { viewModel.purchaseLifetime(activity) }
                )

                TextButton(onClick = { viewModel.restore() }, enabled = purchaseState != PurchaseUiState.InProgress) {
                    Text(stringResource(R.string.paywall_restore))
                }

                Text(
                    text = stringResource(R.string.paywall_legal_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (purchaseState is PurchaseUiState.Error) {
                    Text(
                        text = (purchaseState as PurchaseUiState.Error).message.ifBlank {
                            stringResource(R.string.paywall_purchase_error)
                        },
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (viewModel.isUsingFakeRepository) {
                    DebugPremiumToggle(
                        checked = status.isPremium,
                        onCheckedChange = { viewModel.debugSimulatePremium(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanCard(title: String, priceLabel: String, enabled: Boolean, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(priceLabel, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(title)
            }
        }
    }
}

@Composable
private fun DebugPremiumToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Column {
        Text(
            text = stringResource(R.string.paywall_debug_mode_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        androidx.compose.foundation.layout.Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.paywall_debug_toggle_premium))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = focusAssistSwitchColors()
            )
        }
    }
}
