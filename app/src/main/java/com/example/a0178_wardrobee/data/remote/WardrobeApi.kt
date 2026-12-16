package com.example.a0178_wardrobee.data.remote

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
// Saat mengubah data, kirim data dengan id = null, karena kolom id tidak boleh diubah.
interface WardrobeApi {

    // ----- Profil dan Manage Users -----
    @GET("rest/v1/profiles")
    suspend fun getProfile(@Query("id") id: String): Response<List<Profile>>

    @GET("rest/v1/profiles")
    suspend fun getAllProfiles(
        @Query("order") order: String = "created_at.asc"
    ): Response<List<Profile>>

    @PATCH("rest/v1/profiles")
    suspend fun updateRole(
        @Query("id") id: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    // ----- Kategori -----
    @GET("rest/v1/categories")
    suspend fun getCategories(
        @Query("order") order: String = "nama.asc"
    ): Response<List<Category>>

    @POST("rest/v1/categories")
    suspend fun addCategory(@Body category: Category): Response<Unit>

    @PATCH("rest/v1/categories")
    suspend fun updateCategory(
        @Query("id") id: String,
        @Body category: Category
    ): Response<Unit>

    @DELETE("rest/v1/categories")
    suspend fun deleteCategory(@Query("id") id: String): Response<Unit>

    // ----- Pakaian -----
    @GET("rest/v1/clothes")
    suspend fun getClothes(
        @Query("select") select: String = "*,categories(nama)",
        @Query("nama") nama: String? = null,
        @Query("order") order: String = "nama.asc"
    ): Response<List<Clothes>>

    @POST("rest/v1/clothes")
    suspend fun addClothes(@Body clothes: Clothes): Response<Unit>

    @PATCH("rest/v1/clothes")
    suspend fun updateClothes(
        @Query("id") id: String,
        @Body clothes: Clothes
    ): Response<Unit>

    @DELETE("rest/v1/clothes")
    suspend fun deleteClothes(@Query("id") id: String): Response<Unit>

    // ----- Outfit -----
    @GET("rest/v1/outfits")
    suspend fun getOutfits(
        @Query("select") select: String = "*,outfit_items(*,clothes(*,categories(nama)))",
        @Query("order") order: String = "nama.asc"
    ): Response<List<Outfit>>

    // Server mengirim balik data outfit baru, karena id-nya dipakai untuk outfit_items
    @Headers("Prefer: return=representation")
    @POST("rest/v1/outfits")
    suspend fun addOutfit(@Body outfit: Outfit): Response<List<Outfit>>

    @PATCH("rest/v1/outfits")
    suspend fun updateOutfit(
        @Query("id") id: String,
        @Body outfit: Outfit
    ): Response<Unit>

    @DELETE("rest/v1/outfits")
    suspend fun deleteOutfit(@Query("id") id: String): Response<Unit>

    // ----- Pakaian di dalam outfit -----
    @POST("rest/v1/outfit_items")
    suspend fun addOutfitItems(@Body items: List<OutfitItem>): Response<Unit>

    @DELETE("rest/v1/outfit_items")
    suspend fun deleteOutfitItems(@Query("outfit_id") outfitId: String): Response<Unit>

    // ----- Jadwal Outfit -----
    @GET("rest/v1/schedules")
    suspend fun getSchedules(
        @Query("select") select: String = "*,outfits(nama)",
        @Query("tanggal") tanggal: String? = null,
        @Query("order") order: String = "tanggal.asc"
    ): Response<List<Schedule>>

    @POST("rest/v1/schedules")
    suspend fun addSchedule(@Body schedule: Schedule): Response<Unit>

    @PATCH("rest/v1/schedules")
    suspend fun updateSchedule(
        @Query("id") id: String,
        @Body schedule: Schedule
    ): Response<Unit>

    @DELETE("rest/v1/schedules")
    suspend fun deleteSchedule(@Query("id") id: String): Response<Unit>

    // ----- Wishlist -----
    @GET("rest/v1/wishlists")
    suspend fun getWishlists(
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Wishlist>>

    @POST("rest/v1/wishlists")
    suspend fun addWishlist(@Body wishlist: Wishlist): Response<Unit>

    @PATCH("rest/v1/wishlists")
    suspend fun updateWishlist(
        @Query("id") id: String,
        @Body wishlist: Wishlist
    ): Response<Unit>

    @DELETE("rest/v1/wishlists")
    suspend fun deleteWishlist(@Query("id") id: String): Response<Unit>
}