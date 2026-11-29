package com.kyansoftco.instore.ordering.feature.inspector.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanGradientBackground
import com.kyansoftco.instore.ordering.core.designsystem.component.LocalKioskMessageHostState
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.log.CrashLog
import com.kyansoftco.instore.ordering.core.model.log.NetworkLog
import com.kyansoftco.instore.ordering.core.ui.base.BaseScreen
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.BackClicked
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.ClearAllLogs
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.CrashItemClicked
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.Init
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorAction.NetworkItemClicked
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorEffect.BackToPreviousScreen
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorEffect.ShowError
import com.kyansoftco.instore.ordering.feature.inspector.impl.InspectorEffect.ShowSuccessToast
import com.kyansoftco.instore.ordering.feature.inspector.impl.component.CrashLogItem
import com.kyansoftco.instore.ordering.feature.inspector.impl.component.InspectorHeader
import com.kyansoftco.instore.ordering.feature.inspector.impl.component.InspectorTabRow
import com.kyansoftco.instore.ordering.feature.inspector.impl.component.NetworkLogItem
import kotlinx.coroutines.launch

private const val PAGE_NETWORK = 0
private const val PAGE_CRASH = 1
private const val PAGE_COUNT = 2

@Composable
fun InspectorScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InspectorViewModel = hiltViewModel(),
) {
    val messageHostState = LocalKioskMessageHostState.current
    val scope = rememberCoroutineScope()

    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is ShowError -> scope.launch { messageHostState.showError(effect.message) }
                is ShowSuccessToast -> scope.launch { messageHostState.showSuccess(effect.message) }
                BackToPreviousScreen -> onBackClick()
            }
        },
        onStart = { emit -> emit(Init) },
    ) { state, emit, _ ->
        val onBack = remember(emit) { { emit(BackClicked) } }
        val onDeleteAll = remember(emit) { { emit(ClearAllLogs) } }
        val onNetworkClick = remember(emit) { { path: String -> emit(NetworkItemClicked(path)) } }
        val onCrashClick = remember(emit) { { id: Long -> emit(CrashItemClicked(id)) } }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            when (state) {
                is InspectorState.Init -> InspectorContent(
                    state = state,
                    onBackClick = onBack,
                    onDeleteAllClick = onDeleteAll,
                    onNetworkItemClick = onNetworkClick,
                    onCrashItemClick = onCrashClick,
                    modifier = modifier,
                )
            }
        }
    }
}

@Composable
internal fun InspectorContent(
    state: InspectorState.Init,
    onBackClick: () -> Unit,
    onDeleteAllClick: () -> Unit,
    onNetworkItemClick: (String) -> Unit,
    onCrashItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val pagerState = rememberPagerState(pageCount = { PAGE_COUNT })

    KyanGradientBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            InspectorHeader(
                onBackClick = onBackClick,
                onDeleteAllClick = onDeleteAllClick,
            )

            Spacer(modifier = Modifier.height(dimens.paddingSmall))

            InspectorTabs(
                pagerState = pagerState,
                networkCount = state.networkCount,
                crashCount = state.crashCount,
                modifier = Modifier
                    .padding(horizontal = dimens.paddingMedium)
                    .fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(dimens.paddingSmall))

            InspectorPager(
                pagerState = pagerState,
                state = state,
                onNetworkItemClick = onNetworkItemClick,
                onCrashItemClick = onCrashItemClick,
            )
        }
    }
}

@Composable
private fun InspectorTabs(
    pagerState: PagerState,
    networkCount: Int,
    crashCount: Int,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val titles = remember(networkCount, crashCount) {
        listOf("Network Logs" to networkCount, "Crash Logs" to crashCount)
    }

    InspectorTabRow(
        titles = titles,
        selectedIndex = pagerState.currentPage,
        onTabSelected = { index -> scope.launch { pagerState.animateScrollToPage(index) } },
        modifier = modifier,
    )
}

@Composable
private fun InspectorPager(
    pagerState: PagerState,
    state: InspectorState.Init,
    onNetworkItemClick: (String) -> Unit,
    onCrashItemClick: (Long) -> Unit,
) {
    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        when (page) {
            PAGE_NETWORK -> NetworkLogsTab(
                logs = state.networkLogs,
                expandedPath = state.expandedNetworkPath,
                onItemClick = onNetworkItemClick,
            )

            PAGE_CRASH -> CrashLogsTab(
                crashes = state.crashLogs,
                expandedId = state.expandedCrashId,
                onItemClick = onCrashItemClick,
            )
        }
    }
}

@Composable
private fun NetworkLogsTab(
    logs: List<NetworkLog>,
    expandedPath: String?,
    onItemClick: (String) -> Unit,
) {
    val dimens = KyanTheme.dimens

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = dimens.paddingMedium,
            vertical = dimens.paddingSmall,
        ),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        items(logs, key = { it.routePath }) { log ->
            NetworkLogItem(
                log = log,
                isExpanded = expandedPath == log.routePath,
                onClick = { onItemClick(log.routePath) },
            )
        }
    }
}

@Composable
private fun CrashLogsTab(
    crashes: List<CrashLog>,
    expandedId: Long?,
    onItemClick: (Long) -> Unit,
) {
    val dimens = KyanTheme.dimens

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = dimens.paddingMedium,
            vertical = dimens.paddingSmall,
        ),
        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
    ) {
        items(crashes, key = { it.id }) { crash ->
            CrashLogItem(
                crash = crash,
                isExpanded = expandedId == crash.id,
                onClick = { onItemClick(crash.id) },
            )
        }
    }
}
