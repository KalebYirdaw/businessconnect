package com.example.businessconnect

import com.example.businessconnect.ui.theme.AppColors

import android.os.Bundle
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.businessconnect.ui.theme.BusinessConnectTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val prefs = getSharedPreferences("business_connect_prefs", MODE_PRIVATE)

        setContent {

            var themeMode by remember {
                mutableStateOf(prefs.getString("theme_mode", THEME_DARK) ?: THEME_DARK)
            }

            val systemDark = isSystemInDarkTheme()

            val isDarkTheme = when (themeMode) {
                THEME_LIGHT -> false
                THEME_SYSTEM -> systemDark
                else -> true
            }

            // Keep status bar / navigation bar icons readable in both themes
            DisposableEffect(isDarkTheme) {
                val style = if (isDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }

            var userId by remember {
                mutableStateOf(prefs.getInt("logged_in_user_id", -1))
            }

            var username by remember {
                mutableStateOf(prefs.getString("logged_in_username", "") ?: "")
            }

            var showSplash by remember { mutableStateOf(true) }
            if (showSplash) {
                BusinessConnectTheme(darkTheme = isDarkTheme) {
                    SplashScreen(onTimeout = { showSplash = false })
                }
                return@setContent
            }

            BusinessConnectTheme(darkTheme = isDarkTheme) {

                val context = LocalContext.current
                val database = remember { BusinessDatabase.getDatabase(context) }
                val userDao = remember { database.userDao() }
                val coroutineScope = rememberCoroutineScope()
                var errorMessage by remember { mutableStateOf<String?>(null) }

                if (userId <= 0) {

                    SignInScreen(
                        onSignIn = { inputUser, inputPass ->
                            coroutineScope.launch {
                                val user = userDao.getUserByUsername(inputUser)
                                if (user != null && PasswordUtils.verify(inputPass, user.passwordHash)) {
                                    // Upgrade old plain-text passwords to a salted hash
                                    if (PasswordUtils.isLegacy(user.passwordHash)) {
                                        userDao.updatePassword(user.id, PasswordUtils.hash(inputPass))
                                    }
                                    userId = user.id
                                    username = user.username
                                    prefs.edit()
                                        .putInt("logged_in_user_id", user.id)
                                        .putString("logged_in_username", user.username)
                                        .apply()
                                    errorMessage = null
                                } else {
                                    errorMessage = "Invalid username or password"
                                }
                            }
                        },
                        onRegister = { inputUser, inputPass, question, answer ->
                            coroutineScope.launch {
                                try {
                                    val existing = userDao.getUserByUsername(inputUser)
                                    if (existing != null) {
                                        errorMessage = "Username already exists"
                                    } else {
                                        val newId = userDao.registerUser(
                                            UserEntity(
                                                username = inputUser,
                                                passwordHash = PasswordUtils.hash(inputPass),
                                                securityQuestion = question,
                                                securityAnswerHash = PasswordUtils.hash(
                                                    PasswordUtils.normalizeAnswer(answer)
                                                )
                                            )
                                        ).toInt()
                                        userId = newId
                                        username = inputUser
                                        prefs.edit()
                                            .putInt("logged_in_user_id", newId)
                                            .putString("logged_in_username", inputUser)
                                            .apply()
                                        errorMessage = null
                                    }
                                } catch (e: Exception) {
                                    errorMessage = "Registration failed: ${e.localizedMessage}"
                                }
                            }
                        },
                        onLookupQuestion = { name ->
                            userDao.getUserByUsername(name)
                                ?.securityQuestion
                                ?.takeIf { it.isNotBlank() }
                        },
                        onResetPassword = { name, answer, newPassword ->
                            val user = userDao.getUserByUsername(name)
                            when {
                                user == null ||
                                        user.securityQuestion.isBlank() ||
                                        user.securityAnswerHash.isBlank() ->
                                    "Recovery isn't set up for this account."

                                !PasswordUtils.verify(
                                    PasswordUtils.normalizeAnswer(answer),
                                    user.securityAnswerHash
                                ) -> "That answer doesn't match."

                                else -> {
                                    userDao.updatePassword(user.id, PasswordUtils.hash(newPassword))
                                    null
                                }
                            }
                        },
                        errorMessage = errorMessage
                    )

                } else {

                    BusinessConnectRoot(
                        userId = userId,
                        username = username,
                        themeMode = themeMode,
                        onThemeModeChange = { mode ->
                            themeMode = mode
                            prefs.edit().putString("theme_mode", mode).apply()
                        },
                        onSignOut = {
                            userId = -1
                            username = ""
                            prefs.edit()
                                .remove("logged_in_user_id")
                                .remove("logged_in_username")
                                .apply()
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun BusinessConnectRoot(
    userId: Int,
    username: String,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    onSignOut: () -> Unit
) {

    val context =
        LocalContext.current

    val database =
        remember {

            BusinessDatabase
                .getDatabase(context)

        }


    // ---------------------------------------------------------
    // BUSINESS REPOSITORY
    // ---------------------------------------------------------

    val businessRepository =
        remember {

            BusinessRepository(
                database.businessDao()
            )

        }


    // ---------------------------------------------------------
    // PRODUCT REPOSITORY
    // ---------------------------------------------------------

    val productRepository =
        remember {

            ProductRepository(
                database.productDao()
            )

        }


    // ---------------------------------------------------------
    // PRODUCT CATALOGUE REPOSITORY
    // ---------------------------------------------------------

    val productCatalogueRepository =
        remember {

            ProductCatalogueRepository(
                database.productCatalogueDao()
            )

        }


    // ---------------------------------------------------------
    // BUSINESS VIEWMODEL FACTORY
    // ---------------------------------------------------------

    val businessFactory =
        remember(userId) {

            BusinessViewModelFactory(
                businessRepository,
                productRepository,
                userId
            )

        }


    // ---------------------------------------------------------
    // PRODUCT VIEWMODEL FACTORY
    // ---------------------------------------------------------

    val productFactory =
        remember {

            ProductViewModelFactory(
                productRepository
            )

        }


    // ---------------------------------------------------------
    // PRODUCT CATALOGUE VIEWMODEL FACTORY
    // ---------------------------------------------------------

    val productCatalogueFactory =
        remember {

            ProductCatalogueViewModelFactory(
                productCatalogueRepository
            )

        }


    // ---------------------------------------------------------
    // SHELF VIEWMODEL FACTORY
    // ---------------------------------------------------------

    val shelfFactory =
        remember(userId) {

            ShelfViewModelFactory(
                database.shelfDao(),
                userId
            )

        }


    // ---------------------------------------------------------
    // VIEWMODELS
    // ---------------------------------------------------------

    val businessViewModel:
            BusinessViewModel =
        viewModel(
            factory = businessFactory,
            key = "business_vm_$userId"
        )


    val productViewModel:
            ProductViewModel =
        viewModel(
            factory = productFactory
        )


    val productCatalogueViewModel:
            ProductCatalogueViewModel =
        viewModel(
            factory =
                productCatalogueFactory
        )


    val shelfViewModel:
            ShelfViewModel =
        viewModel(
            factory = shelfFactory,
            key = "shelf_vm_$userId"
        )


    // ---------------------------------------------------------
    // START APP
    // ---------------------------------------------------------

    BusinessConnectApp(

        viewModel =
            businessViewModel,

        productViewModel =
            productViewModel,

        productCatalogueViewModel =
            productCatalogueViewModel,

        shelfViewModel =
            shelfViewModel,

        userId = userId,

        userDao = database.userDao(),

        username = username,

        themeMode = themeMode,

        onThemeModeChange = onThemeModeChange,

        onSignOut = onSignOut
    )
}


@Composable
fun BusinessConnectApp(

    viewModel:
    BusinessViewModel,

    productViewModel:
    ProductViewModel,

    productCatalogueViewModel:
    ProductCatalogueViewModel,

    shelfViewModel:
    ShelfViewModel,

    userId: Int,

    userDao: UserDao,

    username: String,

    themeMode: String,

    onThemeModeChange: (String) -> Unit,

    onSignOut: () -> Unit

) {

    // ---------------------------------------------------------
    // SEED DEFAULT PRODUCT CATALOGUE
    // ---------------------------------------------------------

    LaunchedEffect(Unit) {

        productCatalogueViewModel
            .seedDefaultProducts()

    }


    // ---------------------------------------------------------
    // BUSINESS DATA
    // ---------------------------------------------------------

    var businessData by remember {

        mutableStateOf(
            BusinessData()
        )

    }


    // ---------------------------------------------------------
    // SELECTED BUSINESS
    // ---------------------------------------------------------

    var selectedBusiness by remember {

        mutableStateOf<BusinessEntity?>(
            null
        )

    }


    // ---------------------------------------------------------
    // EXISTING BUSINESSES (used for duplicate warnings)
    // ---------------------------------------------------------

    val existingBusinesses by viewModel.businesses
        .collectAsState(initial = emptyList())

    var pendingDuplicates by remember {

        mutableStateOf<List<DuplicateMatch>>(
            emptyList()
        )

    }

    // Store (optional) the shelf checks are being captured for
    var shelfStore by remember {

        mutableStateOf<BusinessEntity?>(
            null
        )

    }

    // Where the BACK button on the business info screen should return to
    var infoReturnScreen by remember {

        mutableStateOf(
            "businessList"
        )

    }


    // ---------------------------------------------------------
    // CURRENT SCREEN
    // ---------------------------------------------------------

    var currentScreen by remember {

        mutableStateOf(
            "dashboard"
        )

    }


    // ---------------------------------------------------------
    // SAVE THE BUSINESS BEING CAPTURED
    // ---------------------------------------------------------

    fun saveCurrentBusiness() {

                        val business =
                            BusinessEntity(

                                businessName =
                                    businessData
                                        .businessName,

                                businessType =
                                    businessData
                                        .businessType,

                                registrationNumber =
                                    businessData
                                        .registrationNumber,

                                businessPhone =
                                    businessData
                                        .businessPhone,

                                businessEmail =
                                    businessData
                                        .businessEmail,

                                ownerName =
                                    businessData
                                        .ownerName,

                                contactPerson =
                                    businessData
                                        .contactPerson,

                                ownerPhone =
                                    businessData
                                        .ownerPhone,

                                ownerEmail =
                                    businessData
                                        .ownerEmail,

                                streetAddress =
                                    businessData
                                        .streetAddress,

                                city =
                                    businessData
                                        .city,

                                province =
                                    businessData
                                        .province,

                                postalCode =
                                    businessData
                                        .postalCode,

                                latitude =
                                    businessData
                                        .latitude,

                                longitude =
                                    businessData
                                        .longitude,

                                storeStatus =
                                    businessData
                                        .storeStatus,

                                productName =
                                    businessData
                                        .productName,

                                productCategory =
                                    businessData
                                        .productCategory,

                                productDescription =
                                    businessData
                                        .productDescription,

                                price =
                                    businessData
                                        .price,

                                quantity =
                                    businessData
                                        .quantity
                            )


                        viewModel.saveBusiness(

                            business =
                                business,

                            products =
                                businessData
                                    .products
                        )


                        currentScreen =
                            "dashboard"

    }


    // ---------------------------------------------------------
    // APP SCAFFOLD
    // ---------------------------------------------------------

    Scaffold(

        modifier =
            Modifier.fillMaxSize(),

        bottomBar = {

            if (currentScreen in MAIN_TAB_ROUTES) {

                AppBottomBar(
                    current = currentScreen,
                    onSelect = { route ->
                        currentScreen = route
                    }
                )
            }
        }

    ) { innerPadding ->


        when (currentScreen) {


            // =================================================
            // SETTINGS
            // =================================================

            "settings" -> {

                SettingsScreen(
                    userId = userId,
                    username = username,
                    userDao = userDao,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onSignOut = onSignOut,
                    onBack = { currentScreen = "dashboard" }
                )
            }


            // =================================================
            // RECENT BUSINESSES (new prospects, newest first)
            // =================================================

            "recentBusinesses" -> {

                BusinessListScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding),
                    onBack = { currentScreen = "dashboard" },
                    title = "RECENT BUSINESSES",
                    subtitle = "Your newest prospects, latest first.",
                    fixedStatus = "New Prospect",
                    showBack = false,
                    onBusinessClick = { business ->
                        selectedBusiness = business
                        infoReturnScreen = "recentBusinesses"
                        currentScreen = "businessInfo"
                    }
                )
            }


            // =================================================
            // EXISTING STORES
            // =================================================

            "existingBusinesses" -> {

                BusinessListScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding),
                    onBack = { currentScreen = "dashboard" },
                    title = "EXISTING STORES",
                    subtitle = "Stores you already work with.",
                    fixedStatus = "Existing Store",
                    showBack = false,
                    onBusinessClick = { business ->
                        selectedBusiness = business
                        infoReturnScreen = "existingBusinesses"
                        currentScreen = "businessInfo"
                    }
                )
            }


            // =================================================
            // SAVED AUDITS
            // =================================================

            "savedAudits" -> {

                SavedAuditsScreen(
                    shelfViewModel = shelfViewModel,
                    modifier = Modifier.padding(innerPadding),
                    onOpenSettings = { currentScreen = "settings" }
                )
            }


            // =================================================
            // DASHBOARD
            // =================================================

            "dashboard" -> {

                DashboardScreen(

                    viewModel =
                        viewModel,

                    shelfViewModel =
                        shelfViewModel,

                    modifier =
                        Modifier.padding(
                            innerPadding
                        ),

                    onAddBusiness = {

                        businessData =
                            BusinessData()

                        currentScreen =
                            "addBusiness"

                    },

                    onShelfExecution = {

                        currentScreen =
                            "shelfMenu"

                    },

                    onPricing = {

                        currentScreen =
                            "pricingMenu"

                    },

                    onCompetitor = {

                        currentScreen =
                            "competitorMenu"

                    },

                    onRelationship = {

                        currentScreen =
                            "relationshipMenu"

                    },

                    onOther = {

                        currentScreen =
                            "otherNotes"

                    },

                    onViewBusinesses = {

                        currentScreen =
                            "businessList"

                    },

                    onViewMap = {

                        currentScreen =
                            "businessMap"

                    },

                    onOpenProfile = {

                        currentScreen =
                            "settings"

                    }
                )
            }


            // =================================================
            // ON SHELF EXECUTION & AVAILABILITY
            // =================================================

            "shelfMenu" -> {

                ShelfMenuScreen(
                    shelfViewModel = shelfViewModel,
                    businesses = existingBusinesses,
                    selectedStore = shelfStore,
                    onStoreSelected = { shelfStore = it },
                    onBack = { currentScreen = "dashboard" },
                    onOutOfStock = { currentScreen = "shelfOutOfStock" },
                    onPlanogram = { currentScreen = "shelfPlanogram" },
                    onShareOfShelf = { currentScreen = "shelfShare" },
                    onShelfHealth = { currentScreen = "shelfHealth" }
                )
            }

            "shelfOutOfStock" -> {

                OutOfStockScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    onBack = { currentScreen = "shelfMenu" }
                )
            }

            "shelfPlanogram" -> {

                PlanogramScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    onBack = { currentScreen = "shelfMenu" }
                )
            }

            "shelfShare" -> {

                ShareOfShelfScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    onBack = { currentScreen = "shelfMenu" }
                )
            }

            "shelfHealth" -> {

                ShelfHealthScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    onBack = { currentScreen = "shelfMenu" }
                )
            }


            // =================================================
            // 2. PRICING, POS & TRADE PROMOTIONS
            // =================================================

            "pricingMenu" -> {

                PricingMenuScreen(
                    shelfViewModel = shelfViewModel,
                    businesses = existingBusinesses,
                    selectedStore = shelfStore,
                    onStoreSelected = { shelfStore = it },
                    onBack = { currentScreen = "dashboard" },
                    onPriceLabels = { currentScreen = "priceLabels" },
                    onSecondaryDisplays = { currentScreen = "secondaryDisplays" },
                    onCrossMerch = { currentScreen = "crossMerch" }
                )
            }

            "priceLabels" -> {

                PriceLabelsScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    onBack = { currentScreen = "pricingMenu" }
                )
            }

            "secondaryDisplays" -> {

                SecondaryDisplayScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    isCompetitor = false,
                    onBack = { currentScreen = "pricingMenu" }
                )
            }

            "crossMerch" -> {

                CrossMerchScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    isCompetitor = false,
                    onBack = { currentScreen = "pricingMenu" }
                )
            }


            // =================================================
            // 3. COMPETITOR INTELLIGENCE & MARKET MOVEMENTS
            // =================================================

            "competitorMenu" -> {

                CompetitorMenuScreen(
                    shelfViewModel = shelfViewModel,
                    businesses = existingBusinesses,
                    selectedStore = shelfStore,
                    onStoreSelected = { shelfStore = it },
                    onBack = { currentScreen = "dashboard" },
                    onNewProducts = { currentScreen = "competitorNewProducts" },
                    onPricing = { currentScreen = "competitorPricing" },
                    onSecondaryDisplays = { currentScreen = "competitorDisplays" },
                    onCrossMerch = { currentScreen = "competitorCrossMerch" }
                )
            }

            "competitorNewProducts" -> {

                CompetitorIntelScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    category = ShelfViewModel.CATEGORY_NEW_PRODUCTS,
                    title = "Competitors New Products",
                    question = "Are competitors introducing new flavour variants, pack sizes or promotional bundles?",
                    commentLabel = "What? (comment)",
                    onBack = { currentScreen = "competitorMenu" }
                )
            }

            "competitorPricing" -> {

                CompetitorIntelScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    category = ShelfViewModel.CATEGORY_PRICING,
                    title = "Pricing & Discount Aggression",
                    question = "Are rivals running aggressive deals, e.g. buy 1 get 1 free?",
                    commentLabel = "What? (comment)",
                    onBack = { currentScreen = "competitorMenu" }
                )
            }

            "competitorDisplays" -> {

                SecondaryDisplayScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    isCompetitor = true,
                    onBack = { currentScreen = "competitorMenu" }
                )
            }

            "competitorCrossMerch" -> {

                CrossMerchScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    isCompetitor = true,
                    onBack = { currentScreen = "competitorMenu" }
                )
            }


            // =================================================
            // 4. RETAILER RELATIONSHIP
            // =================================================

            "relationshipMenu" -> {

                RelationshipMenuScreen(
                    shelfViewModel = shelfViewModel,
                    businesses = existingBusinesses,
                    selectedStore = shelfStore,
                    onStoreSelected = { shelfStore = it },
                    onBack = { currentScreen = "dashboard" },
                    onRep = { currentScreen = "relationshipRep" },
                    onMerch = { currentScreen = "relationshipMerch" }
                )
            }

            "relationshipRep" -> {

                RelationshipRatingScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    category = ShelfViewModel.CATEGORY_REP,
                    title = "Rep with Store",
                    onBack = { currentScreen = "relationshipMenu" }
                )
            }

            "relationshipMerch" -> {

                RelationshipRatingScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    category = ShelfViewModel.CATEGORY_MERCH,
                    title = "Merchandise",
                    onBack = { currentScreen = "relationshipMenu" }
                )
            }


            // =================================================
            // 5. OTHER
            // =================================================

            "otherNotes" -> {

                OtherNotesScreen(
                    shelfViewModel = shelfViewModel,
                    store = shelfStore,
                    onBack = { currentScreen = "dashboard" }
                )
            }


            // =================================================
            // ADD BUSINESS
            // =================================================

            "addBusiness" -> {

                AddBusinessScreen(

                    businessData =
                        businessData,

                    modifier =
                        Modifier.padding(
                            innerPadding
                        ),

                    onBack = {

                        currentScreen =
                            "dashboard"

                    },

                    onNext = {

                        currentScreen =
                            "ownerDetails"

                    }
                )
            }


            // =================================================
            // OWNER DETAILS
            // =================================================

            "ownerDetails" -> {

                OwnerDetailsScreen(

                    businessData =
                        businessData,

                    onBack = {

                        currentScreen =
                            "addBusiness"

                    },

                    onNext = {

                        currentScreen =
                            "locationDetails"

                    }
                )
            }


            // =================================================
            // LOCATION DETAILS
            // =================================================

            "locationDetails" -> {

                LocationDetailsScreen(

                    existingBusinesses =
                        existingBusinesses,

                    businessData =
                        businessData,

                    onBack = {

                        currentScreen =
                            "ownerDetails"

                    },

                    onNext = {

                        currentScreen =
                            "products"

                    }
                )
            }


            // =================================================
            // PRODUCT ASSESSMENT
            // =================================================

            "products" -> {

                ProductsScreen(

                    businessData =
                        businessData,

                    productCatalogueViewModel =
                        productCatalogueViewModel,

                    onBack = {

                        currentScreen =
                            "locationDetails"

                    },

                    onNext = {

                        currentScreen =
                            "review"

                    },

                    onAddProduct = {

                        currentScreen =
                            "addProduct"

                    }
                )
            }


            // =================================================
            // ADD NEW PRODUCT
            // =================================================

            "addProduct" -> {

                AddProductScreen(

                    productCatalogueViewModel =
                        productCatalogueViewModel,

                    onBack = {

                        currentScreen =
                            "products"

                    },

                    onProductSaved = {

                        currentScreen =
                            "products"

                    }
                )
            }


            // =================================================
            // REVIEW
            // =================================================

            "review" -> {

                ReviewScreen(

                    businessData =
                        businessData,

                    onBack = {

                        currentScreen =
                            "products"

                    },

                    onSave = {

                        val duplicates =
                            DuplicateChecker.findDuplicates(
                                name =
                                    businessData.businessName,
                                latitude =
                                    businessData.latitude,
                                longitude =
                                    businessData.longitude,
                                existing =
                                    existingBusinesses
                            )

                        if (duplicates.isEmpty()) {

                            saveCurrentBusiness()

                        } else {

                            pendingDuplicates =
                                duplicates
                        }
                    }
                )
            }


            // =================================================
            // BUSINESS LIST
            // =================================================

            "businessList" -> {

                BusinessListScreen(

                    viewModel =
                        viewModel,

                    modifier =
                        Modifier.padding(
                            innerPadding
                        ),

                    onBack = {

                        currentScreen =
                            "dashboard"

                    },

                    onBusinessClick = {
                            business ->

                        selectedBusiness =
                            business

                        infoReturnScreen =
                            "businessList"

                        currentScreen =
                            "businessInfo"

                    }
                )
            }


            // =================================================
            // BUSINESS MAP
            // =================================================

            "businessMap" -> {

                BusinessMapScreen(

                    viewModel =
                        viewModel,

                    showBack =
                        false,

                    modifier =
                        Modifier.padding(
                            innerPadding
                        ),

                    onBack = {

                        currentScreen =
                            "dashboard"

                    },

                    onBusinessClick = {
                            business ->

                        selectedBusiness =
                            business

                        infoReturnScreen =
                            "businessMap"

                        currentScreen =
                            "businessInfo"

                    }
                )
            }


            // =================================================
            // BUSINESS INFORMATION
            // =================================================

            "businessInfo" -> {

                selectedBusiness?.let {
                        business ->

                    BusinessInfoScreen(

                        business =
                            business,

                        onBack = {

                            selectedBusiness =
                                null

                            currentScreen =
                                infoReturnScreen

                        },

                        onEdit = {

                            currentScreen =
                                "editBusiness"

                        },

                        onDelete = {

                            viewModel.deleteBusiness(
                                business
                            )

                            selectedBusiness =
                                null

                            currentScreen =
                                infoReturnScreen

                        }
                    )
                }
            }


            // =================================================
            // EDIT BUSINESS
            // =================================================

            "editBusiness" -> {

                selectedBusiness?.let {
                        business ->

                    EditBusinessScreen(

                        business =
                            business,

                        productViewModel =
                            productViewModel,

                        onBack = {

                            currentScreen =
                                "businessInfo"

                        },

                        onSave = {
                                updatedBusiness,
                                updatedProducts ->

                            viewModel.updateBusiness(

                                business =
                                    updatedBusiness,

                                products =
                                    updatedProducts
                            )

                            selectedBusiness =
                                updatedBusiness

                            currentScreen =
                                "businessInfo"

                        }
                    )
                }
            }
        }


        // -----------------------------------------------------
        // DUPLICATE WARNING
        // -----------------------------------------------------

        if (pendingDuplicates.isNotEmpty()) {

            AlertDialog(

                onDismissRequest = {

                    pendingDuplicates =
                        emptyList()

                },

                title = {

                    Text(
                        text =
                            "Possible duplicate"
                    )

                },

                text = {

                    Column {

                        Text(
                            text =
                                "This looks like a business you already saved:"
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        pendingDuplicates
                            .take(3)
                            .forEach { match ->

                                Text(
                                    text =
                                        "• ${match.business.businessName.ifBlank { "Unnamed business" }} (${match.reason})",
                                    style =
                                        MaterialTheme.typography
                                            .bodyMedium
                                )
                            }
                    }

                },

                confirmButton = {

                    TextButton(
                        onClick = {

                            pendingDuplicates =
                                emptyList()

                            saveCurrentBusiness()

                        }
                    ) {

                        Text(
                            text =
                                "SAVE ANYWAY"
                        )
                    }

                },

                dismissButton = {

                    TextButton(
                        onClick = {

                            pendingDuplicates =
                                emptyList()

                        }
                    ) {

                        Text(
                            text =
                                "GO BACK"
                        )
                    }
                }
            )
        }
    }
}


