package com.example.businessconnect

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// =============================================================
// SHARED: SECTION MENU WITH OPTIONAL STORE PICKER
// =============================================================

private class SectionItem(
    val label: String,
    val count: Int,
    val onClick: () -> Unit
)

@Composable
private fun SectionMenu(
    title: String,
    businesses: List<BusinessEntity>,
    selectedStore: BusinessEntity?,
    onStoreSelected: (BusinessEntity?) -> Unit,
    onBack: () -> Unit,
    items: List<SectionItem>
) {
    var menuOpen by remember { mutableStateOf(false) }

    ShelfScaffold(title = title, onBack = onBack) {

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

        items.forEach { MenuButton(it.label, "${it.count} saved", it.onClick) }
    }
}

// =============================================================
// 2. PRICING, POS & TRADE PROMOTIONS - MENU
// =============================================================

@Composable
fun PricingMenuScreen(
    shelfViewModel: ShelfViewModel,
    businesses: List<BusinessEntity>,
    selectedStore: BusinessEntity?,
    onStoreSelected: (BusinessEntity?) -> Unit,
    onBack: () -> Unit,
    onPriceLabels: () -> Unit,
    onSecondaryDisplays: () -> Unit,
    onCrossMerch: () -> Unit
) {
    val labels by shelfViewModel.priceLabelCount.collectAsState(initial = 0)
    val displays by shelfViewModel.secondaryDisplayCount.collectAsState(initial = 0)
    val cross by shelfViewModel.crossMerchCount.collectAsState(initial = 0)

    SectionMenu(
        title = "Pricing, POS & Trade Promotions",
        businesses = businesses,
        selectedStore = selectedStore,
        onStoreSelected = onStoreSelected,
        onBack = onBack,
        items = listOf(
            SectionItem("PRICE LABELS", labels, onPriceLabels),
            SectionItem("SECONDARY DISPLAYS", displays, onSecondaryDisplays),
            SectionItem("CROSS MERCHANDISING OPPORTUNITIES", cross, onCrossMerch)
        )
    )
}

// =============================================================
// 3. COMPETITOR INTELLIGENCE & MARKET MOVEMENTS - MENU
// =============================================================

@Composable
fun CompetitorMenuScreen(
    shelfViewModel: ShelfViewModel,
    businesses: List<BusinessEntity>,
    selectedStore: BusinessEntity?,
    onStoreSelected: (BusinessEntity?) -> Unit,
    onBack: () -> Unit,
    onNewProducts: () -> Unit,
    onPricing: () -> Unit,
    onSecondaryDisplays: () -> Unit,
    onCrossMerch: () -> Unit
) {
    val newProducts by shelfViewModel.competitorNewProductsCount.collectAsState(initial = 0)
    val pricing by shelfViewModel.competitorPricingCount.collectAsState(initial = 0)
    val displays by shelfViewModel.competitorDisplayCount.collectAsState(initial = 0)
    val cross by shelfViewModel.competitorCrossMerchCount.collectAsState(initial = 0)

    SectionMenu(
        title = "Competitor Intelligence & Market Movements",
        businesses = businesses,
        selectedStore = selectedStore,
        onStoreSelected = onStoreSelected,
        onBack = onBack,
        items = listOf(
            SectionItem("COMPETITORS NEW PRODUCTS", newProducts, onNewProducts),
            SectionItem("PRICING & DISCOUNT AGGRESSION", pricing, onPricing),
            SectionItem("COMPETITOR SECONDARY DISPLAYS", displays, onSecondaryDisplays),
            SectionItem("COMPETITOR CROSS MERCHANDISING OPPORTUNITIES", cross, onCrossMerch)
        )
    )
}

// =============================================================
// 4. RETAILER RELATIONSHIP - MENU
// =============================================================

