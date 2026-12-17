package com.example.businessconnect

import android.widget.Toast
import com.example.businessconnect.ui.theme.AppColors
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

// =============================================================
// SHARED BUILDING BLOCKS
// =============================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ShelfScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

@Composable
internal fun StoreLabel(store: BusinessEntity?) {
    Text(
        text = "Store: " + (store?.businessName?.ifBlank { "Unnamed business" } ?: "None selected"),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun YesNoQuestion(
    question: String,
    value: Boolean?,
    onChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YesNoButton("YES", value == true, Modifier.weight(1f)) { onChange(true) }
                YesNoButton("NO", value == false, Modifier.weight(1f)) { onChange(false) }
            }
        }
    }
}

@Composable
private fun YesNoButton(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(12.dp)) {
            Text(label, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(12.dp)) {
            Text(label, fontWeight = FontWeight.Bold)
        }
    }
}

private fun parseAmount(text: String): Double = text.toDoubleOrNull() ?: 0.0

/** Keeps digits and at most one decimal point. */
internal fun cleanNumber(input: String): String {
    var seenDot = false
    return input.filter { c ->
        if (c == '.') {
            if (seenDot) false else { seenDot = true; true }
        } else c.isDigit()
    }
}

private fun formatPct(value: Double): String =
    String.format(Locale.US, "%.1f%%", value)

private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString()
    else String.format(Locale.US, "%.2f", value)

// =============================================================
// SHELF MENU (opened from the dashboard)
// =============================================================

@Composable
fun ShelfMenuScreen(
    shelfViewModel: ShelfViewModel,
    businesses: List<BusinessEntity>,
    selectedStore: BusinessEntity?,
    onStoreSelected: (BusinessEntity?) -> Unit,
    onBack: () -> Unit,
    onOutOfStock: () -> Unit,
    onPlanogram: () -> Unit,
    onShareOfShelf: () -> Unit,
    onShelfHealth: () -> Unit
) {
    val outOfStockCount by shelfViewModel.outOfStockCount.collectAsState(initial = 0)
    val planogramCount by shelfViewModel.planogramCount.collectAsState(initial = 0)
    val shareCount by shelfViewModel.shareOfShelfCount.collectAsState(initial = 0)
    val healthCount by shelfViewModel.shelfHealthCount.collectAsState(initial = 0)

    var menuOpen by remember { mutableStateOf(false) }

    ShelfScaffold(title = "On Shelf Execution & Availability", onBack = onBack) {

        Text(
            text = "Store (optional)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box {
            OutlinedButton(
                onClick = { menuOpen = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(selectedStore?.businessName?.ifBlank { "Unnamed business" } ?: "No store selected")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("No store selected") },
                    onClick = { onStoreSelected(null); menuOpen = false }
                )
                businesses.forEach { b ->
                    DropdownMenuItem(
                        text = { Text(b.businessName.ifBlank { "Unnamed business" }) },
                        onClick = { onStoreSelected(b); menuOpen = false }
                    )
                }
            }
        }

        MenuButton("OUT OF STOCK", "$outOfStockCount saved", onOutOfStock)
        MenuButton("PLANOGRAM ADHERENCE", "$planogramCount saved", onPlanogram)
        MenuButton("SHARE OF SHELF", "$shareCount saved", onShareOfShelf)
        MenuButton("ON SHELF HEALTH & ROTATION", "$healthCount saved", onShelfHealth)
    }
}

@Composable
internal fun MenuButton(label: String, sublabel: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontWeight = FontWeight.Bold)
            Text(sublabel, style = MaterialTheme.typography.labelSmall)
        }
    }
}

// =============================================================
// 1.1 OUT OF STOCK
// =============================================================