// =============================================================
// DASHBOARD SCREEN
// =============================================================

@Composable
fun DashboardScreen(

    viewModel: BusinessViewModel,

    shelfViewModel: ShelfViewModel,

    modifier: Modifier =
        Modifier,

    onAddBusiness: () -> Unit,

    onShelfExecution: () -> Unit,

    onPricing: () -> Unit,

    onCompetitor: () -> Unit,

    onRelationship: () -> Unit,

    onOther: () -> Unit,

    onViewBusinesses: () -> Unit,

    onViewMap: () -> Unit,

    onOpenProfile: () -> Unit

) {

    // ---------------------------------------------------------
    // LIVE BUSINESS DATA
    // ---------------------------------------------------------

    val businesses by viewModel.businesses
        .collectAsState(initial = emptyList())


    // ---------------------------------------------------------
    // LIVE STATISTICS
    // ---------------------------------------------------------

    val totalBusinesses =
        businesses.size

    val newProspects =
        businesses.count {
            it.storeStatus == "New Prospect"
        }

    val existingStores =
        businesses.count {
            it.storeStatus == "Existing Store"
        }

    val locationsCaptured =
        businesses.count {
            it.city.isNotBlank() ||
                    it.province.isNotBlank() ||
                    it.latitude.isNotBlank() ||
                    it.longitude.isNotBlank()
        }


    val savedItems by shelfViewModel.savedItems
        .collectAsState(initial = emptyList())


    // ---------------------------------------------------------
    // DARK THEME COLOURS
    // ---------------------------------------------------------

    val background =
        AppColors.background

    val cardBlack =
        AppColors.cardBlack

    val elevatedBlack =
        AppColors.elevatedBlack

    val primaryBlue =
        AppColors.primaryBlue

    val brightBlue =
        AppColors.brightBlue

    val darkBlue =
        AppColors.darkBlue

    val white =
        AppColors.text

    val secondaryText =
        AppColors.secondaryText

    val green =
        AppColors.green


    Column(

        modifier =
            modifier
                .fillMaxSize()
                .background(
                    background
                )

    ) {

        // -----------------------------------------------------
        // HEADER
        // -----------------------------------------------------

        Box(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        cardBlack
                    )
                    .padding(
                        horizontal = 24.dp,
                        vertical = 24.dp
                    )

        ) {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column {

                    Text(

                        text =
                            "Eyes and Ears",

                        color =
                            white,

                        style =
                            MaterialTheme.typography
                                .headlineSmall,

                        fontWeight =
                            FontWeight.Bold

                    )


                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )


                    Text(

                        text =
                            "FIELD SALES DASHBOARD",

                        color =
                            brightBlue,

                        style =
                            MaterialTheme.typography
                                .labelMedium,

                        fontWeight =
                            FontWeight.Bold

                    )
                }

                androidx.compose.material3.IconButton(
                    onClick = onOpenProfile
                ) {

                    androidx.compose.material3.Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = white
                    )
                }
            }
        }


        // -----------------------------------------------------
        // CONTENT
        // -----------------------------------------------------

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 20.dp
                    ),

            verticalArrangement =
                Arrangement.spacedBy(
                    16.dp
                )

        ) {

            // -------------------------------------------------
            // WELCOME
            // -------------------------------------------------

            item {

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )


                Text(

                    text =
                        "Welcome back",

                    color =
                        white,

                    style =
                        MaterialTheme.typography
                            .headlineMedium,

                    fontWeight =
                        FontWeight.Bold

                )


                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )


                Text(

                    text =
                        if (totalBusinesses == 0) {
                            "Manage businesses and capture new sales opportunities."
                        } else {
                            "You currently have $totalBusinesses captured business${if (totalBusinesses == 1) "" else "es"} in your pipeline."
                        },

                    color =
                        secondaryText,

                    style =
                        MaterialTheme.typography
                            .bodyMedium

                )
            }


            // -------------------------------------------------
            // PRIMARY STATS
            // -------------------------------------------------

            item {

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            12.dp
                        )

                ) {

                    DashboardStatCard(

                        modifier =
                            Modifier.weight(
                                1f
                            ),

                        symbol =
                            "B",

                        value =
                            totalBusinesses.toString(),

                        label =
                            "Businesses",

                        iconBackground =
                            darkBlue,

                        iconColor =
                            brightBlue,

                        cardColor =
                            cardBlack,

                        textColor =
                            white,

                        secondaryColor =
                            secondaryText

                    )


                    DashboardStatCard(

                        modifier =
                            Modifier.weight(
                                1f
                            ),

                        symbol =
                            "L",

                        value =
                            locationsCaptured.toString(),

                        label =
                            "Locations",

                        iconBackground =
                            Color(0xFF173B28),

                        iconColor =
                            green,

                        cardColor =
                            cardBlack,

                        textColor =
                            white,

                        secondaryColor =
                            secondaryText

                    )
                }
            }


            // -------------------------------------------------
            // PIPELINE STATUS
            // -------------------------------------------------

            item {

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            12.dp
                        )

                ) {

                    DashboardMiniStat(

                        modifier =
                            Modifier.weight(
                                1f
                            ),

                        value =
                            newProspects.toString(),

                        label =
                            "New Prospects",

                        valueColor =
                            brightBlue,

                        cardColor =
                            cardBlack,

                        secondaryColor =
                            secondaryText

                    )


                    DashboardMiniStat(

                        modifier =
                            Modifier.weight(
                                1f
                            ),

                        value =
                            existingStores.toString(),

                        label =
                            "Existing Stores",

                        valueColor =
                            green,

                        cardColor =
                            cardBlack,

                        secondaryColor =
                            secondaryText

                    )
                }
            }


            // -------------------------------------------------
            // WEEKLY ACTIVITY TREND
            // -------------------------------------------------

            item {
                WeeklyActivityTrendCard(
                    businesses = businesses,
                    savedItems = savedItems,
                    cardColor = cardBlack,
                    white = white,
                    secondaryColor = secondaryText,
                    skyBlue = brightBlue,
                    mintGreen = green,
                    borderColor = AppColors.border
                )
            }

            // -------------------------------------------------
            // PRIMARY ACTION
            // -------------------------------------------------

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(
                            20.dp
                        ),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                cardBlack
                        ),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation =
                                4.dp
                        )

                ) {

                    Column(

                        modifier =
                            Modifier.padding(
                                22.dp
                            )

                    ) {

                        Text(

                            text =
                                "+",

                            color =
                                brightBlue,

                            style =
                                MaterialTheme.typography
                                    .displaySmall,

                            fontWeight =
                                FontWeight.Bold

                        )


                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )


                        Text(

                            text =
                                "Add a New Business",

                            color =
                                white,

                            style =
                                MaterialTheme.typography
                                    .titleLarge,

                            fontWeight =
                                FontWeight.Bold

                        )


                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )


                        Text(

                            text =
                                "Capture a new business opportunity.",

                            color =
                                secondaryText,

                            style =
                                MaterialTheme.typography
                                    .bodyMedium

                        )


                        Spacer(
                            modifier =
                                Modifier.height(20.dp)
                        )


                        Button(

                            onClick =
                                onAddBusiness,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        primaryBlue,

                                    contentColor = AppColors.onAccent
                                ),

                            shape =
                                RoundedCornerShape(
                                    12.dp
                                )

                        ) {

                            Text(

                                text =
                                    "START NEW BUSINESS",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        Button(

                            onClick =
                                onShelfExecution,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        elevatedBlack,

                                    contentColor =
                                        brightBlue
                                ),

                            shape =
                                RoundedCornerShape(
                                    12.dp
                                )

                        ) {

                            Text(

                                text =
                                    "ON SHELF EXECUTION & AVAILABILITY",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        Button(

                            onClick =
                                onPricing,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        elevatedBlack,

                                    contentColor =
                                        brightBlue
                                ),

                            shape =
                                RoundedCornerShape(
                                    12.dp
                                )

                        ) {

                            Text(

                                text =
                                    "PRICING, POS & TRADE PROMOTIONS",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        Button(

                            onClick =
                                onCompetitor,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        elevatedBlack,

                                    contentColor =
                                        brightBlue
                                ),

                            shape =
                                RoundedCornerShape(
                                    12.dp
                                )

                        ) {

                            Text(

                                text =
                                    "COMPETITOR INTELLIGENCE & MARKET MOVEMENTS",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        Button(

                            onClick =
                                onRelationship,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        elevatedBlack,

                                    contentColor =
                                        brightBlue
                                ),

                            shape =
                                RoundedCornerShape(
                                    12.dp
                                )

                        ) {

                            Text(

                                text =
                                    "RETAILER RELATIONSHIP",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        Button(

                            onClick =
                                onOther,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        elevatedBlack,

                                    contentColor =
                                        brightBlue
                                ),

                            shape =
                                RoundedCornerShape(
                                    12.dp
                                )

                        ) {

                            Text(

                                text =
                                    "OTHER",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }
                    }
                }
            }


            // -------------------------------------------------
            // DIRECTORY
            // -------------------------------------------------

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(
                            18.dp
                        ),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                cardBlack
                        ),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation =
                                2.dp
                        )

                ) {

                    Column(

                        modifier =
                            Modifier.padding(
                                20.dp
                            )

                    ) {

                        Text(

                            text =
                                "Business Directory",

                            color =
                                white,

                            style =
                                MaterialTheme.typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold

                        )


                        Spacer(
                            modifier =
                                Modifier.height(5.dp)
                        )


                        Text(

                            text =
                                "View and manage captured businesses.",

                            color =
                                secondaryText,

                            style =
                                MaterialTheme.typography
                                    .bodySmall

                        )


                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )


                        Button(

                            onClick =
                                onViewBusinesses,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        elevatedBlack,

                                    contentColor =
                                        brightBlue
                                ),

                            shape =
                                RoundedCornerShape(
                                    10.dp
                                )

                        ) {

                            Text(

                                text =
                                    "VIEW BUSINESSES",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }
                    }
                }
            }


            // -------------------------------------------------
            // BUSINESS MAP
            // -------------------------------------------------

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(
                            18.dp
                        ),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                cardBlack
                        ),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation =
                                2.dp
                        )

                ) {

                    Column(

                        modifier =
                            Modifier.padding(
                                20.dp
                            )

                    ) {

                        Text(

                            text =
                                "Business Map",

                            color =
                                white,

                            style =
                                MaterialTheme.typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold

                        )


                        Spacer(
                            modifier =
                                Modifier.height(5.dp)
                        )


                        Text(

                            text =
                                "See every captured business on one map, coloured by status.",

                            color =
                                secondaryText,

                            style =
                                MaterialTheme.typography
                                    .bodySmall

                        )


                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )


                        Button(

                            onClick =
                                onViewMap,

                            modifier =
                                Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        elevatedBlack,

                                    contentColor =
                                        brightBlue
                                ),

                            shape =
                                RoundedCornerShape(
                                    10.dp
                                )

                        ) {

                            Text(

                                text =
                                    "OPEN MAP",

                                fontWeight =
                                    FontWeight.Bold

                            )
                        }
                    }
                }
            }



        }
    }
}


