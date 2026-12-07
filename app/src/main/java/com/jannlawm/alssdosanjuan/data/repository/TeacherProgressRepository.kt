package com.jannlawm.alssdosanjuan.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.jannlawm.alssdosanjuan.data.model.AnnouncementItem
import com.jannlawm.alssdosanjuan.data.model.SaveRemarkRequest
import com.jannlawm.alssdosanjuan.data.model.StudentPhotoUploadData
import com.jannlawm.alssdosanjuan.data.model.TeacherModuleProgress
import com.jannlawm.alssdosanjuan.data.model.TeacherProgressMeta
import com.jannlawm.alssdosanjuan.data.model.TeacherStudentItem
import com.jannlawm.alssdosanjuan.data.remote.ApiClient
import com.jannlawm.alssdosanjuan.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class TeacherProgressRepository(private val context: Context) {
    private val apiService: ApiService
        get() = ApiClient.getApiService(context)

    data class ProgressPage(
        val rows: List<TeacherModuleProgress>,
        val meta: TeacherProgressMeta
    )

    suspend fun fetchStudents(query: String? = null): Result<List<TeacherStudentItem>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getTeacherStudents(query = query?.ifBlank { null })
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data)
            } else {
                Result.failure(Exception("Could not load assigned students (${response.code()})."))
            }
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun fetchProgress(page: Int, query: String, learnerId: Int? = null): Result<ProgressPage> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getTeacherModuleProgress(
                page = page,
                query = query.ifBlank { null },
                learnerId = learnerId
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(ProgressPage(body.data, body.meta ?: TeacherProgressMeta()))
            } else {
                Result.failure(Exception("Could not load learner progress (${response.code()})."))
            }
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun fetchAnnouncements(): Result<List<AnnouncementItem>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAnnouncements(audience = "teachers")
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data)
            } else {
                Result.failure(Exception("Could not load announcements (${response.code()})."))
            }
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun saveStudentRemark(learnerId: Int, remarks: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.saveTeacherStudentRemark(learnerId, SaveRemarkRequest(remarks))
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                Result.success(body.message ?: "Evaluation remarks saved.")
            } else {
                Result.failure(Exception("Could not save remarks (${response.code()})."))
            }
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    suspend fun uploadStudentPhoto(learnerId: Int, photoUri: Uri): Result<StudentPhotoUploadData> = withContext(Dispatchers.IO) {
        var tempFile: File? = null
        try {
            val resolver = context.applicationContext.contentResolver
            val decoded = resolver.openInputStream(photoUri)?.use { BitmapFactory.decodeStream(it) }
                ?: return@withContext Result.failure(Exception("Unable to read selected photo."))

            val maxDim = 1080
            val scaled = if (decoded.width > maxDim || decoded.height > maxDim) {
                val ratio = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height)
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * ratio).toInt().coerceAtLeast(1),
                    (decoded.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                decoded
            }

            tempFile = File(context.applicationContext.cacheDir, "student_photo_${learnerId}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(tempFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            if (scaled != decoded) scaled.recycle()
            decoded.recycle()

            val bodyPart = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val multipart = MultipartBody.Part.createFormData("photo", tempFile.name, bodyPart)
            val response = apiService.uploadTeacherStudentPhoto(learnerId, multipart)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception("Photo upload failed (${response.code()})."))
            }
        } catch (error: Exception) {
            Result.failure(error)
        } finally {
            tempFile?.delete()
        }
    }
}
