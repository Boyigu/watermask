package com.example.watermark.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.watermark.ui.compose.ComposeRoute
import com.example.watermark.ui.compose.ComposeViewModel
import com.example.watermark.ui.template.TemplateEditorRoute
import com.example.watermark.ui.template.TemplateEditorViewModel
import com.example.watermark.ui.template.TemplateListRoute
import com.example.watermark.ui.template.TemplateListViewModel
import com.example.watermark.util.appContainer

private object Routes {
    const val TemplateList = "template_list"
    const val TemplateEditor = "template_editor"
    const val Compose = "compose"
    const val TemplateEditorArg = "template_editor?templateId={templateId}"
}

@Composable
fun WatermarkAppRoot() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val container = context.appContainer
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute?.startsWith(Routes.TemplateEditor) != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.TemplateList,
                        onClick = {
                            navController.navigate(Routes.TemplateList) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text("模板") },
                        icon = {},
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.Compose,
                        onClick = {
                            navController.navigate(Routes.Compose) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text("合成") },
                        icon = {},
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TemplateList,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.TemplateList) {
                val vm: TemplateListViewModel = viewModel(
                    factory = TemplateListViewModel.factory(container.watermarkTemplateRepository),
                )
                TemplateListRoute(
                    viewModel = vm,
                    layoutCalculator = container.watermarkLayoutCalculator,
                    onCreateClick = { navController.navigate(Routes.TemplateEditor) },
                    onEditClick = { id -> navController.navigate("${Routes.TemplateEditor}?templateId=$id") },
                )
            }
            composable(
                route = Routes.TemplateEditorArg,
                arguments = listOf(
                    navArgument("templateId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    },
                ),
            ) { entry ->
                val rawId = entry.arguments?.getLong("templateId") ?: -1L
                val templateId = rawId.takeIf { it > 0L }
                val vm: TemplateEditorViewModel = viewModel(
                    key = "template_editor_${templateId ?: "new"}",
                    factory = TemplateEditorViewModel.factory(
                        repository = container.watermarkTemplateRepository,
                        templateId = templateId,
                    ),
                )
                TemplateEditorRoute(
                    viewModel = vm,
                    layoutCalculator = container.watermarkLayoutCalculator,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.Compose) {
                val vm: ComposeViewModel = viewModel(
                    factory = ComposeViewModel.factory(
                        repository = container.watermarkTemplateRepository,
                        orchestrator = container.mediaComposeOrchestrator,
                    ),
                )
                ComposeRoute(
                    viewModel = vm,
                    layoutCalculator = container.watermarkLayoutCalculator,
                )
            }
        }
    }
}