@Composable
fun RelationshipMenuScreen(
    shelfViewModel: ShelfViewModel,
    businesses: List<BusinessEntity>,
    selectedStore: BusinessEntity?,
    onStoreSelected: (BusinessEntity?) -> Unit,
    onBack: () -> Unit,
    onRep: () -> Unit,
    onMerch: () -> Unit
) {
    val rep by shelfViewModel.repRelationshipCount.collectAsState(initial = 0)
    val merch by shelfViewModel.merchRelationshipCount.collectAsState(initial = 0)

    SectionMenu(
        title = "Retailer Relationship",
        businesses = businesses,
        selectedStore = selectedStore,
        onStoreSelected = onStoreSelected,
        onBack = onBack,
        items = listOf(
            SectionItem("REP WITH STORE", rep, onRep),
            SectionItem("MERCHANDISE", merch, onMerch)
        )
    )
}

// =============================================================
// 2.1 PRICE LABELS
// =============================================================

@Composable
private fun CommentOnNo(
    show: Boolean,
    value: String,
    onChange: (String) -> Unit
) {
    if (show) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text("Comment") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PriceLabelsScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var tagCorrect by remember { mutableStateOf<Boolean?>(null) }
    var tagComment by remember { mutableStateOf("") }
    var promoActive by remember { mutableStateOf<Boolean?>(null) }
    var promoComment by remember { mutableStateOf("") }
    var salePrice by remember { mutableStateOf<Boolean?>(null) }
    var salePriceComment by remember { mutableStateOf("") }

    ShelfScaffold(title = "Price Labels", onBack = onBack) {
        StoreLabel(store)

        YesNoQuestion("Is the shelf tag correct?", tagCorrect) { tagCorrect = it }
        CommentOnNo(tagCorrect == false, tagComment) { tagComment = it }

        YesNoQuestion(
            "Are promotional prices active during the campaign period?",
            promoActive
        ) { promoActive = it }
        CommentOnNo(promoActive == false, promoComment) { promoComment = it }

        YesNoQuestion(
            "During the advertised sale, is the store charging the sale price (not full price)?",
            salePrice
        ) { salePrice = it }
        CommentOnNo(salePrice == false, salePriceComment) { salePriceComment = it }

        Button(
            onClick = {
                shelfViewModel.savePriceLabels(
                    store = store,
                    tagCorrect = tagCorrect == true,
                    tagComment = if (tagCorrect == false) tagComment else "",
                    promoActive = promoActive == true,
                    promoComment = if (promoActive == false) promoComment else "",
                    salePriceCharged = salePrice == true,
                    salePriceComment = if (salePrice == false) salePriceComment else ""
                )
                Toast.makeText(context, "Price labels saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = tagCorrect != null && promoActive != null && salePrice != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================
// 2.2 / 3.3 SECONDARY DISPLAYS (own or competitor)
// =============================================================

private val DISPLAY_LOCATIONS =
    listOf("Till point", "Gondola", "Bakery", "Kids aisle", "Other")

@Composable
fun SecondaryDisplayScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    isCompetitor: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var count by remember { mutableStateOf("") }
    var competitorName by remember { mutableStateOf("") }
    var selectedLocations by remember { mutableStateOf(setOf<String>()) }
    var otherLocation by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    val isOther = "Other" in selectedLocations
    val finalLocation = (
            DISPLAY_LOCATIONS.filter { it != "Other" && it in selectedLocations } +
                    (if (isOther && otherLocation.isNotBlank()) listOf(otherLocation.trim()) else emptyList())
            ).joinToString(", ")
    val countValue = count.toIntOrNull() ?: 0

    ShelfScaffold(
        title = if (isCompetitor) "Competitor Secondary Displays" else "Secondary Displays",
        onBack = onBack
    ) {
        StoreLabel(store)

        if (isCompetitor) {
            OutlinedTextField(
                value = competitorName,
                onValueChange = { competitorName = it },
                label = { Text("Which competitor / brand") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = count,
            onValueChange = { count = it.filter { c -> c.isDigit() }.take(4) },
            label = { Text("Number of displays") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Location (you can pick more than one)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box {
            OutlinedButton(
                onClick = { menuOpen = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (selectedLocations.isEmpty()) "Select location(s)"
                    else DISPLAY_LOCATIONS.filter { it in selectedLocations }.joinToString(", "),
                    maxLines = 2
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DISPLAY_LOCATIONS.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        leadingIcon = {
                            Checkbox(
                                checked = option in selectedLocations,
                                onCheckedChange = null
                            )
                        },
                        onClick = {
                            selectedLocations =
                                if (option in selectedLocations) selectedLocations - option
                                else selectedLocations + option
                        }
                    )
                }
                DropdownMenuItem(
                    text = { Text("Done", fontWeight = FontWeight.Bold) },
                    onClick = { menuOpen = false }
                )
            }
        }

        if (isOther) {
            OutlinedTextField(
                value = otherLocation,
                onValueChange = { otherLocation = it },
                label = { Text("Other location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                shelfViewModel.saveSecondaryDisplay(
                    store = store,
                    isCompetitor = isCompetitor,
                    competitorName = if (isCompetitor) competitorName else "",
                    displayCount = countValue,
                    location = finalLocation
                )
                Toast.makeText(context, "Secondary display saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = countValue > 0 && finalLocation.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================
// 2.3 / 3.4 CROSS MERCHANDISING (own or competitor)
// =============================================================

@Composable
fun CrossMerchScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    isCompetitor: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var paired by remember { mutableStateOf<Boolean?>(null) }
    var comment by remember { mutableStateOf("") }

    ShelfScaffold(
        title = if (isCompetitor) "Competitor Cross Merchandising" else "Cross Merchandising",
        onBack = onBack
    ) {
        StoreLabel(store)

        YesNoQuestion(
            question = if (isCompetitor)
                "Is the competitor product paired logically with complementary items?"
            else
                "Is the product paired logically with complementary items?",
            value = paired,
            onChange = { paired = it }
        )

        if (paired == true) {
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Where? (comment)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                shelfViewModel.saveCrossMerch(
                    store = store,
                    isCompetitor = isCompetitor,
                    pairedLogically = paired == true,
                    comment = if (paired == true) comment else ""
                )
                Toast.makeText(context, "Cross merchandising saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = paired != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================
// 3.1 / 3.2 COMPETITOR INTEL (yes -> comment what)
// =============================================================

@Composable
fun CompetitorIntelScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    category: String,
    title: String,
    question: String,
    commentLabel: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var observed by remember { mutableStateOf<Boolean?>(null) }
    var comment by remember { mutableStateOf("") }

    ShelfScaffold(title = title, onBack = onBack) {
        StoreLabel(store)

        YesNoQuestion(question, observed) { observed = it }

        if (observed == true) {
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text(commentLabel) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                shelfViewModel.saveCompetitorIntel(
                    store = store,
                    category = category,
                    observed = observed == true,
                    comment = if (observed == true) comment else ""
                )
                Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = observed != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================
// 4.1 / 4.2 RELATIONSHIP RATING
// =============================================================

@Composable
fun RelationshipRatingScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    category: String,
    title: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var rating by remember { mutableStateOf<String?>(null) }

    ShelfScaffold(title = title, onBack = onBack) {
        StoreLabel(store)

        Text(
            text = "How is the relationship?",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        listOf("Good", "Fair", "Improvement").forEach { option ->
            if (rating == option) {
                Button(
                    onClick = { rating = option },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(option.uppercase(), fontWeight = FontWeight.Bold) }
            } else {
                OutlinedButton(
                    onClick = { rating = option },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(option.uppercase(), fontWeight = FontWeight.Bold) }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                shelfViewModel.saveRelationship(store, category, rating ?: "")
                Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = rating != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}

// =============================================================
// 5. OTHER (free comments)
// =============================================================

@Composable
fun OtherNotesScreen(
    shelfViewModel: ShelfViewModel,
    store: BusinessEntity?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var comment by remember { mutableStateOf("") }
    val saved by shelfViewModel.otherNotesCount.collectAsState(initial = 0)

    ShelfScaffold(title = "Other", onBack = onBack) {
        StoreLabel(store)

        Text(
            text = "$saved comment${if (saved == 1) "" else "s"} saved",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Comments") },
            minLines = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                shelfViewModel.saveOtherNote(store, comment)
                Toast.makeText(context, "Comment saved", Toast.LENGTH_SHORT).show()
                onBack()
            },
            enabled = comment.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("SAVE", fontWeight = FontWeight.Bold)
        }
    }
}
