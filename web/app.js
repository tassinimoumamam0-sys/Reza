// Educ-Africa - Web Client Logic
// Manage full client-side state, local storage mirroring, responsive UI and AI Simulation.

let appState = {
    users: [],
    groups: [],
    documents: [],
    posts: [],
    comments: [],
    currentUser: null,
    selectedTab: 'news', // news, groups, workspace
    selectedGroup: null, // active group id in view
    activeWorkspaceSubTab: 'docs', // docs, ai
    activeFilterGroupId: 'all',
    selectedPostForComments: null,
    selectedPaymentOperator: 'MTN',
    chatHistory: {} // groupId -> array of messages
};

// Initial document loading
window.addEventListener('DOMContentLoaded', async () => {
    try {
        const response = await fetch('data.json');
        const data = await response.json();
        
        appState.users = data.users;
        appState.groups = data.groups;
        appState.documents = data.documents;
        appState.posts = data.posts;
        appState.comments = data.comments;

        // Default user is Amina (Student)
        appState.currentUser = appState.users.find(u => u.id === 'student_1') || appState.users[0];
        
        // Initial setup
        updateUI();
        initDropdowns();
    } catch (e) {
        console.error("Error loading initial data, using local fallback state", e);
        // Fallback state if fetch fails
        loadFallbackState();
    }
});

function loadFallbackState() {
    appState.users = [
        { id: "admin_1", name: "Mamadou Tassini", email: "tassinimoumamam0@gmail.com", role: "ADMIN", subscriptionStatus: "PREMIUM" },
        { id: "student_1", name: "Amina Soglo", email: "amina.soglo@etu.uac.bj", role: "STUDENT", subscriptionStatus: "FREE" }
    ];
    appState.groups = [
        { id: 1, filiere: "Génie Logiciel (UAC)", description: "Filière de conception logicielle et IA." },
        { id: 2, filiere: "Droit Civil (ENA)", description: "Études des codes juridiques béninois." },
        { id: 3, filiere: "Sciences Économiques (FADESP)", description: "Analyse macroéconomique de l'UEMOA." }
    ];
    appState.documents = [
        { id: 101, title: "Introduction à Jetpack Compose", content: "Jetpack Compose utilise @Composable pour concevoir des UI déclaratives natives.", groupId: 1, addedBy: "Mamadou Tassini" }
    ];
    appState.posts = [
        { id: 201, author: "Mamadou Tassini (Admin)", content: "Bonjour, le tuteur IA est disponible !", groupId: 1, timestamp: new Date().toISOString() }
    ];
    appState.comments = [];
    appState.currentUser = appState.users[1]; // student
    updateUI();
}

// Global UI Sync
function updateUI() {
    renderHeader();
    renderFeedFilters();
    renderNewsFeed();
    renderGroupsList();
    renderAdminControlPanels();
    
    if (appState.selectedGroup) {
        renderWorkspace();
    }
}

// 1. HEADER RENDERING
function renderHeader() {
    const user = appState.currentUser;
    document.getElementById('currentUserName').innerText = user.name;

    // Premium Badge indicator
    const badge = document.getElementById('premiumBadge');
    const badgeIcon = document.getElementById('badgeIcon');
    const badgeText = document.getElementById('badgeText');

    if (user.role === 'ADMIN' || user.subscriptionStatus === 'PREMIUM') {
        badge.className = "flex items-center space-x-1.5 px-3 py-1.5 rounded-full border border-brand-gold/40 bg-brand-gold/10 text-brand-amber font-bold cursor-default";
        badgeIcon.className = "fa-solid fa-gem text-brand-gold";
        badgeText.innerText = "Premium";
        badge.onclick = null;
    } else {
        badge.className = "flex items-center space-x-1.5 px-3 py-1.5 rounded-full border border-red-200 bg-red-50 text-red-600 font-bold cursor-pointer transition-all hover:scale-105";
        badgeIcon.className = "fa-solid fa-lock text-red-500";
        badgeText.innerText = "Débloquer Premium";
        badge.onclick = openPaywall;
    }

    // Dropdown Checkmarks
    document.getElementById('checkStudent').className = `fa-solid fa-circle-check text-brand-forest ${user.id === 'student_1' ? 'block' : 'hidden'}`;
    document.getElementById('checkAdmin').className = `fa-solid fa-circle-check text-brand-forest ${user.id === 'admin_1' ? 'block' : 'hidden'}`;
}

