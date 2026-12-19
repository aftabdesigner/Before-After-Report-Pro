package com.beforeafterreport.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.beforeafterreport.app.ui.compare.CompareRoute as CompareScreenRoute
import com.beforeafterreport.app.ui.home.HomeShell
import com.beforeafterreport.app.ui.home.HomeTab
import com.beforeafterreport.app.ui.onboarding.OnboardingRoute as OnboardingScreenRoute
import com.beforeafterreport.app.ui.pdf.PdfPreviewRoute
import com.beforeafterreport.app.ui.settings.CompanyProfileRoute
import com.beforeafterreport.app.ui.motion.MotionPreviewRoute as MotionPreviewScreenRoute
import com.beforeafterreport.app.ui.settings.ReviewActivityRoute
import com.beforeafterreport.app.ui.splash.SplashRoute
import com.beforeafterreport.feature.annotate.navigation.AnnotateRoute
import com.beforeafterreport.feature.annotate.navigation.SignatureRoute
import com.beforeafterreport.feature.annotate.ui.AnnotateRoute as AnnotateScreenRoute
import com.beforeafterreport.feature.annotate.ui.SignatureRoute as SignatureScreenRoute
import com.beforeafterreport.feature.capture.navigation.CaptureRoute
import com.beforeafterreport.feature.capture.ui.CaptureRoute as CaptureScreenRoute
import com.beforeafterreport.feature.paywall.navigation.PaywallRoute
import com.beforeafterreport.feature.paywall.ui.PaywallRoute as PaywallScreenRoute
import com.beforeafterreport.feature.reports.detail.ReportDetailRoute as ReportDetailScreenRoute
import com.beforeafterreport.feature.reports.navigation.ReportDetailRoute
import com.beforeafterreport.feature.reports.navigation.ReportsDashboardRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    var tab by remember { mutableStateOf(HomeTab.Reports) }
    NavHost(navController = navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashRoute(
                onOnboarding = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
                onReports = {
                    navController.navigate(ReportsDashboardRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<OnboardingRoute> {
            OnboardingScreenRoute(
                onFinishedToReports = {
                    navController.navigate(ReportsDashboardRoute) {
                        popUpTo(OnboardingRoute) { inclusive = true }
                    }
                },
                onFinishedToEditor = { id ->
                    navController.navigate(ReportsDashboardRoute) {
                        popUpTo(OnboardingRoute) { inclusive = true }
                    }
                    navController.navigate(ReportDetailRoute(id))
                },
            )
        }
        composable<ReportsDashboardRoute> {
            HomeShell(
                tab = tab,
                onTab = { tab = it },
                onOpenReport = { id -> navController.navigate(ReportDetailRoute(id)) },
                onOpenPaywall = { reason -> navController.navigate(PaywallRoute(reason)) },
                onOpenCompany = { navController.navigate(CompanyProfileRoute) },
                onReplay = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo(ReportsDashboardRoute) { inclusive = true }
                    }
                },
                onLanguage = { navController.navigate(OnboardingRoute) },
                onReview = { navController.navigate(ReviewActivityRoute) },
                onMotionPreview = { navController.navigate(MotionPreviewRoute) },
            )
        }
        composable<ReportDetailRoute> { entry ->
            val route = entry.toRoute<ReportDetailRoute>()
            ReportDetailScreenRoute(
                onBack = { navController.popBackStack() },
                onCapture = { pairId, side -> navController.navigate(CaptureRoute(route.reportId, pairId, side)) },
                onAnnotate = { pairId, side -> navController.navigate(AnnotateRoute(pairId, side)) },
                onSignature = { role -> navController.navigate(SignatureRoute(route.reportId, role)) },
                onPaywall = { reason -> navController.navigate(PaywallRoute(reason)) },
                onCompare = { pairId -> navController.navigate(CompareRoute(pairId)) },
                onPreviewPdf = { id -> navController.navigate(PdfPreviewRoute(id)) },
            )
        }
        composable<CaptureRoute> {
            CaptureScreenRoute(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable<AnnotateRoute> {
            AnnotateScreenRoute(onBack = { navController.popBackStack() })
        }
        composable<SignatureRoute> {
            SignatureScreenRoute(onBack = { navController.popBackStack() })
        }
        composable<PaywallRoute> {
            PaywallScreenRoute(onClose = { navController.popBackStack() })
        }
        composable<CompanyProfileRoute> {
            CompanyProfileRoute(
                onBack = { navController.popBackStack() },
                onPaywall = { reason -> navController.navigate(PaywallRoute(reason)) },
            )
        }
        composable<CompareRoute> {
            CompareScreenRoute(onBack = { navController.popBackStack() })
        }
        composable<PdfPreviewRoute> {
            PdfPreviewRoute(onBack = { navController.popBackStack() })
        }
        composable<ReviewActivityRoute> {
            ReviewActivityRoute(onBack = { navController.popBackStack() })
        }
        composable<MotionPreviewRoute> {
            MotionPreviewScreenRoute(
                onBack = { navController.popBackStack() },
                onReplayFirstLaunch = {
                    navController.navigate(OnboardingRoute) {
                        popUpTo(ReportsDashboardRoute) { inclusive = true }
                    }
                },
            )
        }
    }
}
