package com.apps.hockeysimulator.opdbed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.apps.hockeysimulator.opdbed.data.MatchRepository
import com.apps.hockeysimulator.opdbed.navigation.Screen
import com.apps.hockeysimulator.opdbed.screens.*
import com.apps.hockeysimulator.opdbed.ui.theme.HockeySimulatorTheme
import com.apps.hockeysimulator.opdbed.viewmodel.SimulationViewModel

class MainActivity : ComponentActivity() {
    private lateinit var matchRepository: MatchRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        matchRepository = MatchRepository(applicationContext)
        
        enableEdgeToEdge()
        hideSystemUI()
        
        setContent {
            HockeySimulatorTheme {
                HockeySimulatorApp(matchRepository)
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        hideSystemUI()
    }
    
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
    
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
fun HockeySimulatorApp(matchRepository: MatchRepository) {
    val navController = rememberNavController()
    val simulationViewModel: SimulationViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = Screen.MainMenu.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.MainMenu.route) {
            MainMenuScreen(
                onSimulateMatch = {
                    navController.navigate(Screen.TeamSelection.route)
                },
                onViewStandings = {
                    navController.navigate(Screen.Standings.route)
                },
                onResetData = {
                    matchRepository.clearAllData()
                }
            )
        }
        
        composable(Screen.TeamSelection.route) {
            TeamSelectionScreen(
                onTeamsSelected = { homeTeamId, awayTeamId ->
                    navController.navigate(Screen.Simulation.createRoute(homeTeamId, awayTeamId))
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.Simulation.route,
            arguments = listOf(
                navArgument("homeTeamId") { type = NavType.IntType },
                navArgument("awayTeamId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val homeTeamId = backStackEntry.arguments?.getInt("homeTeamId") ?: 0
            val awayTeamId = backStackEntry.arguments?.getInt("awayTeamId") ?: 0
            
            SimulationScreen(
                homeTeamId = homeTeamId,
                awayTeamId = awayTeamId,
                viewModel = simulationViewModel,
                onPeriodBreak = {
                    navController.navigate(Screen.PeriodBreak.route)
                },
                onMatchEnd = {
                    navController.navigate(Screen.MatchResult.route) {
                        popUpTo(Screen.MainMenu.route)
                    }
                }
            )
        }
        
        composable(Screen.PeriodBreak.route) {
            PeriodBreakScreen(
                viewModel = simulationViewModel,
                onContinue = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.MatchResult.route) {
            MatchResultScreen(
                matchRepository = matchRepository,
                viewModel = simulationViewModel,
                onMainMenu = {
                    navController.navigate(Screen.MainMenu.route) {
                        popUpTo(Screen.MainMenu.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Standings.route) {
            StandingsScreen(
                matchRepository = matchRepository,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}