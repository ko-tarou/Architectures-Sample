package com.example.architectures_sample.data.repository

import com.example.architectures_sample.data.local.AppDatabase
import com.example.architectures_sample.data.local.dao.UserDao
import com.example.architectures_sample.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userDao: UserDao
) {
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser
    
    fun getCurrentUserFlow(): Flow<User?> {
        val userId = firebaseAuth.currentUser?.uid ?: return kotlinx.coroutines.flow.flowOf(null)
        return userDao.getUserById(userId)
    }
    
    suspend fun signUp(email: String, password: String, displayName: String): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("User creation failed"))
            
            val user = User(
                id = firebaseUser.uid,
                email = firebaseUser.email ?: email,
                displayName = displayName,
                photoUrl = firebaseUser.photoUrl?.toString()
            )
            
            // Save to Firestore
            firestore.collection("users").document(user.id).set(user).await()
            
            // Save to local database
            userDao.insertUser(user)
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Sign in failed"))
            
            // Fetch user from Firestore
            val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
            val user = if (userDoc.exists()) {
                userDoc.toObject(User::class.java) ?: User(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: email
                )
            } else {
                User(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: email
                )
            }
            
            // Save to local database
            userDao.insertUser(user)
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signInWithGoogle(idToken: String): Result<User> {
        return try {
            val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Google sign in failed"))
            
            val user = User(
                id = firebaseUser.uid,
                email = firebaseUser.email ?: "",
                displayName = firebaseUser.displayName,
                photoUrl = firebaseUser.photoUrl?.toString()
            )
            
            // Save to Firestore
            firestore.collection("users").document(user.id).set(user).await()
            
            // Save to local database
            userDao.insertUser(user)
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signOut() {
        firebaseAuth.signOut()
    }
    
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            // Update Firestore
            firestore.collection("users").document(user.id).set(user).await()
            
            // Update local database
            userDao.updateUser(user.copy(updatedAt = System.currentTimeMillis()))
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


