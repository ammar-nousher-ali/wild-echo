package com.origo.wildecho.ui

import com.origo.wildecho.BuildConfig
import com.origo.wildecho.WildEchoApp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.models.StoreTransaction
import com.revenuecat.purchases.ui.revenuecatui.Paywall
import com.revenuecat.purchases.ui.revenuecatui.PaywallListener
import com.revenuecat.purchases.ui.revenuecatui.PaywallOptions
import kotlin.random.Random

internal data class ParentalChallenge(
    val prompt: String,
    val expectedAnswer: Int,
)

internal fun generateParentalChallenge(random: Random = Random.Default): ParentalChallenge {
    val first = random.nextInt(12, 30)
    val second = random.nextInt(5, 19)
    val isAddition = random.nextBoolean()
    return if (isAddition) {
        ParentalChallenge(
            prompt = "Parents only: What is $first + $second?",
            expectedAnswer = first + second,
        )
    } else {
        val larger = maxOf(first, second)
        val smaller = minOf(first, second)
        ParentalChallenge(
            prompt = "Parents only: What is $larger − $smaller?",
            expectedAnswer = larger - smaller,
        )
    }
}

/**
 * COPPA / Families-compliant Parental Gate shown before purchases, restore, sharing, or external links.
 */
@Composable
fun ParentalGateDialog(
    storyTitle: String,
    description: String = "\"$storyTitle\" is part of Wild Echo Pro. Solve this quick question to continue.",
    onDismiss: () -> Unit,
    onVerified: () -> Unit,
) {
    val challenge = remember(storyTitle, description) { generateParentalChallenge() }
    var input by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = Forest) },
        title = {
            Text(
                text = "Ask a Grown-Up",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column {
                Text(
                    text = description,
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = challenge.prompt,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Ink,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { value ->
                        input = value.filter { it.isDigit() }
                        showError = false
                    },
                    singleLine = true,
                    placeholder = { Text("Enter answer") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (showError) {
                    Text(
                        text = "That doesn't look right. Try again.",
                        color = Color(0xFFC55E3B),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (input.toIntOrNull() == challenge.expectedAnswer) {
                        onVerified()
                    } else {
                        showError = true
                    }
                },
            ) {
                Text("Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun ProPaywallDialog(
    message: String?,
    onCustomerInfoUpdated: (CustomerInfo) -> Unit,
    onRestorePurchases: () -> Unit,
    onPreviewUnlock: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (WildEchoApp.isRevenueCatConfigured) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Cream,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding(),
            ) {
                Paywall(
                    options = PaywallOptions.Builder(dismissRequest = onDismiss)
                        .setShouldDisplayDismissButton(true)
                        .setListener(
                            object : PaywallListener {
                                override fun onPurchaseCompleted(
                                    customerInfo: CustomerInfo,
                                    storeTransaction: StoreTransaction,
                                ) {
                                    onCustomerInfoUpdated(customerInfo)
                                }

                                override fun onRestoreCompleted(customerInfo: CustomerInfo) {
                                    onCustomerInfoUpdated(customerInfo)
                                }
                            },
                        )
                        .build(),
                )
            }
        }
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        icon = { Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFFA57B21)) },
        title = {
            Text(
                text = "Wild Echo Pro",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Unlock all interactive bedtime audio stories, gentle ocean and farm tales, mini-game packs, and deep-dive species facts with Wild Echo Pro.",
                    color = Ink,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                if (!WildEchoApp.isRevenueCatConfigured) {
                    Text(
                        text = if (BuildConfig.DEBUG) {
                            "Debug mode: add REVENUECAT_API_KEY in local.properties to enable live purchases, or preview Pro locally below."
                        } else {
                            "Store purchases are temporarily unavailable. Please try again later."
                        },
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
                if (message != null) {
                    Text(
                        text = message,
                        color = Color(0xFFC55E3B),
                        fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onRestorePurchases,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Restore")
                    }
                    if (!WildEchoApp.isRevenueCatConfigured && BuildConfig.DEBUG) {
                        Button(
                            onClick = onPreviewUnlock,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Preview Pro")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}