// 2. USER SWITCHING
function switchUser(userId) {
    const foundUser = appState.users.find(u => u.id === userId);
    if (foundUser) {
        appState.currentUser = foundUser;
        updateUI();
        closeDropdown('profileDropdown');
        
        // Notify the user subtly
        console.log(`Switched to user: ${foundUser.name} (${foundUser.role})`);
    }
}

function expireSubscription() {
    const student = appState.users.find(u => u.id === 'student_1');
    if (student) {
        student.subscriptionStatus = 'FREE';
        if (appState.currentUser.id === 'student_1') {
            appState.currentUser = student;
        }
        updateUI();
        closeDropdown('profileDropdown');
        alert("Abonnement expiré ! L'accès aux groupes et au Tuteur IA est maintenant verrouillé.");
    }
}

// 3. ADMIN VISIBILITY PANELS
function renderAdminControlPanels() {
    const isAdmin = appState.currentUser.role === 'ADMIN';
    
    const adminPost = document.getElementById('adminPostAction');
    const adminGroup = document.getElementById('adminGroupAction');
    const adminDoc = document.getElementById('adminDocAction');

    if (isAdmin) {
        adminPost.classList.remove('hidden');
        adminGroup.classList.remove('hidden');
        adminDoc.classList.remove('hidden');
    } else {
        adminPost.classList.add('hidden');
        adminGroup.classList.add('hidden');
        adminDoc.classList.add('hidden');
    }

    // Populate Group selection dropdowns inside Admin Modals
    const postGroupSelect = document.getElementById('createPostGroupSelect');
    postGroupSelect.innerHTML = appState.groups.map(g => `<option value="${g.id}">${g.filiere}</option>`).join('');
}

// 4. TAB NAVIGATION
function showTab(tabName) {
    appState.selectedTab = tabName;
    
    const viewNews = document.getElementById('viewNews');
    const viewGroups = document.getElementById('viewGroups');
    const viewWorkspace = document.getElementById('viewWorkspace');

    const btnNews = document.getElementById('tabBtnNews');
    const btnGroups = document.getElementById('tabBtnGroups');

    // Reset styles
    viewNews.classList.add('hidden');
    viewGroups.classList.add('hidden');
    viewWorkspace.classList.add('hidden');

    btnNews.className = "w-full flex items-center space-x-3 px-3 py-2.5 rounded-xl text-sm font-semibold transition-all duration-200 hover:bg-gray-50 text-gray-700";
    btnGroups.className = "w-full flex items-center space-x-3 px-3 py-2.5 rounded-xl text-sm font-semibold transition-all duration-200 hover:bg-gray-50 text-gray-700";

    if (tabName === 'news') {
        viewNews.classList.remove('hidden');
        btnNews.className = "w-full flex items-center space-x-3 px-3 py-2.5 rounded-xl text-sm font-bold bg-brand-forest/10 text-brand-forest transition-all";
    } else if (tabName === 'groups') {
        viewGroups.classList.remove('hidden');
        btnGroups.className = "w-full flex items-center space-x-3 px-3 py-2.5 rounded-xl text-sm font-bold bg-brand-forest/10 text-brand-forest transition-all";
    } else if (tabName === 'workspace') {
        viewWorkspace.classList.remove('hidden');
    }
}