@Composable
fun OutOfStockScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var product by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    ShelfScaffold(title = "Out of Stock", onBack = onBack) {
        StoreLabel(store)

        Text(
            text = "Use this when the product shelf tag is visible but the shelf is empty.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = product,
            onValueChange = { product = it },
            label = { Text("Product (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                shelfViewModel.saveOutOfStock(store, product, notes)
                Toast.makeText(context, "Out of stock saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = notes.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.saveButton,
                contentColor = AppColors.onSaveButton
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================
// 1.2 PLANOGRAM ADHERENCE
// =============================================================

@Composable
fun PlanogramScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var eyeLevel by remember { mutableStateOf<Boolean?>(null) }
    var eyeLevelNotes by remember { mutableStateOf("") }
    var topTier by remember { mutableStateOf<Boolean?>(null) }
    var topTierNotes by remember { mutableStateOf("") }

    ShelfScaffold(title = "Planogram Adherence", onBack = onBack) {
        StoreLabel(store)

        YesNoQuestion(
            question = "Is the product placed in the \"Eye level is buy level\" zone?",
            value = eyeLevel,
            onChange = { eyeLevel = it }
        )
        if (eyeLevel == false) {
            OutlinedTextField(
                value = eyeLevelNotes,
                onValueChange = { eyeLevelNotes = it },
                label = { Text("Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }

        YesNoQuestion(
            question = "Have retail staff moved top tier SKUs to the bottom shelves?",
            value = topTier,
            onChange = { topTier = it }
        )
        if (topTier == false) {
            OutlinedTextField(
                value = topTierNotes,
                onValueChange = { topTierNotes = it },
                label = { Text("Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                shelfViewModel.savePlanogram(
                    store = store,
                    eyeLevelPlaced = eyeLevel == true,
                    eyeLevelNotes = if (eyeLevel == false) eyeLevelNotes else "",
                    topTierMoved = topTier == true,
                    topTierNotes = if (topTier == false) topTierNotes else ""
                )
                Toast.makeText(context, "Planogram check saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = eyeLevel != null && topTier != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.saveButton,
                contentColor = AppColors.onSaveButton
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================
// 1.3 SHARE OF SHELF
// =============================================================

@Composable
fun ShareOfShelfScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var totalText by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var companyText by remember { mutableStateOf("") }
    var comp1Name by remember { mutableStateOf("Competitor 1") }
    var comp1Text by remember { mutableStateOf("") }
    var comp2Name by remember { mutableStateOf("Competitor 2") }
    var comp2Text by remember { mutableStateOf("") }

    val total = parseAmount(totalText)
    val companyAmt = parseAmount(companyText)
    val comp1Amt = parseAmount(comp1Text)
    val comp2Amt = parseAmount(comp2Text)

    fun pct(amount: Double) = if (total > 0) amount / total * 100.0 else 0.0

    val sum = companyAmt + comp1Amt + comp2Amt
    val overTotal = total > 0 && sum > total
    val others = if (total > 0) (total - sum).coerceAtLeast(0.0) else 0.0

    ShelfScaffold(title = "Share of Shelf", onBack = onBack) {
        StoreLabel(store)

        OutlinedTextField(
            value = totalText,
            onValueChange = { totalText = cleanNumber(it) },
            label = { Text("Total drops") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        ShareRow(
            nameLabel = "My company",
            name = companyName,
            onNameChange = { companyName = it },
            amount = companyText,
            onAmountChange = { companyText = cleanNumber(it) },
            contribution = pct(companyAmt)
        )
        ShareRow(
            nameLabel = "Competitor 1",
            name = comp1Name,
            onNameChange = { comp1Name = it },
            amount = comp1Text,
            onAmountChange = { comp1Text = cleanNumber(it) },
            contribution = pct(comp1Amt)
        )
        ShareRow(
            nameLabel = "Competitor 2",
            name = comp2Name,
            onNameChange = { comp2Name = it },
            amount = comp2Text,
            onAmountChange = { comp2Text = cleanNumber(it) },
            contribution = pct(comp2Amt)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SummaryLine("Counted drops", "${formatNumber(sum)} of ${formatNumber(total)}")
                SummaryLine("Contribution to 100%", formatPct(pct(sum)))
                SummaryLine("Other / remaining", formatPct(pct(others)))
                if (overTotal) {
                    Text(
                        text = "The amounts add up to more than the total drops.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Button(
            onClick = {
                shelfViewModel.saveShareOfShelf(
                    store = store,
                    totalDrops = total,
                    companyName = companyName,
                    companyAmount = companyAmt,
                    competitor1Name = comp1Name,
                    competitor1Amount = comp1Amt,
                    competitor2Name = comp2Name,
                    competitor2Amount = comp2Amt
                )
                Toast.makeText(context, "Share of shelf saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = total > 0 && !overTotal,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.saveButton,
                contentColor = AppColors.onSaveButton
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ShareRow(
    nameLabel: String,
    name: String,
    onNameChange: (String) -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    contribution: Double
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(nameLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text("Amount") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatPct(contribution),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

// =============================================================
// 1.4 ON SHELF HEALTH & ROTATION
// =============================================================

@Composable
fun ShelfHealthScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var damaged by remember { mutableStateOf<Boolean?>(null) }
    var dusty by remember { mutableStateOf<Boolean?>(null) }
    var expiring by remember { mutableStateOf<Boolean?>(null) }

    ShelfScaffold(title = "On Shelf Health & Rotation", onBack = onBack) {
        StoreLabel(store)

        YesNoQuestion("Are products damaged?", damaged) { damaged = it }
        YesNoQuestion("Are products dusty?", dusty) { dusty = it }
        YesNoQuestion("Are products expiring soon?", expiring) { expiring = it }

        Button(
            onClick = {
                shelfViewModel.saveShelfHealth(
                    store = store,
                    damaged = damaged == true,
                    dusty = dusty == true,
                    expiringSoon = expiring == true
                )
                Toast.makeText(context, "Shelf health saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = damaged != null && dusty != null && expiring != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.saveButton,
                contentColor = AppColors.onSaveButton
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}
