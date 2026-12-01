package com.zaid.albayan.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.zaid.albayan.ui.theme.AmiriFontFamily
import com.zaid.albayan.ui.theme.Emerald600
import com.zaid.albayan.ui.theme.Emerald800
import com.zaid.albayan.ui.theme.Gold400
import com.zaid.albayan.ui.theme.Teal600
import com.zaid.albayan.widget.AlBayanWidgetProvider
import java.util.Locale

@Composable
fun ZakatCalculatorSection(
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var currencySymbol by remember { mutableStateOf("ر.س") }
    var goldPricePerGram24 by remember { mutableStateOf("310") }
    var silverPricePerGram by remember { mutableStateOf("3.8") }

    var cashSavings by remember { mutableStateOf("") }
    var gold24Grams by remember { mutableStateOf("") }
    var gold21Grams by remember { mutableStateOf("") }
    var gold18Grams by remember { mutableStateOf("") }
    var silverGrams by remember { mutableStateOf("") }
    var tradeAndStocks by remember { mutableStateOf("") }
    var debtsToDeduct by remember { mutableStateOf("") }

    val goldPrice = goldPricePerGram24.toDoubleOrNull() ?: 310.0
    val silverPrice = silverPricePerGram.toDoubleOrNull() ?: 3.8

    val cashVal = cashSavings.toDoubleOrNull() ?: 0.0
    val g24 = gold24Grams.toDoubleOrNull() ?: 0.0
    val g21 = gold21Grams.toDoubleOrNull() ?: 0.0
    val g18 = gold18Grams.toDoubleOrNull() ?: 0.0
    val silverG = silverGrams.toDoubleOrNull() ?: 0.0
    val tradeVal = tradeAndStocks.toDoubleOrNull() ?: 0.0
    val debtVal = debtsToDeduct.toDoubleOrNull() ?: 0.0

    // Convert 21K and 18K to pure 24K equivalent grams
    val totalPureGoldGrams = g24 + (g21 * 21.0 / 24.0) + (g18 * 18.0 / 24.0)
    val totalGoldValue = totalPureGoldGrams * goldPrice
    val totalSilverValue = silverG * silverPrice

    val grossWealth = cashVal + totalGoldValue + totalSilverValue + tradeVal
    val netZakatableWealth = (grossWealth - debtVal).coerceAtLeast(0.0)

    // Nisab is 85 grams of 24K Gold
    val nisabThreshold = 85.0 * goldPrice
    val isNisabReached = netZakatableWealth >= nisabThreshold && nisabThreshold > 0.0
    val zakatDue = if (isNisabReached) netZakatableWealth * 0.025 else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zakat_calculator_section"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 145.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Zakat Summary Hero Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zakat_result_card"),
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Emerald800, Teal600)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = Gold400
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "حاسبة الزكاة الشرعية (2.5%)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "نصاب الذهب (85 جرام عيار 24): %.2f %s",
                                            nisabThreshold,
                                            currencySymbol
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Gold400
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "مقدار الزكاة الواجبة:",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = String.format(Locale.US, "%.2f %s", zakatDue, currencySymbol),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            modifier = Modifier.testTag("zakat_due_amount_text")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isNisabReached) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isNisabReached) Icons.Default.CheckCircle else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (isNisabReached) Gold400 else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isNisabReached) {
                                        String.format(
                                            Locale.US,
                                            "بلغ المال النصاب (صافي الوعاء الزكوي: %.2f %s)",
                                            netZakatableWealth,
                                            currencySymbol
                                        )
                                    } else {
                                        String.format(
                                            Locale.US,
                                            "لم يبلغ النصاب بعد (الصافي الحالي: %.2f %s)",
                                            netZakatableWealth,
                                            currencySymbol
                                        )
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val report = buildString {
                                        appendLine("تقرير حساب الزكاة - تطبيق البيان")
                                        appendLine("صافي الوعاء الزكوي: ${String.format(Locale.US, "%.2f", netZakatableWealth)} $currencySymbol")
                                        appendLine("نصاب الذهب (85 جرام): ${String.format(Locale.US, "%.2f", nisabThreshold)} $currencySymbol")
                                        appendLine("مقدار الزكاة الواجبة (2.5%): ${String.format(Locale.US, "%.2f", zakatDue)} $currencySymbol")
                                    }
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Zakat", report))
                                    onShowMessage("تم نسخ ملخص حساب الزكاة إلى الحافظة")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1f).testTag("copy_zakat_report_btn")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("نسخ الملخص", color = Color.White)
                            }

                            Button(
                                onClick = {
                                    val report = "حساب الزكاة الشرعية (البيان):\n" +
                                        "• صافي المال الخاضع للزكاة: ${String.format(Locale.US, "%.2f", netZakatableWealth)} $currencySymbol\n" +
                                        "• مقدار الزكاة الواجبة (2.5%): ${String.format(Locale.US, "%.2f", zakatDue)} $currencySymbol"
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, report)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "مشاركة حساب الزكاة"))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("مشاركة", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 2. Currency & Gold/Silver Price Configuration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "العملة وأسعار الذهب والفضة اليوم",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ر.س", "د.إ", "ج.م", "د.م", "$", "€").forEach { sym ->
                            FilterChip(
                                selected = currencySymbol == sym,
                                onClick = { currencySymbol = sym },
                                label = { Text(sym) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = goldPricePerGram24,
                            onValueChange = { goldPricePerGram24 = it },
                            label = { Text("جرام ذهب 24 ($currencySymbol)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("zakat_gold_price_input")
                        )
                        OutlinedTextField(
                            value = silverPricePerGram,
                            onValueChange = { silverPricePerGram = it },
                            label = { Text("جرام الفضة ($currencySymbol)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Cash, Trade Assets & Debts Inputs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "الأموال النقدية وعروض التجارة والديون",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = cashSavings,
                        onValueChange = { cashSavings = it },
                        label = { Text("النقد والمدخرات البنكية ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("zakat_cash_input")
                    )

                    OutlinedTextField(
                        value = tradeAndStocks,
                        onValueChange = { tradeAndStocks = it },
                        label = { Text("قيمة عروض التجارة والأسهم الاستثمارية ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("zakat_trade_input")
                    )

                    OutlinedTextField(
                        value = debtsToDeduct,
                        onValueChange = { debtsToDeduct = it },
                        label = { Text("الديون الحالة الواجبة السداد (تُخصم) ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("zakat_debts_input")
                    )
                }
            }
        }

        // 4. Gold (24K / 21K / 18K) & Silver Grams Inputs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "الذهب والفضة المدخرة (بالجرام)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = gold24Grams,
                            onValueChange = { gold24Grams = it },
                            label = { Text("ذهب 24 (غ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("zakat_gold24_input")
                        )
                        OutlinedTextField(
                            value = gold21Grams,
                            onValueChange = { gold21Grams = it },
                            label = { Text("ذهب 21 (غ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gold18Grams,
                            onValueChange = { gold18Grams = it },
                            label = { Text("ذهب 18 (غ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = silverGrams,
                        onValueChange = { silverGrams = it },
                        label = { Text("وزن الفضة المدخرة (بالجرام)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "قيمة الذهب والفضة: %.2f %s",
                                totalGoldValue + totalSilverValue,
                                currencySymbol
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                cashSavings = ""
                                gold24Grams = ""
                                gold21Grams = ""
                                gold18Grams = ""
                                silverGrams = ""
                                tradeAndStocks = ""
                                debtsToDeduct = ""
                            },
                            modifier = Modifier.testTag("zakat_clear_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مسح الحقول")
                        }
                    }
                }
            }
        }

        // 5. Native Android Home Screen Widget Preview & Pin Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Widgets, contentDescription = null, tint = Emerald600)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ويدجت الشاشة الرئيسية لأندرويد",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "أضف ويدجت «البيان» إلى شاشة هاتفك الرئيسية لمتابعة الصلاة القادمة والتاريخ الهجري والتلاوة الحالية بلمحة سريعة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val pinned = AlBayanWidgetProvider.requestPinHomeWidget(context)
                            if (pinned) {
                                onShowMessage("تم إرسال طلب تثبيت الويدجت إلى الشاشة الرئيسية")
                            } else {
                                onShowMessage("تم تحديث بيانات الويدجت — يمكنك إضافته من قائمة الويدجت في الشاشة الرئيسية")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier.fillMaxWidth().testTag("pin_home_widget_button")
                    ) {
                        Icon(Icons.Default.Widgets, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تثبيت ويدجت المواقيت على الشاشة الرئيسية")
                    }
                }
            }
        }
    }
}