// 5. FILTERS & NEWS FEED
function renderFeedFilters() {
    const container = document.getElementById('newsFiltersContainer');
    let html = `
        <button onclick="filterNews('all')" class="px-3.5 py-1.5 rounded-full text-xs font-bold transition-all ${appState.activeFilterGroupId === 'all' ? 'bg-brand-forest text-white' : 'bg-white text-gray-600 border border-gray-200 hover:bg-gray-50'}">
            Tout afficher
        </button>
    `;

    appState.groups.forEach(g => {
        html += `
            <button onclick="filterNews(${g.id})" class="px-3.5 py-1.5 rounded-full text-xs font-bold transition-all ${appState.activeFilterGroupId === g.id ? 'bg-brand-forest text-white' : 'bg-white text-gray-600 border border-gray-200 hover:bg-gray-50'}">
                ${g.filiere.split(' (')[0]}
            </button>
        `;
    });

    container.innerHTML = html;
}

function filterNews(groupId) {
    appState.activeFilterGroupId = groupId;
    renderFeedFilters();
    renderNewsFeed();
}

function renderNewsFeed() {
    const listContainer = document.getElementById('newsFeedList');
    
    const filteredPosts = appState.activeFilterGroupId === 'all' 
        ? appState.posts 
        : appState.posts.filter(p => p.groupId == appState.activeFilterGroupId);

    if (filteredPosts.length === 0) {
        listContainer.innerHTML = `
            <div class="bg-white rounded-2xl border border-gray-200 p-8 text-center">
                <i class="fa-solid fa-folder-open text-gray-300 text-4xl mb-2"></i>
                <p class="text-sm text-gray-500 font-medium">Aucun post officiel dans cette catégorie.</p>
            </div>
        `;
        return;
    }

    listContainer.innerHTML = filteredPosts.map(p => {
        const group = appState.groups.find(g => g.id == p.groupId);
        const groupTag = group ? group.filiere : 'Général';
        const postComments = appState.comments.filter(c => c.postId == p.id);
        
        return `
            <div class="bg-white rounded-2xl border border-gray-200 p-5 shadow-sm space-y-4 hover:shadow-md transition-shadow">
                <!-- Post Author Header -->
                <div class="flex items-center justify-between">
                    <div class="flex items-center space-x-3">
                        <div class="w-9 h-9 rounded-full bg-brand-forest text-white flex items-center justify-center font-bold text-xs">
                            ${p.author.substring(0,2).toUpperCase()}
                        </div>
                        <div>
                            <h4 class="text-sm font-bold text-gray-800">${p.author}</h4>
                            <span class="text-[10px] bg-brand-forest/10 text-brand-forest px-2 py-0.5 rounded font-bold uppercase tracking-wider">${groupTag}</span>
                        </div>
                    </div>
                    <span class="text-[10px] text-gray-400 font-medium">${new Date(p.timestamp).toLocaleDateString('fr-FR')}</span>
                </div>

                <!-- Post Content -->
                <p class="text-xs text-gray-700 leading-relaxed font-light">${p.content}</p>

                <!-- Post Footer Actions -->
                <div class="border-t border-gray-100 pt-3 flex items-center justify-between">
                    <button onclick="openCommentsDialog(${p.id})" class="flex items-center space-x-1.5 text-gray-500 hover:text-brand-forest text-xs font-semibold">
                        <i class="fa-regular fa-comment text-sm"></i>
                        <span>Discussions (${postComments.length})</span>
                    </button>
                    <span class="text-[10px] text-gray-400"><i class="fa-solid fa-shield-halved mr-1"></i> Certifié Officiel</span>
                </div>
            </div>
        `;
    }).join('');

    // Sync notification counts
    document.getElementById('newsBadgeCount').innerText = appState.posts.length;
}

