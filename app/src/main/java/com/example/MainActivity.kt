package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.MathTopic
import com.example.ui.screens.CountingLabScreen
import com.example.ui.screens.DailyClassScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TablesLabScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.screens.TopicLearningScreen
import com.example.ui.screens.WorksheetsScreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FLNMathsTheme
import com.example.ui.viewmodel.FlnUiState
import com.example.ui.viewmodel.FlnViewModel

object FlnRoutes {
    const val HOME = "home"
    const val DAILY_CLASS = "daily_class"
    const val WORKSHEETS = "worksheets"
    const val TESTS = "tests"
    const val TEACHER = "teacher"
    const val COUNTING_LAB = "counting_lab"
    const val TABLES_LAB = "tables_lab"
    const val GAMES = "games"
    const val TOPIC = "topic/{topicId}"

    fun topicRoute(topic: MathTopic): String = "topic/${topic.id}"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopNavItems = listOf(
    TopNavItem(FlnRoutes.HOME, "ہوم", Icons.Filled.Home, Icons.Outlined.Home),
    TopNavItem(FlnRoutes.DAILY_CLASS, "کلاس", Icons.Filled.Schedule, Icons.Outlined.Schedule),
    TopNavItem(FlnRoutes.WORKSHEETS, "ورک شیٹ", Icons.Filled.Description, Icons.Outlined.Description),
    TopNavItem(FlnRoutes.TESTS, "ٹیسٹ", Icons.Filled.Assignment, Icons.Outlined.Assignment),
    TopNavItem(FlnRoutes.TEACHER, "استاد", Icons.Filled.Dashboard, Icons.Outlined.Dashboard)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FLNMathsTheme {
                val vm: FlnViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                FlnMathsApp(uiState = uiState, viewModel = vm)
            }
        }
    }
}

