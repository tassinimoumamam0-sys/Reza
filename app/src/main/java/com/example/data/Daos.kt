package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserByIdFlow(id: String): Flow<User?>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
}

@Dao
interface GroupDao {
    @Query("SELECT * FROM study_groups")
    fun getAllGroups(): Flow<List<StudyGroup>>

    @Query("SELECT * FROM study_groups WHERE id = :id")
    fun getGroupById(id: Int): Flow<StudyGroup?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: StudyGroup): Long

    @Delete
    suspend fun deleteGroup(group: StudyGroup)
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE groupId = :groupId ORDER BY timestamp DESC")
    fun getDocumentsByGroupId(groupId: Int): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE groupId = :groupId")
    suspend fun getDocumentsByGroupIdSync(groupId: Int): List<Document>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: Document)

    @Delete
    suspend fun deleteDocument(document: Document)
}

@Dao
interface PostDao {
    @Query("SELECT * FROM posts WHERE groupId = :groupId ORDER BY timestamp DESC")
    fun getPostsByGroupId(groupId: Int): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post)

    @Delete
    suspend fun deletePost(post: Post)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsByPostId(postId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Delete
    suspend fun deleteComment(comment: Comment)
}

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getSubscriptionsByUserId(userId: String): Flow<List<Subscription>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(subscription: Subscription)
}
