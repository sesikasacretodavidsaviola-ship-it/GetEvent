package com.ourapp.unievents.ui.navigation


sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object UserHome : Screen("user_home")
    object EventList : Screen("event_list")
    object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: Int) = "event_detail/$eventId"
    }
    object ReviewForm : Screen("review_form/{eventId}") {
        fun createRoute(eventId: Int) = "review_form/$eventId"
    }
    object ReviewSuccess : Screen("review_success")
    object Settings : Screen("settings")
    object AdminDashboard : Screen("admin_dashboard")
    object AdminEventList : Screen("admin_event_list")
    object EventForm : Screen("event_form?eventId={eventId}") {
        fun createRoute(eventId: Int? = null): String =
            if (eventId != null) "event_form?eventId=$eventId" else "event_form"
    }
    object CategoryList : Screen("category_list")
    object AdminReviews : Screen("admin_reviews")
}