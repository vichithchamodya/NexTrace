package com.example.nextrace.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object AssetList : Screen("asset_list")
    object AddAsset : Screen("add_asset")
    object EditAsset : Screen("edit_asset/{assetId}") {
        fun createRoute(assetId: String) = "edit_asset/$assetId"
    }
    object AssetDetail : Screen("asset_detail/{assetId}") {
        fun createRoute(assetId: String) = "asset_detail/$assetId"
    }
    object Assign : Screen("assign/{assetId}") {
        fun createRoute(assetId: String) = "assign/$assetId"
    }
    object AssignPick : Screen("assign_pick") // pick from list then assign
    object Audit : Screen("audit")
    object Camera : Screen("camera/{mode}") {
        fun createRoute(mode: String) = "camera/$mode"
        const val MODE_PHOTO = "photo"
        const val MODE_BARCODE = "barcode"
    }
}

