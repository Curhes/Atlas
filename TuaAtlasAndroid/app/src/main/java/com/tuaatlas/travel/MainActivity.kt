package com.tuaatlas.travel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tuaatlas.travel.ui.components.PlaceDetailBottomSheet
import com.tuaatlas.travel.ui.navigation.AppTab
import com.tuaatlas.travel.ui.screens.BelgelerScreen
import com.tuaatlas.travel.ui.screens.BenScreen
import com.tuaatlas.travel.ui.screens.GeziScreen
import com.tuaatlas.travel.ui.screens.HaritaScreen
import com.tuaatlas.travel.ui.screens.TakvimScreen
import com.tuaatlas.travel.ui.theme.CardBorder
import com.tuaatlas.travel.ui.theme.CreamBackground
import com.tuaatlas.travel.ui.theme.LimeAccent
import com.tuaatlas.travel.ui.theme.OnLimeDark
import com.tuaatlas.travel.ui.theme.TextPrimary
import com.tuaatlas.travel.ui.theme.TextSecondary
import com.tuaatlas.travel.ui.theme.TuaAtlasTheme
import com.tuaatlas.travel.viewmodel.TravelViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TuaAtlasTheme {
                TuaAtlasApp()
            }
        }
    }
}

@Composable
fun TuaAtlasApp(viewModel: TravelViewModel = viewModel()) {
    val uiState = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column {
                HorizontalDivider(color = CardBorder)
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 0.dp
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = tab == uiState.currentTab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OnLimeDark,
                                selectedTextColor = TextPrimary,
                                indicatorColor = LimeAccent,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentTab) {
                AppTab.GEZI -> GeziScreen(
                    uiState = uiState,
                    onSelectDay = viewModel::selectDay,
                    onOpenCalendar = { viewModel.selectTab(AppTab.TAKVIM) },
                    onAiPromptChange = viewModel::updateAiPrompt,
                    onPlanWithAi = viewModel::generateAiPlan,
                    onOpenStopDetail = viewModel::openStopDetail
                )

                AppTab.TAKVIM -> TakvimScreen(
                    uiState = uiState,
                    onSelectDay = viewModel::selectDay,
                    onOpenAccommodation = viewModel::openAccommodationDocuments,
                    onOpenStopDetail = viewModel::openStopDetail,
                    onRemoveStop = viewModel::removeStopFromDay,
                    onAddTrip = viewModel::addTrip
                )

                AppTab.HARITA -> HaritaScreen(
                    uiState = uiState,
                    onOptimizeWalking = viewModel::optimizeWalkingOrder,
                    onToggleCategory = viewModel::toggleCategory,
                    onRefreshPlacesWithGemini = viewModel::refreshDiscoverPlacesWithGemini,
                    onTogglePlaceInDay = viewModel::toggleDiscoverPlaceInSelectedDay,
                    onRemoveStop = viewModel::removeStopFromDay,
                    onOpenDiscoverPlaceDetail = viewModel::openDiscoverPlaceDetail,
                    onOpenStopDetail = viewModel::openStopDetail,
                    onAddCustomPlace = viewModel::addCustomPlace
                )

                AppTab.BELGELER -> BelgelerScreen(
                    uiState = uiState,
                    onSelectDocumentType = viewModel::selectDocumentType,
                    onAddDocument = viewModel::addDocument,
                    onRemoveDocument = viewModel::removeDocument,
                    onAddTransportEntry = viewModel::addTransportEntry,
                    onRemoveTransportEntry = viewModel::removeTransportEntry
                )

                AppTab.BEN -> BenScreen(
                    uiState = uiState,
                    onOpenActiveTrip = { viewModel.selectTab(AppTab.GEZI) },
                    onStepGoalChange = viewModel::updateDailyStepGoal,
                    onGeminiApiKeyChange = viewModel::updateGeminiApiKey,
                    onTestGeminiConnection = viewModel::testGeminiConnection,
                    onToggleCategory = viewModel::toggleCategory,
                    onSelectTrip = viewModel::selectTrip,
                    onDeleteTrip = viewModel::deleteTrip,
                    onAddTrip = viewModel::addTrip
                )
            }
        }

        val detail = uiState.selectedPlaceDetail
        if (detail != null) {
            PlaceDetailBottomSheet(
                detail = detail,
                onDismiss = viewModel::dismissPlaceDetail,
                onTogglePlanMembership = viewModel::toggleSelectedDetailInPlan
            )
        }
    }
}