@Composable
private fun FlnMathsApp(
    uiState: FlnUiState,
    viewModel: FlnViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: FlnRoutes.HOME
    val showTopLevelNav = currentRoute in TopNavItems.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 600.dp

            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    if (showTopLevelNav) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            TopNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, fontWeight = FontWeight.Bold) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = EmeraldPrimary,
                                        selectedTextColor = EmeraldPrimary,
                                        indicatorColor = EmeraldContainer
                                    ),
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                    Box(contentAlignment = Alignment.TopCenter, modifier = Modifier.weight(1f).fillMaxSize()) {
                        FlnNavHost(
                            navController = navController,
                            uiState = uiState,
                            viewModel = viewModel,
                            onNavigateTopLevel = ::navigateTopLevel,
                            modifier = Modifier.widthIn(max = 840.dp)
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (showTopLevelNav) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                TopNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = EmeraldPrimary,
                                            selectedTextColor = EmeraldPrimary,
                                            indicatorColor = EmeraldContainer
                                        ),
                                        modifier = Modifier.testTag("nav_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    FlnNavHost(
                        navController = navController,
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigateTopLevel = ::navigateTopLevel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlnNavHost(
    navController: NavHostController,
    uiState: FlnUiState,
    viewModel: FlnViewModel,
    onNavigateTopLevel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = FlnRoutes.HOME,
        modifier = modifier.fillMaxSize()
    ) {
        composable(FlnRoutes.HOME) {
            HomeScreen(
                uiState = uiState,
                onSelectGrade = viewModel::selectGrade,
                onToggleNumerals = viewModel::toggleNumeralMode,
                onOpenTopic = { topic ->
                    when (topic) {
                        MathTopic.COUNTING -> navController.navigate(FlnRoutes.COUNTING_LAB)
                        MathTopic.TABLES -> navController.navigate(FlnRoutes.TABLES_LAB)
                        else -> navController.navigate(FlnRoutes.topicRoute(topic))
                    }
                },
                onOpenDailyClass = { onNavigateTopLevel(FlnRoutes.DAILY_CLASS) },
                onOpenCountingLab = { navController.navigate(FlnRoutes.COUNTING_LAB) },
                onOpenTablesLab = { navController.navigate(FlnRoutes.TABLES_LAB) },
                onOpenWorksheets = { onNavigateTopLevel(FlnRoutes.WORKSHEETS) },
                onOpenTests = { onNavigateTopLevel(FlnRoutes.TESTS) },
                onOpenGames = { navController.navigate(FlnRoutes.GAMES) },
                onOpenTeacherDashboard = { onNavigateTopLevel(FlnRoutes.TEACHER) }
            )
        }

        composable(FlnRoutes.DAILY_CLASS) {
            DailyClassScreen(
                selectedGrade = uiState.selectedGrade,
                numeralMode = uiState.numeralMode,
                onSelectGrade = viewModel::selectGrade,
                onOpenTopic = { topic ->
                    when (topic) {
                        MathTopic.COUNTING -> navController.navigate(FlnRoutes.COUNTING_LAB)
                        MathTopic.TABLES -> navController.navigate(FlnRoutes.TABLES_LAB)
                        else -> navController.navigate(FlnRoutes.topicRoute(topic))
                    }
                },
                onSaveClassLog = viewModel::logDailyClassCompleted
            )
        }

        composable(FlnRoutes.WORKSHEETS) {
            WorksheetsScreen(
                selectedGrade = uiState.selectedGrade,
                numeralMode = uiState.numeralMode,
                onSelectGrade = viewModel::selectGrade
            )
        }

        composable(FlnRoutes.TESTS) {
            TestsScreen(
                selectedGrade = uiState.selectedGrade,
                numeralMode = uiState.numeralMode,
                weakTopics = uiState.weakTopics,
                onSelectGrade = viewModel::selectGrade,
                onOpenTopic = { topic -> navController.navigate(FlnRoutes.topicRoute(topic)) },
                onOpenWorksheets = { onNavigateTopLevel(FlnRoutes.WORKSHEETS) },
                onSaveAssessmentResult = { type, score, totalMarks, correct, totalQ, durSec ->
                    viewModel.saveQuizOrTestResult(
                        topic = null,
                        assessmentType = type,
                        titleUrdu = type.titleUrdu,
                        score = score,
                        totalMarks = totalMarks,
                        correctCount = correct,
                        totalQuestions = totalQ,
                        durationSeconds = durSec
                    )
                }
            )
        }

        composable(FlnRoutes.TEACHER) {
            TeacherDashboardScreen(
                uiState = uiState,
                onAddStudent = viewModel::addStudent,
                onSelectActiveStudent = viewModel::selectActiveStudent,
                onDeleteStudent = viewModel::deleteStudent,
                onOpenTopic = { topic -> navController.navigate(FlnRoutes.topicRoute(topic)) }
            )
        }

        composable(FlnRoutes.COUNTING_LAB) {
            CountingLabScreen(
                numeralMode = uiState.numeralMode,
                onBack = { navController.popBackStack() }
            )
        }

        composable(FlnRoutes.TABLES_LAB) {
            TablesLabScreen(
                selectedGrade = uiState.selectedGrade,
                numeralMode = uiState.numeralMode,
                onBack = { navController.popBackStack() },
                onQuizCompleted = { score, total, durationSec ->
                    viewModel.saveQuizOrTestResult(
                        topic = MathTopic.TABLES,
                        assessmentType = null,
                        titleUrdu = "پہاڑے تیز کوئز",
                        score = score,
                        totalMarks = total,
                        correctCount = score,
                        totalQuestions = total,
                        durationSeconds = durationSec
                    )
                }
            )
        }

        composable(FlnRoutes.GAMES) {
            GamesScreen(
                selectedGrade = uiState.selectedGrade,
                numeralMode = uiState.numeralMode,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = FlnRoutes.TOPIC,
            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
        ) { entry ->
            val topicId = entry.arguments?.getString("topicId") ?: MathTopic.OPERATIONS.id
            val topic = MathTopic.fromId(topicId)
            TopicLearningScreen(
                topic = topic,
                selectedGrade = uiState.selectedGrade,
                numeralMode = uiState.numeralMode,
                onSelectGrade = viewModel::selectGrade,
                onBack = { navController.popBackStack() },
                onSaveQuizScore = { score, totalMarks, correct, totalQ ->
                    viewModel.saveQuizOrTestResult(
                        topic = topic,
                        assessmentType = null,
                        titleUrdu = "${topic.shortTitleUrdu} مشقی کوئز",
                        score = score,
                        totalMarks = totalMarks,
                        correctCount = correct,
                        totalQuestions = totalQ,
                        durationSeconds = 0
                    )
                }
            )
        }
    }
}