// 6. GROUPS LIST & PREMIUM GATEKEEPING
function renderGroupsList() {
    const container = document.getElementById('groupsListContainer');
    const user = appState.currentUser;
    const isPremium = user.role === 'ADMIN' || user.subscriptionStatus === 'PREMIUM';

    container.innerHTML = appState.groups.map(g => {
        const docCount = appState.documents.filter(d => d.groupId == g.id).length;
        return `
            <div class="bg-white rounded-2xl border border-gray-200 p-5 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-4 hover:shadow-md transition-shadow">
                <div class="space-y-1.5">
                    <div class="flex items-center space-x-2">
                        <span class="w-2.5 h-2.5 rounded-full bg-brand-forest"></span>
                        <h3 class="text-base font-bold text-gray-800 font-serif">${g.filiere}</h3>
                    </div>
                    <p class="text-xs text-gray-500 font-light leading-relaxed max-w-xl">${g.description}</p>
                    <div class="flex items-center space-x-3 text-[10px] text-gray-400 font-semibold pt-1">
                        <span><i class="fa-solid fa-file-invoice mr-1.5"></i>${docCount} document${docCount > 1 ? 's' : ''} indexé${docCount > 1 ? 's' : ''}</span>
                        <span>•</span>
                        <span><i class="fa-solid fa-robot mr-1.5"></i>Tuteur IA Actif</span>
                    </div>
                </div>

                <!-- Join Workspace Button -->
                <div>
                    ${isPremium ? `
                        <button onclick="enterWorkspace(${g.id})" class="w-full md:w-auto bg-brand-forest hover:bg-brand-darkEmerald text-white font-semibold text-xs px-5 py-2.5 rounded-xl shadow transition-all duration-200 whitespace-nowrap">
                            Accéder à l'Espace <i class="fa-solid fa-circle-arrow-right ml-1"></i>
                        </button>
                    ` : `
                        <button onclick="openPaywall()" class="w-full md:w-auto bg-gray-50 border border-red-200 text-red-600 font-bold text-xs px-5 py-2.5 rounded-xl flex items-center justify-center space-x-1.5 hover:bg-red-50 transition-all whitespace-nowrap">
                            <i class="fa-solid fa-lock text-red-500 text-xs"></i>
                            <span>Débloquer la filière</span>
                        </button>
                    `}
                </div>
            </div>
        `;
    }).join('');
}

// 7. PAYWALL & MOBILE MONEY PAYMENTS
function openPaywall() {
    document.getElementById('paywallModal').classList.remove('hidden');
    selectOperator('MTN');
}

function closePaywall() {
    document.getElementById('paywallModal').classList.add('hidden');
}

function selectOperator(operator) {
    appState.selectedPaymentOperator = operator;
    
    // Clear styles
    document.getElementById('payBtnMtn').className = "py-2.5 rounded-xl border border-gray-200 bg-white text-gray-600 font-bold text-xs flex flex-col items-center justify-center transition-all";
    document.getElementById('payBtnMoov').className = "py-2.5 rounded-xl border border-gray-200 bg-white text-gray-600 font-bold text-xs flex flex-col items-center justify-center transition-all";
    document.getElementById('payBtnCeltiis').className = "py-2.5 rounded-xl border border-gray-200 bg-white text-gray-600 font-bold text-xs flex flex-col items-center justify-center transition-all";

    if (operator === 'MTN') {
        document.getElementById('payBtnMtn').className = "py-2.5 rounded-xl border-2 border-brand-mtn bg-brand-mtn/10 text-black font-extrabold text-xs flex flex-col items-center justify-center transition-all shadow-sm";
    } else if (operator === 'MOOV') {
        document.getElementById('payBtnMoov').className = "py-2.5 rounded-xl border-2 border-brand-moov bg-brand-moov/10 text-brand-moov font-extrabold text-xs flex flex-col items-center justify-center transition-all shadow-sm";
    } else if (operator === 'CELTIIS') {
        document.getElementById('payBtnCeltiis').className = "py-2.5 rounded-xl border-2 border-brand-celtiis bg-brand-celtiis/10 text-brand-celtiis font-extrabold text-xs flex flex-col items-center justify-center transition-all shadow-sm";
    }
}

