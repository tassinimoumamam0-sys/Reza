package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EducAfricaRepository(private val database: AppDatabase) {

    private val userDao = database.userDao()
    private val groupDao = database.groupDao()
    private val documentDao = database.documentDao()
    private val postDao = database.postDao()
    private val commentDao = database.commentDao()
    private val subscriptionDao = database.subscriptionDao()

    // Users
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    fun getUserByIdFlow(id: String): Flow<User?> = userDao.getUserByIdFlow(id)
    suspend fun getUserById(id: String): User? = withContext(Dispatchers.IO) { userDao.getUserById(id) }
    suspend fun insertUser(user: User) = withContext(Dispatchers.IO) { userDao.insertUser(user) }

    // Study Groups
    fun getAllGroups(): Flow<List<StudyGroup>> = groupDao.getAllGroups()
    fun getGroupById(id: Int): Flow<StudyGroup?> = groupDao.getGroupById(id)
    suspend fun insertGroup(group: StudyGroup): Long = withContext(Dispatchers.IO) { groupDao.insertGroup(group) }
    suspend fun deleteGroup(group: StudyGroup) = withContext(Dispatchers.IO) { groupDao.deleteGroup(group) }

    // Documents
    fun getDocumentsByGroupId(groupId: Int): Flow<List<Document>> = documentDao.getDocumentsByGroupId(groupId)
    suspend fun getDocumentsByGroupIdSync(groupId: Int): List<Document> = withContext(Dispatchers.IO) {
        documentDao.getDocumentsByGroupIdSync(groupId)
    }
    suspend fun insertDocument(document: Document) = withContext(Dispatchers.IO) { documentDao.insertDocument(document) }
    suspend fun deleteDocument(document: Document) = withContext(Dispatchers.IO) { documentDao.deleteDocument(document) }

    // Posts
    fun getPostsByGroupId(groupId: Int): Flow<List<Post>> = postDao.getPostsByGroupId(groupId)
    suspend fun insertPost(post: Post) = withContext(Dispatchers.IO) { postDao.insertPost(post) }
    suspend fun deletePost(post: Post) = withContext(Dispatchers.IO) { postDao.deletePost(post) }

    // Comments
    fun getCommentsByPostId(postId: Int): Flow<List<Comment>> = commentDao.getCommentsByPostId(postId)
    suspend fun insertComment(comment: Comment) = withContext(Dispatchers.IO) { commentDao.insertComment(comment) }
    suspend fun deleteComment(comment: Comment) = withContext(Dispatchers.IO) { commentDao.deleteComment(comment) }

    // Subscriptions
    fun getSubscriptionsByUserId(userId: String): Flow<List<Subscription>> = subscriptionDao.getSubscriptionsByUserId(userId)
    suspend fun insertSubscription(subscription: Subscription) = withContext(Dispatchers.IO) {
        subscriptionDao.insertSubscription(subscription)
    }

    // Database Initialization / Prepopulation
    suspend fun prepopulateIfEmpty() = withContext(Dispatchers.IO) {
        // Check if users table is empty
        val existingUsers = userDao.getAllUsers().first()
        if (existingUsers.isEmpty()) {
            // Create default Users
            val admin = User(
                id = "admin_1",
                name = "Mamadou Tassini",
                email = "tassinimoumamam0@gmail.com", // matches user email from metadata
                role = "ADMIN",
                subscriptionStatus = "PREMIUM",
                subscriptionExpiry = Long.MAX_VALUE
            )
            val student = User(
                id = "student_1",
                name = "Amina Soglo",
                email = "amina.soglo@etu.uac.bj",
                role = "STUDENT",
                subscriptionStatus = "FREE",
                subscriptionExpiry = System.currentTimeMillis() - 1000 // already expired for paywall demonstration
            )
            userDao.insertUser(admin)
            userDao.insertUser(student)

            // Create default Study Groups
            val group1Id = groupDao.insertGroup(StudyGroup(
                filiere = "Génie Logiciel (UAC)",
                description = "Filière centrée sur la conception logicielle, le développement mobile, l'architecture logicielle et l'IA."
            )).toInt()

            val group2Id = groupDao.insertGroup(StudyGroup(
                filiere = "Droit Civil (ENA)",
                description = "Études des codes juridiques béninois, droit des personnes et régimes matrimoniaux."
            )).toInt()

            val group3Id = groupDao.insertGroup(StudyGroup(
                filiere = "Sciences Économiques (FADESP)",
                description = "Analyse macroéconomique de la zone UEMOA, inflation et régimes de change."
            )).toInt()

            // Create default Documents for Group 1 (Software Engineering)
            documentDao.insertDocument(Document(
                title = "Introduction à Jetpack Compose",
                content = "Jetpack Compose est le toolkit moderne de Google pour concevoir des interfaces Android natives. Il simplifie et accélère le développement d'UI. Compose utilise un paradigme déclaratif, ce qui signifie que vous décrivez votre UI en fonction de l'état actuel de l'application, et le framework s'occupe de la mise à jour automatique lorsque l'état change. Les composants principaux sont les fonctions annotées avec @Composable, comme Text(), Column(), Row() et Box(). L'état est géré via des objets 'remember' et 'mutableStateOf' ou 'collectAsState' pour connecter un ViewModel.",
                groupId = group1Id,
                addedBy = "Mamadou Tassini"
            ))
            documentDao.insertDocument(Document(
                title = "Architecture MVVM sur Android",
                content = "L'architecture MVVM (Model-View-ViewModel) est recommandée pour le développement d'applications Android robustes et testables. La View (Jetpack Compose) observe l'état exposé par le ViewModel. Le ViewModel gère la logique de présentation et interagit avec le Repository. Le Repository centralise l'accès aux données, que ce soit une base de données locale (Room) ou une API web (Retrofit). Cette séparation stricte des responsabilités permet de rendre le code modulaire, facile à maintenir et à tester localement sur JVM avec des outils comme Robolectric.",
                groupId = group1Id,
                addedBy = "Mamadou Tassini"
            ))

            // Create default Documents for Group 2 (Civil Law)
            documentDao.insertDocument(Document(
                title = "Les Principes du Droit Civil au Bénin",
                content = "Le droit civil au Bénin est fortement inspiré du Code Civil hérité de la période coloniale, réformé par le Code des personnes et de la famille. Les principes clés régissent le mariage, le divorce, la filiation, la succession et les régimes matrimoniaux. Le mariage civil est monogamique, l'âge légal est de 18 ans pour l'homme comme pour la femme. Les successions partagent équitablement les biens entre tous les enfants légitimes, indépendamment du sexe, ce qui assure une équité fondamentale.",
                groupId = group2Id,
                addedBy = "Mamadou Tassini"
            ))
            documentDao.insertDocument(Document(
                title = "Le Régime de la Propriété Foncière",
                content = "La propriété foncière au Bénin est encadrée par le Code Foncier et Domanial. Ce texte instaure le titre foncier comme l'unique preuve absolue de propriété immobilière. La procédure de sécurisation foncière passe par l'obtention de l'Attestation de Détention Coutumière (ADC) puis la transformation en titre foncier auprès de l'ANDF (Agence Nationale du Domaine et du Foncier). Toute transaction immobilière non enregistrée par un notaire et non transcrite au registre foncier est nulle et de nul effet devant les tribunaux.",
                groupId = group2Id,
                addedBy = "Mamadou Tassini"
            ))

            // Create default Documents for Group 3 (Economics)
            documentDao.insertDocument(Document(
                title = "Le Franc CFA et la zone UEMOA",
                content = "Le Franc CFA de l'Afrique de l'Ouest (XOF) est la monnaie commune des huit pays membres de l'UEMOA (Union Économique et Monétaire Ouest Africaine), dont le Bénin, le Togo, la Côte d'Ivoire, et le Sénégal. La monnaie est émise par la BCEAO (Banque Centrale des États de l'Afrique de l'Ouest) basée à Dakar. Elle bénéficie d'une parité fixe avec l'Euro (1 Euro = 655,957 FCFA) et d'une garantie de convertibilité assurée par le Trésor public français, ce qui maintient l'inflation à un niveau relativement bas dans la sous-région.",
                groupId = group3Id,
                addedBy = "Mamadou Tassini"
            ))

            // Create default Posts and Comments
            val post1 = Post(
                author = "Mamadou Tassini (Admin)",
                content = "Bonjour à tous les étudiants de Génie Logiciel ! Le document sur l'architecture MVVM a été ajouté. N'hésitez pas à poser vos questions au Tuteur IA !",
                groupId = group1Id
            )
            postDao.insertPost(post1)

            // Let's retrieve posts to attach comments
            val postsList = postDao.getPostsByGroupId(group1Id).first()
            val insertedPostId = postsList.firstOrNull()?.id ?: 1

            commentDao.insertComment(Comment(
                author = "Amina Soglo",
                content = "Merci Monsieur ! Est-ce que le Tuteur IA connaît aussi la persistance Room ?",
                postId = insertedPostId
            ))
            commentDao.insertComment(Comment(
                author = "Mamadou Tassini",
                content = "Oui Amina, le Tuteur IA est indexé sur tous nos documents et guides officiels intégrés !",
                postId = insertedPostId
            ))
        }
    }
}
