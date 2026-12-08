package com.example.evenementsmshgh.firebase

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.evenementsmshgh.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.evenementsmshgh.data.Event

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

    fun updateName(name: String, onResult: (Boolean) -> Unit = {}) {
        val user = auth.currentUser
        val oldProfile = profile.value

        if (user == null || oldProfile == null ||
            loading.value || oldProfile.uid != user.uid
        ) {
            onResult(false)
            return
        }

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
                    onResult(true)
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == user.uid) {
                    loading.value = false
                    message.value = R.string.profile_error
                    Log.e("Firestore", "Error updating profile", e)
                    onResult(false)
                }
            }
    }

    fun updateCriteria(
        criteria: SearchCriteria,
        onResult: (Boolean) -> Unit = {}
    ) {
        val user = auth.currentUser
        val oldProfile = profile.value

        if (user == null || oldProfile == null ||
            loading.value || oldProfile.uid != user.uid
        ) {
            onResult(false)
            return
        }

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
                    onResult(true)
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == user.uid) {
                    criteriaMessage.value = R.string.criteria_error
                    loading.value = false
                    Log.e("Firestore", "Error updating criteria", e)
                    onResult(false)
                }
            }
    }

    fun updateFavorite(
        userId: String,
        event: Event,
        add: Boolean,
        onResult: (Boolean) -> Unit = {}
    ) {
        val user = auth.currentUser
        val oldProfile = profile.value

        if (user == null || oldProfile == null ||
            loading.value || user.uid != userId ||
            oldProfile.uid != userId || event.id == ""
        ) {
            onResult(false)
            return
        }

        val favorites = mutableListOf<Event>()
        var oldFavorite: Event? = null

        for (favorite in oldProfile.favorites) {
            if (favorite.id == event.id) {
                oldFavorite = favorite
            } else {
                favorites.add(favorite)
            }
        }

        if ((add && oldFavorite != null) ||
            (!add && oldFavorite == null)
        ) {
            onResult(false)
            return
        }

        val savedEvent = event.copy(cacheKey = "", localId = 0)

        if (add) favorites.add(savedEvent)

        loading.value = true

        db.collection("utilisateurs")
            .document(user.uid)
            .update("favorites", favorites)
            .addOnSuccessListener {
                if (auth.currentUser?.uid == user.uid) {
                    profile.value = oldProfile.copy(favorites = favorites)
                    loading.value = false
                    Log.d("Firestore", "Favorites updated")
                    onResult(true)
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == user.uid) {
                    loading.value = false
                    Log.e("Firestore", "Error updating favorites", e)
                    onResult(false)
                }
            }
    }
}