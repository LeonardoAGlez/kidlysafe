package com.example.h20.Firebase

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.storage.storage

class FirebaseManager {
    private val storage = Firebase.storage
    private val auth = Firebase.auth
    private val storageRef = storage.reference.child("screenshots")

    fun uploadImage(imageData: ByteArray, filename: String, callback: (Boolean, String?) -> Unit) {
        val imageRef = storageRef.child(filename)

        val uploadTask = imageRef.putBytes(imageData)
        uploadTask
            .addOnSuccessListener {
                callback(true, null)
            }
            .addOnFailureListener { exception ->
                callback(false, exception.message)
            }
    }

    fun getCurrentUser() = auth.currentUser

    fun authenticateParent(email: String, password: String, callback: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(true, null)
                } else {
                    callback(false, task.exception?.message)
                }
            }
    }
}