function processMobileMoneyPayment() {
    const phone = document.getElementById('phoneInput').value;
    if (!phone || phone.length < 8) {
        alert("Veuillez saisir un numéro de téléphone béninois valide à 8 chiffres.");
        return;
    }

    const statusDiv = document.getElementById('paymentSimulationStatus');
    const submitBtn = document.getElementById('paySubmitBtn');

    statusDiv.innerText = `Envoi de la demande USSD sur le numéro +229 ${phone} via ${appState.selectedPaymentOperator}...`;
    statusDiv.classList.remove('hidden');
    submitBtn.disabled = true;
    submitBtn.className = "w-full bg-gray-300 text-gray-500 font-bold py-3 rounded-xl cursor-not-allowed flex items-center justify-center";

    // Simulate mobile money USSD callback flow
    setTimeout(() => {
        statusDiv.innerText = "Validation reçue. Prélèvement de 2 000 FCFA réussi !";
        
        setTimeout(() => {
            // Upgrade student subscription
            const student = appState.users.find(u => u.id === 'student_1');
            if (student) {
                student.subscriptionStatus = 'PREMIUM';
                // Sync current active view user
                if (appState.currentUser.id === 'student_1') {
                    appState.currentUser = student;
                }
            }

            alert(`Félicitations Amina ! Votre paiement de 2 000 FCFA a bien été enregistré. Vous êtes désormais PREMIUM.`);
            
            // Clean modal states
            statusDiv.classList.add('hidden');
            submitBtn.disabled = false;
            submitBtn.className = "w-full bg-brand-forest hover:bg-brand-darkEmerald text-white font-bold py-3 rounded-xl shadow-lg transition-all duration-200 flex items-center justify-center";
            closePaywall();
            updateUI();
        }, 1500);

    }, 2500);
}

// 8. WORKSPACE HANDLING
function enterWorkspace(groupId) {
    const group = appState.groups.find(g => g.id == groupId);
    if (!group) return;

    appState.selectedGroup = group;
    appState.activeWorkspaceSubTab = 'docs';
    
    // Switch view
    showTab('workspace');
    updateUI();
}

function toggleWorkspaceSubTab(tab) {
    appState.activeWorkspaceSubTab = tab;
    
    const wsTabBtnDocs = document.getElementById('wsTabBtnDocs');
    const wsTabBtnAi = document.getElementById('wsTabBtnAi');

    const wsSubTabDocs = document.getElementById('wsSubTabDocs');
    const wsSubTabAi = document.getElementById('wsSubTabAi');

    wsTabBtnDocs.className = "flex-1 py-3 text-center text-sm font-bold border-b-2 border-transparent text-gray-500 hover:text-gray-700 transition-colors";
    wsTabBtnAi.className = "flex-1 py-3 text-center text-sm font-bold border-b-2 border-transparent text-gray-500 hover:text-gray-700 transition-colors";

    wsSubTabDocs.classList.add('hidden');
    wsSubTabAi.classList.add('hidden');

    if (tab === 'docs') {
        wsTabBtnDocs.className = "flex-1 py-3 text-center text-sm font-bold border-b-2 border-brand-forest text-brand-forest transition-colors";
        wsSubTabDocs.classList.remove('hidden');
    } else {
        wsTabBtnAi.className = "flex-1 py-3 text-center text-sm font-bold border-b-2 border-brand-forest text-brand-forest transition-colors";
        wsSubTabAi.classList.remove('hidden');
        initChatForGroup();
    }
}

