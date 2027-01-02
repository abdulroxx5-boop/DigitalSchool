package com.digitalschool.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.ui.screens.ChildCreateScreen
import com.digitalschool.app.ui.screens.ChildHomeScreen
import com.digitalschool.app.ui.screens.ChildPickerScreen
import com.digitalschool.app.ui.screens.ClassroomScreen
import com.digitalschool.app.ui.screens.CountTapGameScreen
import com.digitalschool.app.ui.screens.DrawScreen
import com.digitalschool.app.ui.screens.GalleryScreen
import com.digitalschool.app.ui.screens.GamesHubScreen
import com.digitalschool.app.ui.screens.Momo3DPocScreen
import com.digitalschool.app.ui.screens.ReadingScreen
import com.digitalschool.app.ui.screens.SpeakScreen
import com.digitalschool.app.ui.screens.WritingScreen
import com.digitalschool.app.ui.screens.LessonMissingScreen
import com.digitalschool.app.ui.screens.LessonsHubScreen
import com.digitalschool.app.ui.screens.ParentDashboardScreen
import com.digitalschool.app.ui.screens.ParentGateScreen
import com.digitalschool.app.ui.screens.ParentSettingsScreen
import com.digitalschool.app.ui.screens.RewardsScreen
import com.digitalschool.app.ui.screens.StoriesShelfScreen
import com.digitalschool.app.ui.screens.StoryReaderScreen
import com.digitalschool.app.ui.screens.SubjectLessonsScreen
import com.digitalschool.app.ui.screens.TimeUpScreen
import com.digitalschool.app.ui.screens.WelcomeScreen

/**
 * Child-facing routes paused by the daily screen-time limit. Welcome, the profile
 * picker/creator and every parent route (gate, dashboard, settings, 3D pilot) are
 * deliberately NOT gated — the limit pauses the child's day, never the grown-ups'.
 */
private val gatedChildRoutes = setOf(
    "home",
    "lessons",
    "subject/{subjectId}",
    "classroom/{subjectId}/{lessonId}",
    "stories",
    "story/{storyId}",
    "games",
    "game/count-tap",
    "draw",
    "gallery",
    "reading",
    "writing",
    "speak",
    "rewards",
)

internal fun isChildRouteGated(route: String?): Boolean = route != null && route in gatedChildRoutes

