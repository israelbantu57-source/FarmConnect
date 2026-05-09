package com.example.farmconnect.data

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.farmconnect.models.ProblemModel
import com.example.farmconnect.navigation.ROUTE_PROBLEM_LIST
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class ProblemViewModel : ViewModel() {

    private val _problems = MutableStateFlow<List<ProblemModel>>(emptyList())
    val problems: StateFlow<List<ProblemModel>> = _problems.asStateFlow()

    private val cloudinaryUrl = "https://api.cloudinary.com/v1_1/ds2e3144s/image/upload"
    private val uploadPreset = "farmconnect_images"
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().getReference("Problems")
    private val usersDb = FirebaseDatabase.getInstance().getReference("Users")

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun showToast(context: Context, msg: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    fun postProblem(
        title: String,
        desc: String,
        animalType: String,
        imageUri: Uri?,
        context: Context,
        nav: NavController
    ) {
        if (title.isBlank() || desc.isBlank() || animalType.isBlank() || imageUri == null) {
            showToast(context, "Please fill all fields and add an image")
            return
        }
        val uid = auth.currentUser?.uid ?: run {
            showToast(context, "Login required")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userSnap = usersDb.child(uid).get().await()
                val name = userSnap.child("name").getValue(String::class.java) ?: "Unknown"
                val phone = userSnap.child("phone").getValue(String::class.java) ?: ""
                val imgUrl = uploadToCloudinary(context, imageUri)

                val ref = db.push()
                val problem = ProblemModel(
                    id = ref.key ?: "",
                    farmerId = uid,
                    farmerName = name,
                    farmerPhone = phone,
                    title = title,
                    description = desc,
                    animalType = animalType,
                    imageUrl = imgUrl,
                    status = "open",
                    timestamp = System.currentTimeMillis()
                )
                ref.setValue(problem).await()
                withContext(Dispatchers.Main) {
                    showToast(context, "Posted successfully")
                    nav.navigate(ROUTE_PROBLEM_LIST) {
                        popUpTo(ROUTE_PROBLEM_LIST) { inclusive = true }
                    }
                }
            } catch (e: Exception) {
                Log.e("ProblemVM", "Error posting: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to post: ${e.localizedMessage}")
                    }
                }
            }
        }
    }

    fun fetchProblems(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snap = db.get().await()
                val list = snap.children.mapNotNull { child ->
                    child.getValue(ProblemModel::class.java)?.apply {
                        id = child.key ?: ""
                    }
                }
                _problems.value = list
            } catch (e: Exception) {
                Log.e("ProblemVM", "Fetch failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to load problems")
                    }
                }
            }
        }
    }

    fun fetchOpenProblems(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snap = db.get().await()
                val list = snap.children.mapNotNull { child ->
                    child.getValue(ProblemModel::class.java)?.apply {
                        id = child.key ?: ""
                    }
                }.filter { it.status == "open" }
                _problems.value = list
            } catch (e: Exception) {
                Log.e("ProblemVM", "Fetch open failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to load open problems")
                    }
                }
            }
        }
    }

    fun fetchVetJobs(vetId: String, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snap = db.get().await()
                val list = snap.children.mapNotNull { child ->
                    child.getValue(ProblemModel::class.java)?.apply {
                        id = child.key ?: ""
                    }
                }.filter { it.assignedVetId == vetId || it.requestedByVetId == vetId }
                _problems.value = list
            } catch (e: Exception) {
                Log.e("ProblemVM", "Fetch jobs failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to load your jobs")
                    }
                }
            }
        }
    }

    fun requestJob(problemId: String, vetId: String, vetName: String, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ref = db.child(problemId)
                val snap = ref.get().await()
                val currentStatus = snap.child("status").getValue(String::class.java)

                if (currentStatus != "open") {
                    withContext(Dispatchers.Main) {
                        showToast(context, "Job no longer available")
                    }
                    return@launch
                }

                ref.updateChildren(mapOf(
                    "status" to "pending_approval",
                    "requestedByVetId" to vetId,
                    "requestedByVetName" to vetName
                )).await()

                withContext(Dispatchers.Main) {
                    showToast(context, "Job requested. Waiting for farmer approval.")
                }
            } catch (e: Exception) {
                Log.e("ProblemVM", "Request failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to request job")
                    }
                }
            }
        }
    }

    fun approveJob(problemId: String, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snap = db.child(problemId).get().await()
                val vetId = snap.child("requestedByVetId").getValue(String::class.java) ?: ""
                val vetName = snap.child("requestedByVetName").getValue(String::class.java) ?: ""

                db.child(problemId).updateChildren(mapOf(
                    "status" to "in_progress",
                    "assignedVetId" to vetId,
                    "assignedVetName" to vetName,
                    "requestedByVetId" to "",
                    "requestedByVetName" to ""
                )).await()

                fetchProblems(context)
                withContext(Dispatchers.Main) {
                    showToast(context, "Job approved and assigned")
                }
            } catch (e: Exception) {
                Log.e("ProblemVM", "Approve failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to approve")
                    }
                }
            }
        }
    }

    fun declineJob(problemId: String, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                db.child(problemId).updateChildren(mapOf(
                    "status" to "open",
                    "requestedByVetName" to "",
                    "requestedByVetId" to ""
                )).await()
                fetchProblems(context)
                withContext(Dispatchers.Main) {
                    showToast(context, "Job request declined")
                }
            } catch (e: Exception) {
                Log.e("ProblemVM", "Decline failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to decline")
                    }
                }
            }
        }
    }

    fun updateProblem(
        id: String,
        title: String,
        desc: String,
        animal: String,
        imgUrl: String,
        context: Context
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snap = db.child(id).get().await()
                val status = snap.child("status").getValue(String::class.java)
                val farmerId = snap.child("farmerId").getValue(String::class.java)
                val currentUid = auth.currentUser?.uid

                if (status != "open") {
                    withContext(Dispatchers.Main) {
                        showToast(context, "Cannot edit assigned job")
                    }
                    return@launch
                }
                if (farmerId != currentUid) {
                    withContext(Dispatchers.Main) {
                        showToast(context, "Unauthorized")
                    }
                    return@launch
                }

                val existing = snap.child("imageUrl").getValue(String::class.java) ?: ""
                db.child(id).updateChildren(mapOf(
                    "title" to title,
                    "description" to desc,
                    "animalType" to animal,
                    "imageUrl" to imgUrl.ifBlank { existing }
                )).await()

                withContext(Dispatchers.Main) {
                    showToast(context, "Updated successfully")
                }
            } catch (e: Exception) {
                Log.e("ProblemVM", "Update failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to update")
                    }
                }
            }
        }
    }

    fun deleteProblem(id: String, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snap = db.child(id).get().await()
                val status = snap.child("status").getValue(String::class.java)
                val farmerId = snap.child("farmerId").getValue(String::class.java)
                val currentUid = auth.currentUser?.uid

                if (status != "open") {
                    withContext(Dispatchers.Main) {
                        showToast(context, "Cannot delete assigned job")
                    }
                    return@launch
                }
                if (farmerId != currentUid) {
                    withContext(Dispatchers.Main) {
                        showToast(context, "Unauthorized")
                    }
                    return@launch
                }

                db.child(id).removeValue().await()
                _problems.value = _problems.value.filterNot { it.id == id }

                withContext(Dispatchers.Main) {
                    showToast(context, "Deleted successfully")
                }
            } catch (e: Exception) {
                Log.e("ProblemVM", "Delete failed: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    if (e.message?.contains("Permission denied") == true) {
                        showToast(context, "Database access denied. Check Firebase rules.")
                    } else {
                        showToast(context, "Failed to delete")
                    }
                }
            }
        }
    }

    private suspend fun uploadToCloudinary(ctx: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val bytes = ctx.contentResolver.openInputStream(uri)?.readBytes()
            ?: throw IOException("Cannot read file")

        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                "image.jpg",
                bytes.toRequestBody("image/*".toMediaTypeOrNull())
            )
            .addFormDataPart("upload_preset", uploadPreset)
            .build()

        val req = Request.Builder()
            .url(cloudinaryUrl)
            .post(body)
            .build()

        val res = client.newCall(req).execute()

        if (!res.isSuccessful) {
            throw IOException("Upload failed: ${res.code}")
        }

        val json = res.body?.string() ?: ""
        Regex("\"secure_url\":\"(.*?)\"")
            .find(json)
            ?.groupValues
            ?.get(1)
            ?: throw IOException("No URL found")
    }
}