function renderWorkspace() {
    const group = appState.selectedGroup;
    document.getElementById('workspaceFiliereTitle').innerText = group.filiere;
    document.getElementById('workspaceFiliereDesc').innerText = group.description;

    const docsListContainer = document.getElementById('workspaceDocsList');
    const groupDocs = appState.documents.filter(d => d.groupId == group.id);

    if (groupDocs.length === 0) {
        docsListContainer.innerHTML = `
            <div class="col-span-1 md:col-span-2 bg-white rounded-2xl border border-gray-200 p-8 text-center">
                <i class="fa-solid fa-folder-open text-gray-300 text-4xl mb-2"></i>
                <p class="text-sm text-gray-500">Aucun document officiel n'a encore été mis à disposition dans ce groupe.</p>
            </div>
        `;
        return;
    }

    docsListContainer.innerHTML = groupDocs.map(doc => `
        <div class="bg-white rounded-2xl border border-gray-200 p-4 shadow-sm hover:shadow-md transition-all flex flex-col justify-between space-y-3">
            <div class="space-y-1">
                <div class="flex items-center space-x-2 text-brand-forest">
                    <i class="fa-solid fa-file-invoice text-sm"></i>
                    <h4 class="text-xs font-bold uppercase tracking-wider">Document Certifié</h4>
                </div>
                <h3 class="text-sm font-bold text-gray-800 font-serif leading-tight">${doc.title}</h3>
                <p class="text-xs text-gray-500 line-clamp-3 leading-relaxed font-light">${doc.content}</p>
            </div>
            
            <div class="pt-2 border-t border-gray-100 flex items-center justify-between">
                <span class="text-[9px] text-gray-400">Par : ${doc.addedBy || 'Administrateur'}</span>
                <button onclick="readDocContent(${doc.id})" class="text-xs font-bold text-brand-forest hover:text-brand-darkEmerald">
                    Lire le cours <i class="fa-solid fa-angle-right ml-0.5"></i>
                </button>
            </div>
        </div>
    `).join('');
}

// 9. DOCUMENT READING MODAL
function readDocContent(docId) {
    const doc = appState.documents.find(d => d.id == docId);
    if (!doc) return;

    document.getElementById('readDocTitle').innerText = doc.title;
    document.getElementById('readDocAuthor').innerText = `Déposé officiellement par : ${doc.addedBy || 'Mamadou Tassini (Admin)'}`;
    document.getElementById('readDocContent').innerText = doc.content;

    openModal('readDocumentModal');
}

// 10. IA TUTEUR RAG SYSTEM SIMULATION
function initChatForGroup() {
    const groupId = appState.selectedGroup.id;
    if (!appState.chatHistory[groupId]) {
        // Welcome message
        appState.chatHistory[groupId] = [
            {
                sender: 'ai',
                text: `Bonjour ! Je suis votre IA Tuteur spécialisée pour le groupe <strong>${appState.selectedGroup.filiere}</strong>.<br><br>Je connais par cœur tous les documents certifiés déposés par les professeurs et administrateurs d'Educ-Africa dans cet espace. De quoi souhaitez-vous discuter aujourd'hui ?`
            }
        ];
    }
    renderChatMessages();
}

function renderChatMessages() {
    const groupId = appState.selectedGroup.id;
    const messages = appState.chatHistory[groupId] || [];
    const container = document.getElementById('aiChatMessages');

    container.innerHTML = messages.map(m => {
        const isAi = m.sender === 'ai';
        return `
            <div class="flex ${isAi ? 'justify-start' : 'justify-end'}">
                <div class="flex items-start space-x-2 max-w-[85%] ${isAi ? '' : 'flex-row-reverse space-x-reverse'}">
                    <div class="w-8 h-8 rounded-full ${isAi ? 'bg-brand-forest text-white' : 'bg-gray-200 text-gray-700'} flex items-center justify-center font-bold text-xs flex-shrink-0">
                        ${isAi ? '<i class="fa-solid fa-robot"></i>' : 'ME'}
                    </div>
                    <div class="${isAi ? 'bg-white border border-gray-200 text-gray-800' : 'bg-brand-forest text-white'} rounded-2xl px-4 py-2.5 text-xs shadow-xs leading-relaxed font-light">
                        ${m.text}
                    </div>
                </div>
            </div>
        `;
    }).join('');

    // Scroll to bottom
    container.scrollTop = container.scrollHeight;
}

function sendAiMessage() {
    const input = document.getElementById('aiChatInput');
    const text = input.value.trim();
    if (!text) return;

    const groupId = appState.selectedGroup.id;
    
    // Save User message
    appState.chatHistory[groupId].push({ sender: 'user', text: text });
    input.value = '';
    renderChatMessages();

    // Show Loading
    const loader = document.getElementById('aiLoadingIndicator');
    loader.classList.remove('hidden');

    // Simulate RAG / Search in Document Base
    setTimeout(() => {
        loader.classList.add('hidden');
        const aiResponse = computeAiResponse(text, groupId);
        appState.chatHistory[groupId].push({ sender: 'ai', text: aiResponse });
        renderChatMessages();
    }, 1800);
}

