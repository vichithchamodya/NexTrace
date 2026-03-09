package com.example.nextrace.presentation.navigation

sealed class Screen(val route: String) {
    // Auth
    object Login : Screen("login")
    object Register : Screen("register")

    // Main bottom nav tabs
    object AssetList : Screen("asset_list")
    object AssignPick : Screen("assign_pick")
    object Audit : Screen("audit")
    object Damaged : Screen("damaged")

    // Asset CRUD
    object AddAsset : Screen("add_asset")
    object EditAsset : Screen("edit_asset/{assetId}") {
        fun createRoute(assetId: String) = "edit_asset/$assetId"
    }
    object AssetDetail : Screen("asset_detail/{assetId}") {
        fun createRoute(assetId: String) = "asset_detail/$assetId"
    }

    // Assign
    object Assign : Screen("assign/{assetId}") {
        fun createRoute(assetId: String) = "assign/$assetId"
    }

    // Damage
    object ReportDamage : Screen("report_damage/{assetId}") {
        fun createRoute(assetId: String) = "report_damage/$assetId"
    }

    // Camera
    object Camera : Screen("camera/{mode}") {
        fun createRoute(mode: String) = "camera/$mode"
        const val MODE_PHOTO = "photo"
        const val MODE_BARCODE = "barcode"
    }
}