// =============================================================
// DASHBOARD STAT CARD
// =============================================================

@Composable
private fun DashboardStatCard(

    modifier: Modifier,

    symbol: String,

    value: String,

    label: String,

    iconBackground: Color,

    iconColor: Color,

    cardColor: Color,

    textColor: Color,

    secondaryColor: Color

) {

    Card(

        modifier =
            modifier,

        shape =
            RoundedCornerShape(
                18.dp
            ),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    cardColor
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation =
                    2.dp
            ),

        border =
            androidx.compose.foundation.BorderStroke(
                1.dp,
                AppColors.border
            )

    ) {

        Column(

            modifier =
                Modifier.padding(
                    18.dp
                )

        ) {

            Box(

                modifier =
                    Modifier
                        .size(42.dp)
                        .clip(
                            RoundedCornerShape(
                                12.dp
                            )
                        )
                        .background(
                            iconBackground
                        ),

                contentAlignment =
                    Alignment.Center

            ) {

                Text(

                    text =
                        symbol,

                    color =
                        iconColor,

                    style =
                        MaterialTheme.typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold

                )
            }


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            Text(

                text =
                    value,

                color =
                    textColor,

                style =
                    MaterialTheme.typography
                        .headlineMedium,

                fontWeight =
                    FontWeight.Bold

            )


            Spacer(
                modifier =
                    Modifier.height(2.dp)
            )


            Text(

                text =
                    label,

                color =
                    secondaryColor,

                style =
                    MaterialTheme.typography
                        .bodySmall

            )
        }
    }
}


