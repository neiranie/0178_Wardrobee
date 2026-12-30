package com.example.a0178_wardrobee.ui.navigation

// Nama setiap halaman untuk Navigation Compose
object Routes {
    // Halaman login
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Halaman di menu bawah
    const val HOME = "home"
    const val CLOTHES = "clothes"
    const val OUTFITS = "outfits"
    const val SCHEDULE = "schedule"
    const val PROFILE = "profile"

    // Halaman lain
    const val CATEGORIES = "categories"
    const val WISHLIST = "wishlist"
    const val MANAGE_USERS = "manage_users"
    const val SCHEDULE_FILE = "schedule_file"

    // Halaman form. Tanpa id = tambah data, dengan id = ubah data.
    const val CLOTHES_FORM = "clothes_form"
    const val OUTFIT_FORM = "outfit_form"
    const val SCHEDULE_FORM = "schedule_form"
    const val ARG_ID = "id"

    fun clothesForm(id: Long? = null) = if (id == null) CLOTHES_FORM else "$CLOTHES_FORM?$ARG_ID=$id"
    fun outfitForm(id: Long? = null) = if (id == null) OUTFIT_FORM else "$OUTFIT_FORM?$ARG_ID=$id"
    fun scheduleForm(id: Long? = null) = if (id == null) SCHEDULE_FORM else "$SCHEDULE_FORM?$ARG_ID=$id"

    // Halaman yang menampilkan menu bawah
    val bottomRoutes = listOf(HOME, CLOTHES, OUTFITS, SCHEDULE, PROFILE)
}