function handleChatKeyPress(event) {
    if (event.key === 'Enter') {
        sendAiMessage();
    }
}

function clearChatHistory() {
    const groupId = appState.selectedGroup.id;
    appState.chatHistory[groupId] = [];
    initChatForGroup();
}

// SIMULATE RESPONSIVE SEMANTIC SEARCH RAG
function computeAiResponse(query, groupId) {
    const lowerQuery = query.toLowerCase();
    const groupDocs = appState.documents.filter(d => d.groupId == groupId);

    // Search for matches in document titles or content
    let bestMatchDoc = null;
    let maxMatches = 0;

    groupDocs.forEach(doc => {
        const titleWords = doc.title.toLowerCase().split(/\s+/);
        const contentWords = doc.content.toLowerCase().split(/\s+/);
        
        let matches = 0;
        titleWords.forEach(w => { if (w.length > 3 && lowerQuery.includes(w)) matches += 3; });
        contentWords.forEach(w => { if (w.length > 4 && lowerQuery.includes(w)) matches += 1; });

        if (matches > maxMatches) {
            maxMatches = matches;
            bestMatchDoc = doc;
        }
    });

    if (bestMatchDoc && maxMatches > 2) {
        // High quality index answer
        return `
            <strong>Réponse du Tuteur IA d'après vos documents officiels :</strong><br><br>
            Dans le document certifié <em>"${bestMatchDoc.title}"</em>, il est indiqué :<br><br>
            <blockquote class="border-l-4 border-brand-forest pl-3 my-2 text-gray-500 italic">
                "${bestMatchDoc.content.substring(0, 300)}..."
            </blockquote>
            Est-ce que cela répond à votre question sur ce cours ? Je peux vous réexpliquer des parties spécifiques si besoin.
        `;
    }

    // Default intelligent conversational answers for specific filières
    if (groupId === 1) { // Génie logiciel
        if (lowerQuery.includes('compose') || lowerQuery.includes('ui')) {
            return `Pour concevoir des interfaces utilisateur dans le groupe Génie Logiciel, nous utilisons <strong>Jetpack Compose</strong>. C'est l'outil moderne officiel de Google pour Android. Il permet d'éviter l'écriture de fichiers XML et d'écrire l'UI directement en Kotlin avec un paradigme déclaratif.`;
        }
        if (lowerQuery.includes('mvvm') || lowerQuery.includes('architecture')) {
            return `L'architecture recommandée sur Android est le <strong>MVVM (Model-View-ViewModel)</strong>. Elle permet de séparer proprement la couche UI (Compose), la couche logique de présentation (ViewModel) et la couche de données (Repository et Room Database).`;
        }
    } else if (groupId === 2) { // Droit civil
        if (lowerQuery.includes('code') || lowerQuery.includes('famille')) {
            return `Le <strong>Code des Personnes et de la Famille</strong> au Bénin régit des aspects fondamentaux comme le mariage (strictement monogamique sous l'égide de l'officier d'état civil) et les successions.`;
        }
        if (lowerQuery.includes('foncier') || lowerQuery.includes('terre')) {
            return `Le <strong>Code Foncier et Domanial</strong> béninois de 2013 régit la propriété de la terre. Le Titre Foncier reste la seule preuve inattaquable et définitive de propriété foncière.`;
        }
    }

    return `Je n'ai pas trouvé de mention exacte de votre question dans les documents certifiés de <strong>${appState.selectedGroup.filiere}</strong>.<br><br>N'hésitez pas à demander à un professeur ou administrateur de déposer le syllabus ou le cours correspondant pour que je puisse l'analyser et vous l'expliquer !`;
}

// 11. MODAL MANAGEMENT
function openModal(modalId) {
    document.getElementById(modalId).classList.remove('hidden');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.add('hidden');
}