// =============================================================
// DASHBOARD MINI STAT
// =============================================================

@Composable
private fun DashboardMiniStat(

    modifier: Modifier,

    value: String,

    label: String,

    valueColor: Color,

    cardColor: Color,

    secondaryColor: Color

) {

    Card(

        modifier =
            modifier,

        shape =
            RoundedCornerShape(
                16.dp
            ),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    cardColor
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation =
                    1.dp
            ),

        border =
            androidx.compose.foundation.BorderStroke(
                1.dp,
                AppColors.border
            )

    ) {

        Column(

            modifier =
                Modifier.padding(
                    16.dp
                )

        ) {

            Text(

                text =
                    value,

                color =
                    valueColor,

                style =
                    MaterialTheme.typography
                        .headlineSmall,

                fontWeight =
                    FontWeight.Bold

            )


            Spacer(
                modifier =
                    Modifier.height(3.dp)
            )


            Text(

                text =
                    label,

                color =
                    secondaryColor,

                style =
                    MaterialTheme.typography
                        .bodySmall

            )
        }
    }
}


// =============================================================
// WEEKLY ACTIVITY TREND CARD
// =============================================================

@Composable
private fun WeeklyActivityTrendCard(
    businesses: List<BusinessEntity>,
    savedItems: List<SavedItem>,
    cardColor: Color,
    white: Color,
    secondaryColor: Color,
    skyBlue: Color,
    mintGreen: Color,
    borderColor: Color
) {
    val now = System.currentTimeMillis()
    val sevenDaysAgo = now - (7L * 24 * 60 * 60 * 1000)

    val recentBusinesses = businesses.filter { it.capturedAt >= sevenDaysAgo }
    val recentAudits = savedItems.filter { it.capturedAt >= sevenDaysAgo }
    val totalRecentActions = recentBusinesses.size + recentAudits.size

    val shelfCount = recentAudits.count { it.group == GROUP_SHELF }
    val pricingCount = recentAudits.count { it.group == GROUP_PRICING }
    val competitorCount = recentAudits.count { it.group == GROUP_COMPETITOR }
    val captureCount = recentBusinesses.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WEEKLY ACTIVITY TREND",
                        color = white,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Past 7 days across shelf, pricing, & scouting",
                        color = secondaryColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = skyBlue.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "$totalRecentActions actions",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = skyBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrendCategoryBadge("Shelf ($shelfCount)", skyBlue, Modifier.weight(1f))
                TrendCategoryBadge("Pricing ($pricingCount)", mintGreen, Modifier.weight(1f))
                TrendCategoryBadge("Competitor ($competitorCount)", Color(0xFFFBBF24), Modifier.weight(1f))
                TrendCategoryBadge("Captures ($captureCount)", Color(0xFFA855F7), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(borderColor)
            ) {
                val fraction = if (totalRecentActions == 0) 0f else minOf(1f, totalRecentActions / 20f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(mintGreen, skyBlue)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun TrendCategoryBadge(label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}


