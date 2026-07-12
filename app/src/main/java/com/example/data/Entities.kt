package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val role: String, // "STUDENT" or "ADMIN"
    val subscriptionStatus: String, // "FREE" or "PREMIUM"
    val subscriptionExpiry: Long
)

@Entity(tableName = "study_groups")
data class StudyGroup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filiere: String,
    val description: String
)

@Entity(tableName = "documents")
data class Document(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val groupId: Int,
    val addedBy: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val author: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val groupId: Int
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val author: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val postId: Int
)

@Entity(tableName = "subscriptions")
data class Subscription(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val type: String, // "MONTHLY"
    val paymentStatus: String, // "COMPLETED", "PENDING", "FAILED"
    val operator: String, // "MTN", "MOOV", "CELTIIS"
    val phoneNumber: String,
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis()
)
