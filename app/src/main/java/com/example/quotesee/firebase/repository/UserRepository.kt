package com.example.quotesee.firebase.repository

import com.example.quotesee.firebase.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepository(
    firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val usersRef = firestore.collection("quote_see_users")

    suspend fun registerUser(
        username: String,
        email: String,
        password: String,
        profilePictureUrl: String
    ): Result<User> = runCatching {
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val id = authResult.user?.uid ?: throw Exception("UID not found")

        val user = User(
            id = id,
            username = username,
            email = email,
            password = password,
            profilePictureUri = profilePictureUrl
        )
        usersRef.document(id).set(user).await()
        user
    }

    suspend fun loginUser(email: String, password: String): Result<User> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: throw Exception("Login failed: no UID")
        val snapshot = usersRef.document(uid).get().await()
        snapshot.toObject(User::class.java) ?: throw Exception("User not found in Firestore")
    }

    fun getCurrentLoggedUser(): Flow<User?> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = usersRef.document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) close(error)
                else trySend(snapshot?.toObject(User::class.java))
            }

        awaitClose { listener.remove() }
    }

    suspend fun getUser(userId: String): User? {
        val doc = usersRef.document(userId).get().await()
        return doc.toObject(User::class.java)
    }

    fun getUserById(uid: String): Flow<Result<User>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Result.failure(IllegalArgumentException("Invalid UID: cannot be blank or empty")))
            close()
            return@callbackFlow
        }

        val listener: ListenerRegistration = FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }

                if (snapshot == null || !snapshot.exists()) {
                    trySend(Result.failure(Exception("User document not found for UID: $uid")))
                    return@addSnapshotListener
                }

                val user = snapshot.toObject(User::class.java)
                if (user == null) {
                    trySend(Result.failure(Exception("Failed to convert Firestore document to UserEntityFirebase")))
                } else {
                    trySend(Result.success(user))
                }
            }

        awaitClose { listener.remove() }
    }

    suspend fun updateUser(user: User) {
        usersRef.document(user.id).set(user)
            .addOnSuccessListener { println("Queued user update successfully") }
            .addOnFailureListener { e -> println("Failed to update: ${e.message}") }
            .await()
    }

    fun logout() {
        auth.signOut()
    }
}