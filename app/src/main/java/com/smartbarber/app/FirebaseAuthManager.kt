package com.smartbarber.app

import com.google.firebase.auth.FirebaseAuth

object FirebaseAuthManager {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun logout() {
        auth.signOut()
    }
}

