package com.digitalschool.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.ui.screens.ChildCreateScreen
import com.digitalschool.app.ui.screens.ChildHomeScreen
import com.digitalschool.app.ui.screens.ChildPickerScreen
import com.digitalschool.app.ui.screens.ClassroomScreen
import com.digitalschool.app.ui.screens.LessonMissingScreen
import com.digitalschool.app.ui.screens.LessonsHubScreen
import com.digitalschool.app.ui.screens.ParentGateScreen
import com.digitalschool.app.ui.screens.RewardsScreen
import com.digitalschool.app.ui.screens.SubjectLessonsScreen
import com.digitalschool.app.ui.screens.WelcomeScreen

@Composable
fun DsApp() {
    val navController = rememberNavController()
    val start = if (AppStore.currentChild != null) "home" else "welcome"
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
                onOpenRewards = { navController.navigate("rewards") },
                onContinuePlan = { navController.navigate("classroom/english/${LessonCatalog.planLesson.id}") },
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
        composable("rewards") {
            RewardsScreen(onBack = { navController.popBackStack() })
        }
        composable("parent") {
            ParentGateScreen(onBack = { navController.popBackStack() })
        }
    }
}
