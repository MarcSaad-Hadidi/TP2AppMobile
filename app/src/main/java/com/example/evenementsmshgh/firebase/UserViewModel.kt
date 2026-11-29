package com.example.evenementsmshgh.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.evenementsmshgh.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow

class UserViewModel : ViewModel() {

    val db = Firebase.firestore
    val auth = Firebase.auth

    val profile = MutableStateFlow<UserProfile?>(null)
    val loading = MutableStateFlow(false)
    val message = MutableStateFlow<Int?>(null)
    val criteriaMessage = MutableStateFlow<Int?>(null)

    fun loadProfile() {
        profile.value = null
        message.value = null
        criteriaMessage.value = null
        loading.value = false

        val user = auth.currentUser ?: return

        loading.value = true

        db.collection("utilisateurs")
            .document(user.uid)
            .get()
            .addOnSuccessListener { document ->
                if (auth.currentUser?.uid == user.uid) {
                    if (document.exists()) {
                        profile.value =
                            document.toObject(UserProfile::class.java)
                        loading.value = false
                    } else {
                        val newProfile = UserProfile(
                            uid = user.uid,
                            email = user.email.orEmpty()
                        )
                        createProfile(newProfile)
                    }
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == user.uid) {
                    loading.value = false
                    message.value = R.string.profile_error
                    Log.e("Firestore", "Error loading profile", e)
                }
            }
    }

    private fun createProfile(userProfile: UserProfile) {
        db.collection("utilisateurs")
            .document(userProfile.uid)
            .set(userProfile)
            .addOnSuccessListener {
                if (auth.currentUser?.uid == userProfile.uid) {
                    profile.value = userProfile
                    loading.value = false
                    Log.d("Firestore", "Profile created")
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == userProfile.uid) {
                    loading.value = false
                    message.value = R.string.profile_error
                    Log.e("Firestore", "Error creating profile", e)
                }
            }
    }

    fun updateName(name: String) {
        val user = auth.currentUser ?: return
        val oldProfile = profile.value ?: return

        if (loading.value || oldProfile.uid != user.uid) return

        loading.value = true
        message.value = null

        db.collection("utilisateurs")
            .document(user.uid)
            .update("name", name.trim())
            .addOnSuccessListener {
                if (auth.currentUser?.uid == user.uid) {
                    profile.value = oldProfile.copy(name = name.trim())
                    message.value = R.string.profile_saved
                    loading.value = false
                    Log.d("Firestore", "Profile updated")
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == user.uid) {
                    loading.value = false
                    message.value = R.string.profile_error
                    Log.e("Firestore", "Error updating profile", e)
                }
            }
    }

    fun updateCriteria(criteria: SearchCriteria) {
        val user = auth.currentUser ?: return
        val oldProfile = profile.value ?: return

        if (loading.value || oldProfile.uid != user.uid) return

        loading.value = true
        criteriaMessage.value = null

        db.collection("utilisateurs")
            .document(user.uid)
            .update("criteria", criteria)
            .addOnSuccessListener {
                if (auth.currentUser?.uid == user.uid) {
                    profile.value = oldProfile.copy(criteria = criteria)
                    criteriaMessage.value = R.string.criteria_saved
                    loading.value = false
                    Log.d("Firestore", "Criteria updated")
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == user.uid) {
                    criteriaMessage.value = R.string.criteria_error
                    loading.value = false
                    Log.e("Firestore", "Error updating criteria", e)
                }
            }
    }
}