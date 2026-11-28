package com.example.eventcountdown.ui.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eventcountdown.ui.editor.EventEditScreen
import com.example.eventcountdown.ui.editor.EventEditViewModel
import com.example.eventcountdown.ui.list.EventListScreen
import com.example.eventcountdown.ui.list.EventListViewModel

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    NavHost(
        navController = navController,
        startDestination = Screen.EventList.route
    ) {
        composable(Screen.EventList.route) {
            val listViewModel: EventListViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return EventListViewModel(application) as T
                    }
                }
            )
            EventListScreen(
                viewModel = listViewModel,
                onAddEventClick = {
                    navController.navigate(Screen.EventAdd.route)
                },
                onEventClick = { eventId ->
                    navController.navigate(Screen.EventEdit.createRoute(eventId))
                }
            )
        }

        composable(Screen.EventAdd.route) {
            val addViewModel: EventEditViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return EventEditViewModel(application, initialEventId = null) as T
                    }
                }
            )
            EventEditScreen(
                viewModel = addViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EventEdit.route,
            arguments = listOf(
                navArgument("eventId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getLong("eventId") ?: 0L
            val editViewModel: EventEditViewModel = viewModel(
                key = "edit_$eventId",
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return EventEditViewModel(application, initialEventId = eventId) as T
                    }
                }
            )
            EventEditScreen(
                viewModel = editViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