@Composable
fun DsApp() {
    val navController = rememberNavController()
    val start = if (AppStore.currentChild != null) "home" else "welcome"

    // Daily-limit gate: re-checked on a slow ticker (foreground session time only becomes
    // "finalized" on pause, so the live total is recomputed against the wall clock).
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(AppStore.currentChildId) {
        while (true) {
            delay(15_000)
            tick++
        }
    }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val limitForCurrent = AppStore.currentChildId?.let { AppStore.screenTimeLimits[it] }
    val limitReached = remember(AppStore.currentChildId, tick, limitForCurrent) {
        AppStore.isDailyLimitReached()
    }

    if (limitReached && isChildRouteGated(currentRoute)) {
        TimeUpScreen(
            onSwitchProfile = {
                navController.navigate("picker") {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            },
            onOpenParent = { navController.navigate("parent") },
        )
        return
    }

    NavHost(navController = navController, startDestination = start) {
        composable("welcome") {
            WelcomeScreen(
                onGetStarted = { navController.navigate("picker") { popUpTo("welcome") { inclusive = true } } },
            )
        }
        composable("picker") {
            ChildPickerScreen(
                children = AppStore.children.toList(),
                onAddChild = { navController.navigate("create") },
                onEnterHome = { navController.navigate("home") { popUpTo("picker") { inclusive = true } } },
            )
        }
        composable("create") {
            ChildCreateScreen(
                onCreated = { navController.navigate("home") { popUpTo("picker") { inclusive = true } } },
            )
        }
        composable("home") {
            ChildHomeScreen(
                child = AppStore.currentChild,
                onOpenLessons = { navController.navigate("lessons") },
                onOpenStories = { navController.navigate("stories") },
                onOpenGames = { navController.navigate("games") },
                onOpenDraw = { navController.navigate("draw") },
                onOpenReading = { navController.navigate("reading") },
                onOpenWriting = { navController.navigate("writing") },
                onOpenSpeaking = { navController.navigate("speak") },
                onOpenRewards = { navController.navigate("rewards") },
                onContinuePlan = {
                    val child = AppStore.currentChild
                    val first = child?.let {
                        com.digitalschool.app.model.TodayPlan.activitiesFor(
                            classLevel = it.classLevel,
                            completionsByLesson = AppStore.completionHistoryForChild(it.id),
                            today = java.time.LocalDate.now(),
                        ).firstOrNull()
                    }
                    val subject = first?.let { LessonCatalog.subjectOfLesson(it.lessonId) }
                    if (first != null && subject != null) {
                        navController.navigate("classroom/${subject.id}/${first.lessonId}")
                    } else {
                        navController.navigate("lessons")
                    }
                },
                onOpenParent = { navController.navigate("parent") },
            )
        }
        composable("lessons") {
            LessonsHubScreen(
                onOpenSubject = { subjectId -> navController.navigate("subject/$subjectId") },
                onBack = { navController.popBackStack() },
            )
        }
        composable("subject/{subjectId}") { entry ->
            val subjectId = entry.arguments?.getString("subjectId").orEmpty()
            SubjectLessonsScreen(
                subjectId = subjectId,
                onOpenLesson = { lessonId -> navController.navigate("classroom/$subjectId/$lessonId") },
                onBack = { navController.popBackStack() },
            )
        }
        composable("classroom/{subjectId}/{lessonId}") { entry ->
            val subjectId = entry.arguments?.getString("subjectId").orEmpty()
            val lessonId = entry.arguments?.getString("lessonId").orEmpty()
            val lesson = LessonCatalog.lessonById(subjectId, lessonId)
            if (lesson == null) {
                LessonMissingScreen(onBack = { navController.popBackStack() })
            } else {
                ClassroomScreen(
                    lesson = lesson,
                    lessonLanguage = AppStore.currentChild?.lessonLanguage ?: "en",
                    onExit = { navController.popBackStack() },
                )
            }
        }
        composable("stories") {
            StoriesShelfScreen(
                onOpenStory = { storyId -> navController.navigate("story/$storyId") },
                onBack = { navController.popBackStack() },
            )
        }
        composable("story/{storyId}") { entry ->
            val storyId = entry.arguments?.getString("storyId").orEmpty()
            StoryReaderScreen(storyId = storyId, onBack = { navController.popBackStack() })
        }
        composable("games") {
            GamesHubScreen(
                onOpenGame = { navController.navigate("game/count-tap") },
                onBack = { navController.popBackStack() },
            )
        }
        composable("game/count-tap") {
            CountTapGameScreen(onExit = { navController.popBackStack() })
        }
        composable("draw") {
            DrawScreen(
                onBack = { navController.popBackStack() },
                onOpenGallery = { navController.navigate("gallery") },
            )
        }
        composable("gallery") {
            GalleryScreen(
                onBack = { navController.popBackStack() },
                onDraw = { navController.popBackStack() },
            )
        }
        composable("reading") {
            ReadingScreen(onExit = { navController.popBackStack() })
        }
        composable("writing") {
            WritingScreen(onExit = { navController.popBackStack() })
        }
        composable("speak") {
            SpeakScreen(onExit = { navController.popBackStack() })
        }
        composable("rewards") {
            RewardsScreen(onBack = { navController.popBackStack() })
        }
        composable("parent") {
            ParentGateScreen(
                onBack = { navController.popBackStack() },
                onEnter = { navController.navigate("parent-dashboard") },
            )
        }
        composable("parent-dashboard") {
            ParentDashboardScreen(
                onBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate("parent-settings") },
            )
        }
        composable("parent-settings") {
            ParentSettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenMomo3d = { navController.navigate("momo-3d") },
            )
        }
        composable("momo-3d") {
            Momo3DPocScreen(onBack = { navController.popBackStack() })
        }
    }
}
