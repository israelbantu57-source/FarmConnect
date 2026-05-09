package com.example.farmconnect.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.farmconnect.models.UserModel
import com.example.farmconnect.navigation.ROUTE_FARMER_DASHBOARD
import com.example.farmconnect.navigation.ROUTE_LOGIN
import com.example.farmconnect.navigation.ROUTE_VET_DASHBOARD
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.InputStream

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().getReference("Users")
    private val cloudinaryUrl = "https://api.cloudinary.com/v1_1/ds2e3144s/image/upload"
    private val uploadPreset = "farmconnect_images"

    fun register(
        name: String,
        email: String,
        phone: String,
        location: String,
        password: String,
        confirmPassword: String,
        role: String,
        imageUri: Uri?,
        navController: NavController,
        context: Context
    ) {
        when {
            name.isBlank() -> { Toast.makeText(context, "Please enter your name", Toast.LENGTH_SHORT).show(); return }
            email.isBlank() -> { Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show(); return }
            phone.isBlank() -> { Toast.makeText(context, "Please enter your phone", Toast.LENGTH_SHORT).show(); return }
            location.isBlank() -> { Toast.makeText(context, "Please enter your location", Toast.LENGTH_SHORT).show(); return }
            password.isBlank() -> { Toast.makeText(context, "Please enter a password", Toast.LENGTH_SHORT).show(); return }
            password != confirmPassword -> { Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show(); return }
            role.isBlank() -> { Toast.makeText(context, "Please select your role", Toast.LENGTH_SHORT).show(); return }
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: return@launch

                val profileImageUrl = imageUri?.let { uploadToCloudinary(context, it) } ?: ""

                val user = UserModel(
                    uid = uid,
                    name = name,
                    email = email,
                    phone = phone,
                    location = location,
                    role = role,
                    profileImageUrl = profileImageUrl
                )

                db.child(uid).setValue(user).await()

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    when (role) {
                        "Farmer" -> navController.navigate(ROUTE_FARMER_DASHBOARD) { popUpTo(0) }
                        "Vet" -> navController.navigate(ROUTE_VET_DASHBOARD) { popUpTo(0) }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Registration failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun login(
        email: String,
        password: String,
        navController: NavController,
        context: Context,
        onComplete: () -> Unit
    ) {
        when {
            email.isBlank() -> {
                Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show()
                onComplete()
                return
            }
            password.isBlank() -> {
                Toast.makeText(context, "Please enter your password", Toast.LENGTH_SHORT).show()
                onComplete()
                return
            }
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: run { onComplete(); return@addOnSuccessListener }
                db.child(uid).get()
                    .addOnSuccessListener { snapshot ->
                        onComplete()
                        val user = snapshot.getValue(UserModel::class.java)
                        when (user?.role) {
                            "Farmer" -> navController.navigate(ROUTE_FARMER_DASHBOARD) { popUpTo(0) }
                            "Vet" -> navController.navigate(ROUTE_VET_DASHBOARD) { popUpTo(0) }
                            else -> Toast.makeText(context, "Unknown role", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener {
                        onComplete()
                        Toast.makeText(context, "Failed to get user data", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                onComplete()
                Toast.makeText(context, "Login failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    fun logout(navController: NavController, context: Context) {
        auth.signOut()
        Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
        navController.navigate(ROUTE_LOGIN) { popUpTo(0) }
    }

    private fun uploadToCloudinary(context: Context, uri: Uri): String {
        val contentResolver = context.contentResolver
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.readBytes()
            ?: throw Exception("Could not read image")
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file", "profile_image.jpg",
                fileBytes.toRequestBody("image/*".toMediaTypeOrNull())
            )
            .addFormDataPart("upload_preset", uploadPreset)
            .build()
        val request = Request.Builder()
            .url(cloudinaryUrl)
            .post(requestBody)
            .build()
        val response = OkHttpClient().newCall(request).execute()
        if (!response.isSuccessful) throw Exception("Image upload failed")
        val responseBody = response.body?.string() ?: ""
        val secureUrl = Regex("\"secure_url\":\"(.*?)\"")
            .find(responseBody)?.groupValues?.get(1)
        return secureUrl ?: throw Exception("Failed to get image URL")
    }
}