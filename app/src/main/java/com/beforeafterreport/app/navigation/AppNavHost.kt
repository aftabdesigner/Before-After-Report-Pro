package com.beforeafterreport.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.beforeafterreport.app.ui.settings.CompanyProfileRoute
import com.beforeafterreport.app.ui.settings.SettingsRoute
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
import com.beforeafterreport.feature.reports.dashboard.ReportsDashboardRoute as ReportsDashboardScreenRoute
import com.beforeafterreport.feature.reports.navigation.ReportDetailRoute
import com.beforeafterreport.feature.reports.navigation.ReportsDashboardRoute
import com.beforeafterreport.feature.templates.navigation.TemplatesRoute
import com.beforeafterreport.feature.templates.ui.TemplatesRoute as TemplatesScreenRoute

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashRoute(
                onFinished = {
                    navController.navigate(ReportsDashboardRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<ReportsDashboardRoute> {
            ReportsDashboardScreenRoute(
                onOpenReport = { id -> navController.navigate(ReportDetailRoute(id)) },
                onOpenTemplates = { navController.navigate(TemplatesRoute) },
                onOpenPaywall = { reason -> navController.navigate(PaywallRoute(reason)) },
                onOpenSettings = { navController.navigate(SettingsRoute) },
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
            )
        }
        composable<TemplatesRoute> {
            TemplatesScreenRoute(
                onBack = { navController.popBackStack() },
                onReportCreated = { id ->
                    navController.navigate(ReportDetailRoute(id)) {
                        popUpTo(ReportsDashboardRoute)
                    }
                },
                onPaywall = { reason -> navController.navigate(PaywallRoute(reason)) },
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
        composable<SettingsRoute> {
            SettingsRoute(
                onBack = { navController.popBackStack() },
                onOpenCompany = { navController.navigate(CompanyProfileRoute) },
            )
        }
        composable<CompanyProfileRoute> {
            CompanyProfileRoute(
                onBack = { navController.popBackStack() },
                onPaywall = { reason -> navController.navigate(PaywallRoute(reason)) },
            )
        }
    }
}