function initDropdowns() {
    window.addEventListener('click', function(e) {
        // Close profile dropdown if clicked outside
        if (!e.target.closest('#profileDropdown') && !e.target.closest('button[onclick*="profileDropdown"]')) {
            closeDropdown('profileDropdown');
        }
    });
}

function toggleDropdown(id) {
    const dropdown = document.getElementById(id);
    dropdown.classList.toggle('hidden');
}

function closeDropdown(id) {
    const dropdown = document.getElementById(id);
    if (dropdown) dropdown.classList.add('hidden');
}

// 12. ADMIN ACTIONS SUBMISSION
function submitNewPost() {
    const select = document.getElementById('createPostGroupSelect');
    const textarea = document.getElementById('createPostContent');

    const groupId = select.value;
    const content = textarea.value.trim();

    if (!content) return;

    const newPost = {
        id: Date.now(),
        author: `${appState.currentUser.name} (Admin)`,
        content: content,
        groupId: parseInt(groupId),
        timestamp: new Date().toISOString()
    };

    appState.posts.unshift(newPost);
    textarea.value = '';
    closeModal('createPostModal');
    updateUI();
}

function submitNewGroup() {
    const filiereInput = document.getElementById('createGroupFiliere');
    const descInput = document.getElementById('createGroupDesc');

    const filiere = filiereInput.value.trim();
    const desc = descInput.value.trim();

    if (!filiere) return;

    const newGroup = {
        id: Date.now(),
        filiere: filiere,
        description: desc || "Pas de description fournie."
    };

    appState.groups.push(newGroup);
    filiereInput.value = '';
    descInput.value = '';
    closeModal('createGroupModal');
    updateUI();
}

function submitNewDoc() {
    const titleInput = document.getElementById('createDocTitle');
    const contentInput = document.getElementById('createDocContent');

    const title = titleInput.value.trim();
    const content = contentInput.value.trim();

    if (!title || !content) return;

    const newDoc = {
        id: Date.now(),
        title: title,
        content: content,
        groupId: appState.selectedGroup.id,
        addedBy: appState.currentUser.name
    };

    appState.documents.push(newDoc);
    titleInput.value = '';
    contentInput.value = '';
    closeModal('addDocumentModal');
    updateUI();
}

// 13. COMMENTS DIALOG
function openCommentsDialog(postId) {
    const post = appState.posts.find(p => p.id == postId);
    if (!post) return;

    appState.selectedPostForComments = post;
    renderComments();
    openModal('commentsModal');
}

function renderComments() {
    const post = appState.selectedPostForComments;
    const container = document.getElementById('commentsList');
    const postComments = appState.comments.filter(c => c.postId == post.id);

    if (postComments.length === 0) {
        container.innerHTML = `
            <div class="text-center py-8 text-gray-400 text-xs">
                <i class="fa-regular fa-comment-dots text-2xl mb-1 block"></i>
                Aucun commentaire. Soyez le premier à réagir !
            </div>
        `;
        return;
    }

    container.innerHTML = postComments.map(c => `
        <div class="bg-gray-50 rounded-xl p-3 border border-gray-100 space-y-1">
            <div class="flex items-center justify-between text-[10px]">
                <span class="font-bold text-brand-darkEmerald">${c.author}</span>
                <span class="text-gray-400">${new Date(c.timestamp || Date.now()).toLocaleTimeString('fr-FR', {hour: '2-digit', minute:'2-digit'})}</span>
            </div>
            <p class="text-xs text-gray-700 leading-relaxed font-light">${c.content}</p>
        </div>
    `).join('');
}

function submitNewComment() {
    const input = document.getElementById('commentInput');
    const text = input.value.trim();
    if (!text || !appState.selectedPostForComments) return;

    const newComment = {
        id: Date.now(),
        author: appState.currentUser.name,
        content: text,
        postId: appState.selectedPostForComments.id,
        timestamp: new Date().toISOString()
    };

    appState.comments.push(newComment);
    input.value = '';
    renderComments();
    
    // Sync news feed so badge comment updates
    renderNewsFeed();
}
