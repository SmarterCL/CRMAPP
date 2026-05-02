package com.example.crmapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.compose.ui.res.stringResource
import com.example.crmapp.R
import com.example.crmapp.ui.navigation.Destination
import com.example.crmapp.ui.screens.AIActionCenterScreen
import com.example.crmapp.ui.screens.DashboardScreen
import com.example.crmapp.ui.screens.OpportunityDetailScreen
import com.example.crmapp.ui.screens.OpportunityListScreen
import com.example.crmapp.ui.screens.ReportsScreen
import com.example.crmapp.ui.viewmodel.AIActionViewModel
import com.example.crmapp.ui.viewmodel.DashboardViewModel
import com.example.crmapp.ui.screens.OpportunityFormScreen
import com.example.crmapp.ui.viewmodel.OpportunityFormViewModel
import com.example.crmapp.ui.viewmodel.OpportunityDetailViewModel
import com.example.crmapp.ui.viewmodel.OpportunityViewModel

enum class TopLevelDestination(
    val route: Destination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val labelId: Int
) {
    DASHBOARD(Destination.Dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, R.string.home),
    LEADS(Destination.OpportunityList, Icons.Filled.List, Icons.Outlined.List, R.string.leads),
    PROPOSALS(Destination.Proposals, Icons.Filled.Description, Icons.Outlined.Description, R.string.tasks),
    REPORTS(Destination.Reports, Icons.Filled.PieChart, Icons.Outlined.PieChart, R.string.reports)
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun CrmApp(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(Destination.Dashboard as NavKey)
    val currentDestination = backStack.lastOrNull()

    val windowAdaptiveInfo = currentWindowAdaptiveInfo()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                val selected = currentDestination == destination.route
                item(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            backStack.add(destination.route)
                        }
                    },
                    icon = {
                        Icon(
                            if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = stringResource(destination.labelId)
                        )
                    },
                    label = { Text(stringResource(destination.labelId)) }
                )
            }
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
            sceneStrategies = listOf(listDetailStrategy),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = { key ->
                when (key) {
                    is Destination.Dashboard -> NavEntry<NavKey>(
                        key = key,
                        metadata = ListDetailSceneStrategy.listPane()
                    ) {
                        val viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
                        DashboardScreen(
                            viewModel = viewModel,
                            onOpportunityClick = { opp ->
                                backStack.add(Destination.OpportunityDetail(opp.id))
                            },
                            onNewLeadClick = {
                                backStack.add(Destination.CreateOpportunity)
                            },
                            onAIActionClick = {
                                backStack.add(Destination.Proposals)
                            }
                        )
                    }
                    is Destination.OpportunityList -> NavEntry<NavKey>(
                        key = key,
                        metadata = ListDetailSceneStrategy.listPane()
                    ) {
                        val viewModel: OpportunityViewModel = viewModel(factory = OpportunityViewModel.Factory)
                        OpportunityListScreen(
                            viewModel = viewModel,
                            onOpportunityClick = { opp ->
                                backStack.add(Destination.OpportunityDetail(opp.id))
                            },
                            onAddClick = {
                                backStack.add(Destination.CreateOpportunity)
                            }
                        )
                    }
                    is Destination.OpportunityDetail -> NavEntry<NavKey>(
                        key = key,
                        metadata = ListDetailSceneStrategy.detailPane()
                    ) { detail ->
                        val viewModel: OpportunityDetailViewModel = viewModel(factory = OpportunityDetailViewModel.Factory)
                        OpportunityDetailScreen(
                            opportunityId = (detail as Destination.OpportunityDetail).opportunityId,
                            viewModel = viewModel,
                            onBack = { backStack.removeAt(backStack.size - 1) }
                        )
                    }
                    is Destination.Proposals -> NavEntry<NavKey>(
                        key = key,
                        metadata = ListDetailSceneStrategy.listPane()
                    ) {
                        val viewModel: AIActionViewModel = viewModel(factory = AIActionViewModel.Factory)
                        AIActionCenterScreen(viewModel = viewModel)
                    }
                    is Destination.Reports -> NavEntry<NavKey>(
                        key = key,
                        metadata = ListDetailSceneStrategy.listPane()
                    ) {
                        ReportsScreen()
                    }
                    is Destination.CreateOpportunity -> NavEntry<NavKey>(
                        key = key,
                        metadata = ListDetailSceneStrategy.listPane()
                    ) {
                        val viewModel: OpportunityFormViewModel = viewModel(factory = OpportunityFormViewModel.Factory)
                        OpportunityFormScreen(
                            viewModel = viewModel,
                            onBack = { backStack.removeAt(backStack.size - 1) }
                        )
                    }
                    else -> error("Unknown destination: $key")
                }
            }
        )
    }
}
