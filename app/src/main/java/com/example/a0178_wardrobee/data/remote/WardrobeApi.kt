package com.example.a0178_wardrobee.data.remote

import com.example.a0178_wardrobee.data.model.Category
import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.data.model.Outfit
import com.example.a0178_wardrobee.data.model.OutfitItem
import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.data.model.Schedule
import com.example.a0178_wardrobee.data.model.Wishlist
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// Endpoint REST Supabase (SRS 4.4).
// Filter ditulis dengan format Supabase, contoh: id = "eq.5", nama = "ilike.*kaos*".
// Parameter bernilai null tidak ikut dikirim.
// Saat mengubah data, kirim data dengan id = null, karena kolom id tidak boleh diubah.
interface WardrobeApi {

    // ----- Profil dan Manage Users -----
    // Profil milik akun yang sedang login
    @GET("rest/v1/profiles")
    suspend fun getProfile(@Query("id") id: String): Response<List<Profile>>

    // Semua profil pengguna (hanya bisa dibaca Admin)
    @GET("rest/v1/profiles")
    suspend fun getAllProfiles(
        @Query("order") order: String = "created_at.asc"
    ): Response<List<Profile>>

    // Mengubah role pengguna, body berisi {"role": "user"} atau {"role": "admin"}
    @PATCH("rest/v1/profiles")
    suspend fun updateRole(
        @Query("id") id: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // ----- Kategori -----
    // Daftar kategori, atau satu kategori jika id diisi
    @GET("rest/v1/categories")
    suspend fun getCategories(
        @Query("id") id: String? = null,
        @Query("order") order: String = "nama.asc"
    ): Response<List<Category>>

    // Menambah kategori
    @POST("rest/v1/categories")
    suspend fun addCategory(@Body category: Category): Response<Unit>

    // Mengubah kategori berdasarkan id
    @PATCH("rest/v1/categories")
    suspend fun updateCategory(
        @Query("id") id: String,
        @Body category: Category
    ): Response<Unit>

    // Menghapus kategori berdasarkan id
    @DELETE("rest/v1/categories")
    suspend fun deleteCategory(@Query("id") id: String): Response<Unit>

    // ----- Pakaian -----
    // Daftar pakaian beserta nama kategorinya, bisa dicari berdasarkan nama atau warna.
    // or = gabungan dua syarat, contoh: (nama.ilike.*blue*,warna.ilike.*blue*)
    @GET("rest/v1/clothes")
    suspend fun getClothes(
        @Query("id") id: String? = null,
        @Query("select") select: String = "*,categories(nama)",
        @Query("or") or: String? = null,
        @Query("order") order: String = "nama.asc"
    ): Response<List<Clothes>>

    // Menambah pakaian
    @POST("rest/v1/clothes")
    suspend fun addClothes(@Body clothes: Clothes): Response<Unit>

    // Mengubah pakaian berdasarkan id
    @PATCH("rest/v1/clothes")
    suspend fun updateClothes(
        @Query("id") id: String,
        @Body clothes: Clothes
    ): Response<Unit>

    // Menghapus pakaian berdasarkan id
    @DELETE("rest/v1/clothes")
    suspend fun deleteClothes(@Query("id") id: String): Response<Unit>

    // ----- Outfit -----
    // Daftar outfit beserta pakaian dan kategorinya
    @GET("rest/v1/outfits")
    suspend fun getOutfits(
        @Query("id") id: String? = null,
        @Query("select") select: String = "*,outfit_items(*,clothes(*,categories(nama)))",
        @Query("order") order: String = "nama.asc"
    ): Response<List<Outfit>>

    // Server mengirim balik data outfit baru, karena id-nya dipakai untuk outfit_items
    @Headers("Prefer: return=representation")
    @POST("rest/v1/outfits")
    suspend fun addOutfit(@Body outfit: Outfit): Response<List<Outfit>>

    // Mengubah data outfit (nama, tema, catatan) berdasarkan id
    @PATCH("rest/v1/outfits")
    suspend fun updateOutfit(
        @Query("id") id: String,
        @Body outfit: Outfit
    ): Response<Unit>

    // Menghapus outfit berdasarkan id
    @DELETE("rest/v1/outfits")
    suspend fun deleteOutfit(@Query("id") id: String): Response<Unit>

    // ----- Pakaian di dalam outfit -----
    // Menambah beberapa pakaian ke outfit sekaligus
    @POST("rest/v1/outfit_items")
    suspend fun addOutfitItems(@Body items: List<OutfitItem>): Response<Unit>

    // Menghapus semua pakaian dari satu outfit
    @DELETE("rest/v1/outfit_items")
    suspend fun deleteOutfitItems(@Query("outfit_id") outfitId: String): Response<Unit>

    // ----- Jadwal Outfit -----
    // select mengambil nama outfit dan nama pakaiannya sekaligus (dipakai juga untuk file)
    @GET("rest/v1/schedules")
    suspend fun getSchedules(
        @Query("id") id: String? = null,
        @Query("select") select: String = "*,outfits(nama,outfit_items(clothes(nama)))",
        @Query("tanggal") tanggal: String? = null,
        @Query("order") order: String = "tanggal.asc"
    ): Response<List<Schedule>>

    // Menambah jadwal
    @POST("rest/v1/schedules")
    suspend fun addSchedule(@Body schedule: Schedule): Response<Unit>

    // Mengubah jadwal berdasarkan id
    @PATCH("rest/v1/schedules")
    suspend fun updateSchedule(
        @Query("id") id: String,
        @Body schedule: Schedule
    ): Response<Unit>

    // Menghapus jadwal berdasarkan id
    @DELETE("rest/v1/schedules")
    suspend fun deleteSchedule(@Query("id") id: String): Response<Unit>

    // ----- Wishlist -----
    // Daftar wishlist, yang terbaru di atas
    @GET("rest/v1/wishlists")
    suspend fun getWishlists(
        @Query("id") id: String? = null,
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Wishlist>>

    // Menambah wishlist
    @POST("rest/v1/wishlists")
    suspend fun addWishlist(@Body wishlist: Wishlist): Response<Unit>

    // Mengubah wishlist berdasarkan id (termasuk ubah status)
    @PATCH("rest/v1/wishlists")
    suspend fun updateWishlist(
        @Query("id") id: String,
        @Body wishlist: Wishlist
    ): Response<Unit>

    // Menghapus wishlist berdasarkan id
    @DELETE("rest/v1/wishlists")
    suspend fun deleteWishlist(@Query("id") id: String): Response<Unit>
}