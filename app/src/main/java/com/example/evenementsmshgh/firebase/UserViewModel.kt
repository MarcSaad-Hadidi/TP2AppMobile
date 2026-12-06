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

    val previousName = MutableStateFlow<String?>(null)
    val previousCriteria = MutableStateFlow<SearchCriteria?>(null)
    val favoriteMessage = MutableStateFlow<Int?>(null)
    private var previousFavorite: Event? = null
    private var undoFavoriteAdd = false

    fun loadProfile() {
        profile.value = null
        message.value = null
        criteriaMessage.value = null
        loading.value = false
        previousName.value = null
        previousCriteria.value = null
        favoriteMessage.value = null
        previousFavorite = null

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

    fun updateName(name: String, allowUndo: Boolean = true) {
        val user = auth.currentUser ?: return
        val oldProfile = profile.value ?: return

        if (loading.value || oldProfile.uid != user.uid) return

        loading.value = true
        message.value = null
        previousName.value = null

        db.collection("utilisateurs")
            .document(user.uid)
            .update("name", name.trim())
            .addOnSuccessListener {
                if (auth.currentUser?.uid == user.uid) {
                    profile.value = oldProfile.copy(name = name.trim())

                    if (allowUndo) previousName.value = oldProfile.name

                    message.value = if (allowUndo)
                        R.string.profile_saved
                    else
                        R.string.change_undone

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

    fun updateCriteria(
        criteria: SearchCriteria,
        allowUndo: Boolean = true
    ) {
        val user = auth.currentUser ?: return
        val oldProfile = profile.value ?: return

        if (loading.value || oldProfile.uid != user.uid) return

        loading.value = true
        criteriaMessage.value = null
        previousCriteria.value = null

        db.collection("utilisateurs")
            .document(user.uid)
            .update("criteria", criteria)
            .addOnSuccessListener {
                if (auth.currentUser?.uid == user.uid) {
                    profile.value = oldProfile.copy(criteria = criteria)

                    if (allowUndo) previousCriteria.value = oldProfile.criteria

                    criteriaMessage.value = if (allowUndo)
                        R.string.criteria_saved
                    else
                        R.string.change_undone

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

    fun updateFavorite(
        userId: String,
        event: Event,
        add: Boolean,
        allowUndo: Boolean = true
    ) {
        val user = auth.currentUser ?: return
        val oldProfile = profile.value ?: return

        if (loading.value ||
            user.uid != userId ||
            oldProfile.uid != userId ||
            event.id == ""
        ) return

        val favorites = mutableListOf<Event>()
        var oldFavorite: Event? = null

        for (favorite in oldProfile.favorites) {
            if (favorite.id == event.id) {
                oldFavorite = favorite
            } else {
                favorites.add(favorite)
            }
        }

        if (add && oldFavorite != null) return
        if (!add && oldFavorite == null) return

        val savedEvent = event.copy(
            cacheKey = "",
            localId = 0
        )

        if (add) favorites.add(savedEvent)

        loading.value = true
        favoriteMessage.value = null
        previousFavorite = null

        db.collection("utilisateurs")
            .document(user.uid)
            .update("favorites", favorites)
            .addOnSuccessListener {
                if (auth.currentUser?.uid == user.uid) {
                    profile.value = oldProfile.copy(favorites = favorites)

                    if (allowUndo) {
                        previousFavorite = if (add) savedEvent else oldFavorite
                        undoFavoriteAdd = !add
                    }

                    favoriteMessage.value = if (!allowUndo)
                        R.string.change_undone
                    else if (add)
                        R.string.favorite_added
                    else
                        R.string.favorite_removed

                    loading.value = false
                    Log.d("Firestore", "Favorites updated")
                }
            }
            .addOnFailureListener { e ->
                if (auth.currentUser?.uid == user.uid) {
                    loading.value = false
                    favoriteMessage.value = R.string.favorites_error
                    Log.e("Firestore", "Error updating favorites", e)
                }
            }
    }

    fun finishNameFeedback(undo: Boolean) {
        val oldName = previousName.value

        message.value = null
        previousName.value = null

        if (undo && oldName != null) {
            updateName(oldName, false)
        }
    }

    fun finishCriteriaFeedback(undo: Boolean) {
        val oldCriteria = previousCriteria.value

        criteriaMessage.value = null
        previousCriteria.value = null

        if (undo && oldCriteria != null) {
            updateCriteria(oldCriteria, false)
        }
    }

    fun finishFavoriteFeedback(undo: Boolean) {
        val oldEvent = previousFavorite
        val add = undoFavoriteAdd
        val userId = profile.value?.uid ?: ""

        favoriteMessage.value = null
        previousFavorite = null

        if (undo && oldEvent != null) {
            updateFavorite(userId, oldEvent, add, false)
        }
    }
}