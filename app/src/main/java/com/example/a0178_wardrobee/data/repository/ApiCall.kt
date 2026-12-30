package com.example.a0178_wardrobee.data.repository

import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

// Fungsi bantu untuk memanggil API Supabase dan mengubah hasilnya menjadi Result.
// - errorMessage: pesan umum kalau permintaan gagal
// - onConflict  : pesan khusus kalau server membalas 409, misalnya data masih dipakai
//                 tabel lain atau nama sudah ada
suspend fun <T> apiCall(
    errorMessage: String,
    onConflict: ((String) -> String)? = null,
    call: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = call()
        val body = response.body()
        when {
            response.isSuccessful && body != null -> Result.success(body)

            // Berhasil tapi tanpa isi, misalnya DELETE yang dibalas kode 204
            response.isSuccessful -> {
                @Suppress("UNCHECKED_CAST")
                Result.success(Unit as T)
            }

            // Token tidak berlaku dan tidak bisa diperbarui
            response.code() == 401 -> Result.failure(Exception("Session expired"))

            response.code() == 409 && onConflict != null -> {
                val errorBody = response.errorBody()?.string().orEmpty()
                Result.failure(Exception(onConflict(errorBody)))
            }

            else -> Result.failure(Exception(errorMessage))
        }
    } catch (e: CancellationException) {
        // Pembatalan coroutine (misalnya layar ditutup) harus diteruskan
        throw e
    } catch (e: IOException) {
        Result.failure(Exception("No internet connection"))
    } catch (e: Exception) {
        Result.failure(Exception(errorMessage))
    }
}