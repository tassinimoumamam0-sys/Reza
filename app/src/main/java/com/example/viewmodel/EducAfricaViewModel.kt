package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiRepository
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatMessage(
    val sender: String, // "STUDENT" or "AI"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalCoroutinesApi::class)
class EducAfricaViewModel(
    application: Application,
    private val repository: EducAfricaRepository,
    private val geminiRepository: GeminiRepository = GeminiRepository()
) : AndroidViewModel(application) {

    // Current User State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    // Groups State
    val allGroups: StateFlow<List<StudyGroup>> = repository.getAllGroups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedGroupId = MutableStateFlow<Int?>(null)
    val selectedGroupId: StateFlow<Int?> = _selectedGroupId.asStateFlow()

    // Selected Group's Flow Data
    val selectedGroup: StateFlow<StudyGroup?> = _selectedGroupId
        .flatMapLatest { id ->
            if (id != null) repository.getGroupById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val documentsForGroup: StateFlow<List<Document>> = _selectedGroupId
        .flatMapLatest { id ->
            if (id != null) repository.getDocumentsByGroupId(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val postsForGroup: StateFlow<List<Post>> = _selectedGroupId
        .flatMapLatest { id ->
            if (id != null) repository.getPostsByGroupId(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Post for Comments
    private val _selectedPostId = MutableStateFlow<Int?>(null)
    val selectedPostId: StateFlow<Int?> = _selectedPostId.asStateFlow()

    val commentsForPost: StateFlow<List<Comment>> = _selectedPostId
        .flatMapLatest { id ->
            if (id != null) repository.getCommentsByPostId(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Tutor Chat State per Group
    private val _chatHistories = MutableStateFlow<Map<Int, List<ChatMessage>>>(emptyMap())
    val chatHistories: StateFlow<Map<Int, List<ChatMessage>>> = _chatHistories.asStateFlow()

    private val _aiTutorLoading = MutableStateFlow(false)
    val aiTutorLoading: StateFlow<Boolean> = _aiTutorLoading.asStateFlow()

    // Mobile Money Payment Simulation State
    private val _isMobileMoneyProcessing = MutableStateFlow(false)
    val isMobileMoneyProcessing: StateFlow<Boolean> = _isMobileMoneyProcessing.asStateFlow()

    private val _paymentSuccessMessage = MutableStateFlow<String?>(null)
    val paymentSuccessMessage: StateFlow<String?> = _paymentSuccessMessage.asStateFlow()

    init {
        viewModelScope.launch {
            // Run prepopulate
            repository.prepopulateIfEmpty()
            
            // Load users
            repository.getAllUsers().collect { users ->
                _allUsers.value = users
                // Set default user to Student (Amina Soglo) for demonstration
                if (_currentUser.value == null && users.isNotEmpty()) {
                    _currentUser.value = users.find { it.role == "STUDENT" } ?: users.first()
                }
            }
        }
    }

    fun switchUserRole(user: User) {
        viewModelScope.launch {
            _currentUser.value = user
        }
    }

    fun selectGroup(groupId: Int?) {
        _selectedGroupId.value = groupId
    }

    fun selectPost(postId: Int?) {
        _selectedPostId.value = postId
    }

    // --- Admin Operations ---

    fun createStudyGroup(filiere: String, description: String) {
        viewModelScope.launch {
            if (filiere.isNotBlank() && description.isNotBlank()) {
                repository.insertGroup(StudyGroup(filiere = filiere, description = description))
            }
        }
    }

    fun deleteStudyGroup(group: StudyGroup) {
        viewModelScope.launch {
            repository.deleteGroup(group)
            if (_selectedGroupId.value == group.id) {
                _selectedGroupId.value = null
            }
        }
    }

    fun addDocumentToGroup(title: String, content: String, groupId: Int) {
        viewModelScope.launch {
            val adminName = _currentUser.value?.name ?: "Admin"
            if (title.isNotBlank() && content.isNotBlank()) {
                repository.insertDocument(
                    Document(title = title, content = content, groupId = groupId, addedBy = adminName)
                )
            }
        }
    }

    fun deleteDocument(document: Document) {
        viewModelScope.launch {
            repository.deleteDocument(document)
        }
    }

    fun addPostToGroup(content: String, groupId: Int) {
        viewModelScope.launch {
            val authorName = _currentUser.value?.name ?: "Admin"
            if (content.isNotBlank()) {
                repository.insertPost(
                    Post(author = "$authorName (Admin)", content = content, groupId = groupId)
                )
            }
        }
    }

    fun deletePost(post: Post) {
        viewModelScope.launch {
            repository.deletePost(post)
        }
    }

    // --- Student / Shared Operations ---

    fun addCommentToPost(content: String, postId: Int) {
        viewModelScope.launch {
            val authorName = _currentUser.value?.name ?: "Étudiant"
            if (content.isNotBlank()) {
                repository.insertComment(
                    Comment(author = authorName, content = content, postId = postId)
                )
            }
        }
    }

    // --- AI Tutor Interaction (RAG) ---

    fun askAiTutor(prompt: String, groupId: Int) {
        if (prompt.isBlank()) return

        viewModelScope.launch {
            // Append student's message to chat history
            val currentHistory = _chatHistories.value[groupId] ?: emptyList()
            val updatedHistoryWithStudent = currentHistory + ChatMessage(sender = "STUDENT", content = prompt)
            _chatHistories.value = _chatHistories.value + (groupId to updatedHistoryWithStudent)

            _aiTutorLoading.value = true

            // Retrieve group documents from db for context
            val docs = repository.getDocumentsByGroupIdSync(groupId)
            val documentsContext = docs.joinToString("\n\n") { doc ->
                "Titre du Document : ${doc.title}\nContenu : ${doc.content}"
            }

            val systemInstruction = """
                Tu es l'IA Tuteur exclusive d'Educ-Africa, une plateforme éducative contrôlée pour étudiants de l'UAC (Université d'Abomey-Calavi) et de l'ENA (École Nationale d'Administration) au Bénin.
                Tu dois répondre de manière pédagogique, encourageante et rigoureuse.
                Tu as été indexée EXCLUSIVEMENT sur les documents officiels déposés par les administrateurs du groupe.
                Si des documents contextuels sont fournis, utilise uniquement ces documents pour répondre à la question de l'étudiant.
                Si la question n'a aucun rapport avec les documents fournis ou s'il n'y a aucun document dans ce groupe de discussion, réponds poliment que tu ne peux répondre qu'aux questions relatives aux documents académiques officiels de ce groupe d'étude, puis propose une explication générale ou demande-lui de se référer à un document officiel.
                Réponds toujours en français, de manière claire et structurée.
            """.trimIndent()

            // Call Gemini
            val aiResponse = geminiRepository.generateResponse(
                prompt = prompt,
                systemInstruction = systemInstruction,
                documentsContext = documentsContext
            )

            // Append AI's response
            val updatedHistoryWithAi = updatedHistoryWithStudent + ChatMessage(sender = "AI", content = aiResponse)
            _chatHistories.value = _chatHistories.value + (groupId to updatedHistoryWithAi)

            _aiTutorLoading.value = false
        }
    }

    fun clearChatHistory(groupId: Int) {
        _chatHistories.value = _chatHistories.value + (groupId to emptyList())
    }

    // --- Subscription / Mobile Money Simulation ---

    fun simulateMobileMoneyPayment(operator: String, phoneNumber: String, amount: Double) {
        viewModelScope.launch {
            _isMobileMoneyProcessing.value = true
            _paymentSuccessMessage.value = null

            // Simulate network/payment delay (3 seconds)
            kotlinx.coroutines.delay(3000)

            val user = _currentUser.value
            if (user != null) {
                // Insert a subscription record
                val subscription = Subscription(
                    userId = user.id,
                    type = "MONTHLY",
                    paymentStatus = "COMPLETED",
                    operator = operator,
                    phoneNumber = phoneNumber,
                    amount = amount
                )
                repository.insertSubscription(subscription)

                // Update User table in DB to set status as PREMIUM
                val updatedUser = user.copy(
                    subscriptionStatus = "PREMIUM",
                    subscriptionExpiry = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000) // 30 days
                )
                repository.insertUser(updatedUser)
                _currentUser.value = updatedUser

                _paymentSuccessMessage.value = "Félicitations ! Votre paiement de $amount FCFA via $operator a été validé avec succès. Votre abonnement premium est actif pour 1 mois."
            }

            _isMobileMoneyProcessing.value = false
        }
    }

    fun clearPaymentSuccessMessage() {
        _paymentSuccessMessage.value = null
    }

    fun resetSubscriptionToFree() {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user != null) {
                val updatedUser = user.copy(
                    subscriptionStatus = "FREE",
                    subscriptionExpiry = System.currentTimeMillis() - 1000
                )
                repository.insertUser(updatedUser)
                _currentUser.value = updatedUser
            }
        }
    }
}
