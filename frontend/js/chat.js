let stompClient = null;
let currentConversationId = null;
let currentReceiverId = null;
let currentUser = null;

// Helper to show loading spinner
function showSpinner(show) {
    const spinner = document.getElementById('loadingSpinner');
    if (spinner) {
        spinner.classList.toggle('hidden', !show);
    }
}

// Helper to show Toast notifications
function showToast(message, type = 'success') {
    if (!window.Toastify) return;
    const backgroundColor = type === 'error' ? '#dc3545' : '#5887FF';
    Toastify({
        text: message,
        duration: 2000, // Shorter duration
        gravity: 'bottom', // Appear at the bottom
        position: 'right', // Appear on the right
        stopOnFocus: true,
        style: {
            background: backgroundColor,
            borderRadius: "8px",
            boxShadow: "0 4px 12px rgba(0,0,0,0.15)"
        }
    }).showToast();
}

// Helper to render avatar safely
function renderAvatar(element, user, nameProperty = 'nickname', avatarProperty = 'avatar') {
    element.innerHTML = ''; // Clear previous content
    const avatarUrl = user[avatarProperty];
    const name = user[nameProperty] || 'User';
    
    if (avatarUrl) {
        const img = document.createElement('img');
        img.src = avatarUrl;
        img.alt = name.charAt(0).toUpperCase();
        img.style.width = '100%';
        img.style.height = '100%';
        img.style.borderRadius = '50%';
        img.style.objectFit = 'cover';
        element.appendChild(img);
    } else {
        element.textContent = name.charAt(0).toUpperCase();
    }
}

document.addEventListener('DOMContentLoaded', async () => {
    // 1. Check Auth & Load user data
    const token = localStorage.getItem('token');
    const userStr = localStorage.getItem('user');
    if (!token || !userStr) {
        window.location.href = 'index.html';
        return;
    }
    currentUser = JSON.parse(userStr);
    
    // 保存原始 account 信息（防止被 profile 覆盖）
    const originalAccount = currentUser.account || currentUser.username || currentUser.email;
    console.log('[SuperAdmin Debug] Initial account from localStorage:', originalAccount);
    console.log('[SuperAdmin Debug] Initial currentUser:', JSON.stringify(currentUser, null, 2));
    
    // 快速检查：如果 localStorage 中的 account 已经是 "SuperAdmin"，直接标记为 SuperAdmin
    const isQuickSuperAdmin = (originalAccount === 'SuperAdmin');
    console.log('[SuperAdmin Debug] Quick SuperAdmin check:', isQuickSuperAdmin);
    
    // 获取用户账号信息（用于 SuperAdmin 识别）
    let userAccount = originalAccount;
    try {
        const accountInfo = await API.authenticatedFetch('/profile/me/account');
        console.log('[SuperAdmin Debug] Account info from API (raw):', accountInfo);
        console.log('[SuperAdmin Debug] Account info type:', typeof accountInfo);
        console.log('[SuperAdmin Debug] Account info keys:', accountInfo ? Object.keys(accountInfo) : 'null');
        
        if (accountInfo) {
            // 处理不同的响应格式
            if (typeof accountInfo === 'string') {
                userAccount = accountInfo;
            } else if (accountInfo.account) {
                userAccount = accountInfo.account;
            } else if (accountInfo.data && accountInfo.data.account) {
                userAccount = accountInfo.data.account;
            }
            
            if (userAccount && userAccount !== originalAccount) {
                console.log('[SuperAdmin Debug] Updated userAccount from API:', userAccount);
                currentUser.account = userAccount;
                currentUser.username = userAccount;
            }
        } else {
            console.warn('[SuperAdmin Debug] accountInfo is null or undefined');
        }
    } catch(e) {
        console.warn("[SuperAdmin Debug] Could not fetch account info, using stored value:", e);
        console.warn("[SuperAdmin Debug] Error details:", e.message, e.stack);
    }
    
    // 确保 userAccount 有值
    if (!userAccount) {
        userAccount = originalAccount;
        console.warn('[SuperAdmin Debug] userAccount is empty, using originalAccount:', originalAccount);
    }
    
    // Load full profile to get avatar
    try {
        const fullProfile = await API.authenticatedFetch('/profile/me');
        console.log('[SuperAdmin Debug] Full profile from API:', fullProfile);
        
        // 保存 account 字段，防止被 fullProfile 覆盖
        const savedAccount = currentUser.account || userAccount || originalAccount;
        const savedUsername = currentUser.username || userAccount || originalAccount;
        
        // 合并时保留 account 字段（优先使用已保存的 account）
        currentUser = { 
            ...fullProfile,  // 先展开 fullProfile（可能包含 avatar, nickname 等）
            ...currentUser,  // 再展开 currentUser（保留 id 等）
            account: savedAccount,  // 强制使用保存的 account
            username: savedUsername  // 强制使用保存的 username
        };
        console.log('[SuperAdmin Debug] After merging profile, account:', currentUser.account);
        localStorage.setItem('user', JSON.stringify(currentUser)); // Update local storage
    } catch(e) { 
        console.error("[SuperAdmin Debug] Could not fetch full profile", e);
        // 如果获取 profile 失败，确保 account 仍然存在
        if (!currentUser.account) {
            currentUser.account = userAccount || originalAccount;
            currentUser.username = userAccount || originalAccount;
        }
    }

    // Check if user is SuperAdmin (account must be exactly "SuperAdmin")
    // 检查多个可能的字段：account, username, email, 以及从 API 获取的 userAccount
    const finalAccount = currentUser.account || userAccount || originalAccount;
    const isSuperAdmin = (finalAccount === 'SuperAdmin') || 
                         (currentUser.account === 'SuperAdmin') || 
                         (currentUser.username === 'SuperAdmin') || 
                         (currentUser.email === 'SuperAdmin') ||
                         (userAccount === 'SuperAdmin') ||
                         (originalAccount === 'SuperAdmin') ||
                         isQuickSuperAdmin;
    
    console.log('=== SuperAdmin Check (Final) ===');
    console.log('Final account:', finalAccount);
    console.log('User info:', { 
        account: currentUser.account, 
        username: currentUser.username, 
        email: currentUser.email,
        userAccount: userAccount,
        originalAccount: originalAccount,
        finalAccount: finalAccount,
        isSuperAdmin: isSuperAdmin,
        fullUser: currentUser
    });

    // 2. Setup UI
    document.getElementById('currentUserName').textContent = currentUser.nickname || currentUser.username;
    const userAvatarEl = document.getElementById('currentUserAvatar');
    renderAvatar(userAvatarEl, currentUser, 'username');
    
    document.getElementById('logoutBtn').addEventListener('click', logout);
    
    // 如果是 SuperAdmin，只显示  授权管理页面，隐藏其他导航项
    if (isSuperAdmin) {
        console.log('SuperAdmin detected! Setting up authorization view...');
        
        // 隐藏普通用户的导航项
        const chatsNav = document.querySelectorAll('.nav-item[data-view="chats"]');
        const discoverNav = document.querySelectorAll('.nav-item[data-view="discover"]');
        const profileNav = document.querySelectorAll('.nav-item[data-view="profile"]');
        
        chatsNav.forEach(el => {
            el.style.display = 'none';
            console.log('Hidden chats nav item');
        });
        discoverNav.forEach(el => {
            el.style.display = 'none';
            console.log('Hidden discover nav item');
        });
        profileNav.forEach(el => {
            el.style.display = 'none';
            console.log('Hidden profile nav item');
        });
        
        // 显示授权管理入口
        const authNavItem = document.getElementById('authNavItem');
        const authView = document.getElementById('authorization-view');
        
        console.log('authNavItem:', authNavItem);
        console.log('authorization-view:', authView);
        
        if (authNavItem) {
            authNavItem.style.display = '';
            console.log('Showing authorization nav item');
            
            // 默认激活授权管理页面
            document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
            document.querySelectorAll('.view-section').forEach(v => v.classList.remove('active'));
            
            authNavItem.classList.add('active');
            console.log('Activated authorization nav item');
            
            if (authView) {
                authView.classList.add('active');
                console.log('Activated authorization view');
            } else {
                console.error('authorization-view element not found!');
            }
            
            // 加载授权管理页面
            setTimeout(() => {
                if (typeof loadAuthorizationPage === 'function') {
                    console.log('Calling loadAuthorizationPage...');
                    loadAuthorizationPage();
                } else {
                    console.error('loadAuthorizationPage function not found!');
                }
            }, 100);
        } else {
            console.error('authNavItem element not found!');
        }
    } else {
        console.log('Not SuperAdmin, hiding authorization view');
        // 普通用户隐藏授权管理入口
        const authNavItem = document.getElementById('authNavItem');
        if (authNavItem) {
            authNavItem.style.display = 'none';
        }
    }
    
    // Main Navigation
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', (e) => {
            const view = e.currentTarget.dataset.view;
            document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
            document.querySelectorAll('.view-section').forEach(v => v.classList.remove('active'));
            
            e.currentTarget.classList.add('active');
            document.getElementById(view + '-view').classList.add('active');
            
            if (view === 'profile') {
                loadProfile();
                loadUserSettings();
            }
            if (view === 'discover') {
                loadRecommendations();
            }
            if (view === 'authorization') {
                if (typeof loadAuthorizationPage === 'function') {
                    loadAuthorizationPage();
                }
            }
        });
    });
    
    // Settings button
    document.getElementById('settingsBtn').addEventListener('click', () => {
        const settingsSection = document.getElementById('settingsSection');
        settingsSection.classList.toggle('hidden');
        if (!settingsSection.classList.contains('hidden')) {
            loadUserSettings();
        }
    });
    
    // Save settings button
    document.getElementById('saveSettingsBtn').addEventListener('click', saveUserSettings);

    // Sidebar Tabs
    document.querySelectorAll('.sidebar .tab-btn').forEach(tab => {
        tab.addEventListener('click', (e) => {
            const tabType = e.currentTarget.id.replace('tab', '').toLowerCase();
            switchTab(tabType);
        });
    });

    // Event listeners
    document.getElementById('sendBtn').addEventListener('click', sendMessage);
    document.getElementById('messageInput').addEventListener('keypress', (e) => { if (e.key === 'Enter') sendMessage(); });
    document.getElementById('discoverBtn').addEventListener('click', () => discoverUsers(document.getElementById('discoverSearch').value));
    
    // File upload listeners
    document.getElementById('fileBtn').addEventListener('click', () => document.getElementById('fileInput').click());
    document.getElementById('imageBtn').addEventListener('click', () => document.getElementById('imageInput').click());
    document.getElementById('fileInput').addEventListener('change', (e) => handleFileSelect(e, 'FILE'));
    document.getElementById('imageInput').addEventListener('change', (e) => handleFileSelect(e, 'IMAGE'));

    // 3. Connect WebSocket
    connectWebSocket(token);
    updateFriendRequestCount(); // Init badge count
    
    // 3.5. Load offline messages on startup
    loadOfflineMessages();

    // 4. Load Initial Data
    const hash = window.location.hash;
    if (hash === '#profile') {
        document.querySelector('.nav-item[data-view="profile"]').click();
    } else if (hash === '#discover') {
        const discoverTab = document.querySelector('.nav-item[data-view="discover"]');
        if (discoverTab) {
            discoverTab.click();
            // click handler calls loadRecommendations, but just in case:
            loadRecommendations(); 
        }
    } else {
        switchTab('conversations');
    }
});

// ... (WebSocket and other functions will follow) ...
// The rest of the file will be appended in subsequent calls
function parseDate(dateInput) {
    if (!dateInput) return new Date();
    if (Array.isArray(dateInput)) {
        return new Date(dateInput[0], dateInput[1] - 1, dateInput[2], dateInput[3], dateInput[4], dateInput[5]);
    }
    return new Date(dateInput);
}

let heartbeatInterval = null;
let reconnectAttempts = 0;
const MAX_RECONNECT_ATTEMPTS = 5;
const RECONNECT_DELAY = 3000; // 3秒
const HEARTBEAT_INTERVAL = 30000; // 30秒发送一次心跳

function connectWebSocket(token) {
    const socket = new SockJS(CONFIG.WS_URL + '?token=' + token);
    stompClient = Stomp.over(socket);
    stompClient.debug = null; 

    stompClient.connect({}, (frame) => {
        showToast('Connected to chat service');
        reconnectAttempts = 0; // 重置重连次数
        
        // 订阅消息队列
        stompClient.subscribe('/user/queue/messages', (messageOutput) => {
            handleIncomingMessage(JSON.parse(messageOutput.body));
        });
        stompClient.subscribe('/user/queue/notifications', (notificationOutput) => {
            handleNotification(JSON.parse(notificationOutput.body));
        });
        
        // 启动心跳保活
        startHeartbeat();
    }, (error) => {
        console.error('WebSocket connection error:', error);
        stopHeartbeat();
        
        // 自动重连
        if (reconnectAttempts < MAX_RECONNECT_ATTEMPTS) {
            reconnectAttempts++;
            showToast(`连接断开，正在重连 (${reconnectAttempts}/${MAX_RECONNECT_ATTEMPTS})...`, 'warning');
            setTimeout(() => {
                connectWebSocket(token);
            }, RECONNECT_DELAY);
        } else {
            showToast('连接失败，请刷新页面重试', 'error');
        }
    });
}

// 启动心跳保活
function startHeartbeat() {
    stopHeartbeat(); // 先清除旧的定时器
    
    heartbeatInterval = setInterval(() => {
        if (stompClient && stompClient.connected) {
            try {
                stompClient.send("/app/heartbeat", {}, JSON.stringify({}));
                console.debug('Heartbeat sent');
            } catch (error) {
                console.error('Failed to send heartbeat:', error);
            }
        } else {
            stopHeartbeat();
        }
    }, HEARTBEAT_INTERVAL);
}

// 停止心跳保活
function stopHeartbeat() {
    if (heartbeatInterval) {
        clearInterval(heartbeatInterval);
        heartbeatInterval = null;
    }
}

async function refreshUnreadBadgeOnly() {
    try {
        const conversations = await API.getConversations();
        let totalUnread = 0;
        if (conversations && conversations.length > 0) {
            totalUnread = conversations.reduce((sum, conv) => sum + (conv.unreadCount || 0), 0);
        }
        updateBadge('chatsBadge', totalUnread);
    } catch (error) { console.error('Failed to update unread badge:', error); }
}

function handleIncomingMessage(message) {
    console.log('[WebSocket Received]', message); // Log the incoming message for debugging

    if (currentConversationId && message.conversationId === currentConversationId) {
        renderMessage(message, false);
        scrollToBottom();
        markAsRead(currentConversationId);
    } else {
        showToast(`New message from another chat!`);
    }
    
    // Check if we are currently on the Chats tab
    const isChatsTabActive = document.getElementById('tabConversations').classList.contains('active');
    
    if (isChatsTabActive) {
        // If on Chats tab, reload list to show new message preview and update badge
        loadConversations();
    } else {
        // If on other tabs (like Requests), ONLY update the unread badge
        refreshUnreadBadgeOnly();
    }
}

function handleNotification(notification) {
    if (notification.type === 'FRIEND_REQUEST') {
        showToast('You have a new friend request!');
        updateFriendRequestCount(); // Update badge
        if (document.getElementById('tabRequests').classList.contains('active')) {
            loadFriendRequests();
        }
    }
}

async function switchTab(tab) {
    document.querySelectorAll('.sidebar .tab-btn').forEach(t => t.classList.remove('active'));
    document.getElementById(`tab${tab.charAt(0).toUpperCase() + tab.slice(1)}`).classList.add('active');

    const listContainer = document.getElementById('listContainer');
    listContainer.innerHTML = '';
    showSpinner(true);

    try {
        if (tab === 'conversations') await loadConversations();
        else if (tab === 'friends') await loadFriends();
        else if (tab === 'requests') await loadFriendRequests();
    } finally {
        showSpinner(false);
    }
}

async function loadConversations() {
    try {
        const conversations = await API.getConversations();
        
        // Calculate total unread count
        let totalUnread = 0;
        if (conversations && conversations.length > 0) {
            totalUnread = conversations.reduce((sum, conv) => sum + (conv.unreadCount || 0), 0);
        }
        console.log('Conversations loaded:', conversations);
        console.log('Total unread count:', totalUnread);
        
        updateBadge('chatsBadge', totalUnread);

        // Only render the list if the Conversations tab is active
        if (document.getElementById('tabConversations').classList.contains('active')) {
            renderList(conversations, 'conversation');
        }
    } catch (error) { console.error('Failed to load conversations:', error); }
}

async function loadFriends() {
    try {
        const friends = await API.getFriends();
        renderList(friends, 'friend');
    } catch (error) { console.error('Failed to load friends:', error); }
}

async function loadFriendRequests() {
    try {
        const requests = await API.getFriendRequests();
        renderRequestsList(requests);
    } catch (error) { console.error('Failed to load friend requests:', error); }
}

function renderRequestsList(requests) {
    const container = document.getElementById('listContainer');
    container.innerHTML = '';

    if (!requests || requests.length === 0) {
        const emptyState = document.createElement('div');
        emptyState.className = 'empty-state';
        emptyState.innerHTML = '<p>No new friend requests.</p>'; // Static HTML, safe
        container.appendChild(emptyState);
        return;
    }

    requests.forEach(req => {
        const fromUsername = req.fromUsername || 'User';

        const el = document.createElement('div');
        el.className = 'list-item';

        const avatar = document.createElement('div');
        avatar.className = 'avatar';
        avatar.textContent = fromUsername.charAt(0).toUpperCase();

        const itemInfo = document.createElement('div');
        itemInfo.className = 'item-info';

        const itemName = document.createElement('div');
        itemName.className = 'item-name';
        itemName.textContent = fromUsername;

        const itemStatus = document.createElement('div');
        itemStatus.className = 'item-status';
        itemStatus.textContent = req.message || 'Wants to be your friend.';

        itemInfo.appendChild(itemName);
        itemInfo.appendChild(itemStatus);

        const requestActions = document.createElement('div');
        requestActions.className = 'request-actions';

        const acceptBtn = document.createElement('button');
        acceptBtn.className = 'btn btn-accept';
        acceptBtn.textContent = 'Accept';
        acceptBtn.onclick = (e) => handleFriendRequest(req.requestId, true, e.currentTarget);

        const rejectBtn = document.createElement('button');
        rejectBtn.className = 'btn btn-reject';
        rejectBtn.textContent = 'Reject';
        rejectBtn.onclick = (e) => handleFriendRequest(req.requestId, false, e.currentTarget);

        requestActions.appendChild(acceptBtn);
        requestActions.appendChild(rejectBtn);

        el.appendChild(avatar);
        el.appendChild(itemInfo);
        el.appendChild(requestActions);
        
        container.appendChild(el);
    });
}

window.handleFriendRequest = async function(requestId, accept, button) {
    const listItem = button.closest('.list-item');
    const buttons = listItem.querySelectorAll('button');
    buttons.forEach(btn => btn.disabled = true);

    try {
        await API.handleFriendRequest(requestId, accept);
        showToast(`Request ${accept ? 'accepted' : 'rejected'}.`, 'success');
        // Refresh the page to update all states (badges, friends list, etc.)
        setTimeout(() => location.reload(), 1000);
    } catch(e) {
        showToast('Action failed.', 'error');
        buttons.forEach(btn => btn.disabled = false);
    }
}

function renderList(items, type) {
    const container = document.getElementById('listContainer');
    container.innerHTML = '';

    if (!items || items.length === 0) {
        const emptyState = document.createElement('div');
        emptyState.className = 'empty-state';
        emptyState.innerHTML = `<p>No ${type}s found.</p>`; // Static, safe
        container.appendChild(emptyState);
        return;
    }

    items.forEach(item => {
        const el = document.createElement('div');
        el.className = 'list-item';

        let name, id, unread = 0, otherUserId = null, lastMsg = '', avatarUrl = null;

        if (type === 'conversation') {
            name = item.otherUserNickname || 'Chat';
            id = item.id;
            unread = item.unreadCount || 0;
            otherUserId = item.otherUserId;
            avatarUrl = item.otherUserAvatar;
            if (item.lastMessageContent) {
                lastMsg = item.lastMessageContent.length > 25 ? item.lastMessageContent.substring(0, 25) + '...' : item.lastMessageContent;
            }
        } else { // friend
            name = item.remark || item.nickname || 'Friend';
            id = item.userId;
            avatarUrl = item.avatar;
        }

        const avatar = document.createElement('div');
        avatar.className = 'avatar';
        const avatarChar = (name || 'U').charAt(0).toUpperCase();

        if (avatarUrl) {
            const img = document.createElement('img');
            img.src = avatarUrl;
            img.alt = avatarChar;
            img.className = 'avatar-img';
            avatar.appendChild(img);
        } else {
            avatar.textContent = avatarChar;
        }

        const itemInfo = document.createElement('div');
        itemInfo.className = 'item-info';

        const itemName = document.createElement('div');
        itemName.className = 'item-name';
        itemName.textContent = name;
        itemInfo.appendChild(itemName);

        if (lastMsg) {
            const itemStatus = document.createElement('div');
            itemStatus.className = 'item-status';
            itemStatus.textContent = lastMsg;
            itemInfo.appendChild(itemStatus);
        }
        
        el.appendChild(avatar);
        el.appendChild(itemInfo);

        if (unread > 0) {
            const unreadBadge = document.createElement('div');
            unreadBadge.className = 'unread-badge';
            unreadBadge.textContent = unread;
            el.appendChild(unreadBadge);
        }

        el.onclick = () => {
            if (type === 'conversation') openConversation(id, name, otherUserId);
            else startConversation(id, name);
        };
        
        container.appendChild(el);
    });
}

let currentPage = 1;
let hasMoreMessages = true;
let isLoadingMessages = false;

async function openConversation(conversationId, name, receiverId) {
    currentConversationId = conversationId;
    currentReceiverId = receiverId;
    currentPage = 1;
    hasMoreMessages = true;
    
    document.getElementById('chatTitle').textContent = name;
    document.getElementById('inputArea').classList.remove('hidden');
    document.getElementById('messagesContainer').innerHTML = '';

    showSpinner(true);
    try {
        await loadMessages(conversationId, 1);
        markAsRead(conversationId);
        // Refresh unread count after marking as read
        setTimeout(() => refreshUnreadBadgeOnly(), 500);
    } catch (error) {
        console.error('Failed to load messages:', error);
    } finally {
        showSpinner(false);
    }
    
    // Add scroll listener for pagination
    const messagesContainer = document.getElementById('messagesContainer');
    messagesContainer.addEventListener('scroll', handleScroll);
}

async function loadMessages(conversationId, page) {
    if (isLoadingMessages || (!hasMoreMessages && page > 1)) return;
    
    isLoadingMessages = true;
    try {
        const messages = await API.getMessages(conversationId, page);
        const msgList = Array.isArray(messages) ? messages : (messages.content || []);
        
        if (msgList.length === 0) {
            if (page === 1) {
                document.getElementById('messagesContainer').innerHTML = '<div class="empty-state"><p>Say hi! 👋</p></div>';
            }
            hasMoreMessages = false;
        } else {
            if (page === 1) {
                document.getElementById('messagesContainer').innerHTML = '';
            }
            
            // If loading older messages, prepend them
            if (page > 1) {
                const container = document.getElementById('messagesContainer');
                const firstChild = container.firstChild;
                msgList.reverse().forEach(msg => {
                    const msgDiv = createMessageElement(msg);
                    container.insertBefore(msgDiv, firstChild);
                });
            } else {
                msgList.forEach(msg => renderMessage(msg));
                scrollToBottom();
            }
            
            hasMoreMessages = msgList.length >= 50; // Assuming pageSize is 50
        }
    } catch (error) {
        console.error('Failed to load messages:', error);
    } finally {
        isLoadingMessages = false;
    }
}

function createMessageElement(msg) {
    const div = document.createElement('div');
    const isSent = msg.senderId === currentUser.id;
    div.className = `message ${isSent ? 'sent' : 'received'}`;
    
    if (msg.messageType === 'IMAGE' || msg.messageType === 'FILE') {
        const attachment = parseAttachmentContent(msg.content);
        const fileDiv = document.createElement('div');
        fileDiv.className = 'message-file';
        
        if (msg.messageType === 'IMAGE') {
            const img = document.createElement('img');
            const url = (attachment && attachment.url) ? attachment.url : msg.content;
            img.src = url;
            img.alt = (attachment && attachment.name) ? attachment.name : (msg.fileName || '图片');
            img.onclick = () => window.open(url, '_blank');
            fileDiv.appendChild(img);
        } else {
            const link = document.createElement('a');
            const url = (attachment && attachment.url) ? attachment.url : msg.content;
            link.href = url;
            link.target = '_blank';
            link.className = 'message-file-link';
            // 尽量让下载时使用原文件名（同源链接时最有效）
            if (attachment && attachment.name) link.download = attachment.name;
            
            const icon = document.createElement('span');
            icon.className = 'message-file-icon';
            icon.textContent = '📄';
            
            const info = document.createElement('div');
            info.className = 'message-file-info';
            
            const name = document.createElement('div');
            name.className = 'message-file-name';
            name.textContent = (attachment && attachment.name) ? attachment.name : (msg.fileName || '文件');
            
            info.appendChild(name);

            const size = document.createElement('div');
            size.className = 'message-file-size';
            const sizeBytes = (attachment && typeof attachment.size === 'number') ? attachment.size : msg.fileSize;
            size.textContent = (typeof sizeBytes === 'number') ? formatFileSize(sizeBytes) : '';
            info.appendChild(size);

            link.appendChild(icon);
            link.appendChild(info);
            fileDiv.appendChild(link);
        }
        
        div.appendChild(fileDiv);
    } else {
        div.textContent = msg.content;
    }
    
    const time = document.createElement('div');
    time.className = 'message-time';
    const date = msg.createdAt instanceof Date ? msg.createdAt : parseDate(msg.createdAt);
    time.textContent = date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    
    div.appendChild(time);
    return div;
}

function handleScroll(event) {
    const container = event.target;
    if (container.scrollTop === 0 && hasMoreMessages && !isLoadingMessages) {
        currentPage++;
        loadMessages(currentConversationId, currentPage);
    }
}

async function loadOfflineMessages() {
    try {
        const offlineMessages = await API.getOfflineMessages(50);
        if (offlineMessages && offlineMessages.length > 0) {
            showToast(`您有 ${offlineMessages.length} 条离线消息`, 'success');
            // 可以在这里显示一个通知列表或者自动打开第一个会话
        }
    } catch (error) {
        console.error('Failed to load offline messages:', error);
    }
}

async function startConversation(friendId, friendName) {
    try {
        const result = await API.createConversation(friendId);
        const conversationId = result.conversationId;
        
        document.querySelector('.nav-item[data-view="chats"]').click();
        
        // Wait for the UI to switch then open
        setTimeout(() => {
            openConversation(conversationId, friendName, friendId);
        }, 100);

    } catch (error) {
        showToast('Could not start chat.', 'error');
    }
}

function sendMessage() {
    const input = document.getElementById('messageInput');
    const content = input.value.trim();
    if (!content || !stompClient || !currentReceiverId) return;

    const message = {
        receiverId: currentReceiverId,
        content: content,
        messageType: 'TEXT'
    };
    stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(message));

    // Optimistically render the message locally for instant feedback
    renderMessage({ 
        content: content, 
        senderId: currentUser.id, 
        createdAt: new Date(),
        isLocal: true // Add a flag for local messages
    }, true);
    input.value = '';
    scrollToBottom(); 
}

async function handleFileSelect(event, messageType) {
    const files = event.target.files;
    if (!files || files.length === 0) return;
    
    for (let file of files) {
        try {
            showToast('正在上传文件...', 'success');
            const result = await API.uploadFile(file);
            const messageContent = result.content || result.fileUrl;
            
            // 发送文件消息
            if (stompClient && currentReceiverId) {
                const message = {
                    receiverId: currentReceiverId,
                    content: messageContent,
                    messageType: result.messageType || messageType
                };
                stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(message));
                
                // 优化渲染
                renderMessage({
                    content: messageContent,
                    senderId: currentUser.id,
                    createdAt: new Date(),
                    messageType: result.messageType || messageType,
                    fileName: result.fileName,
                    fileSize: result.fileSize,
                    isLocal: true
                }, true);
                scrollToBottom();
            }
        } catch (error) {
            showToast('文件上传失败', 'error');
            console.error('File upload error:', error);
        }
    }
    
    // 清空文件输入
    event.target.value = '';
}

function formatFileSize(bytes) {
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
}

// 解析后端存储的“附件消息内容”
// 新格式：JSON 字符串 {"url":"...","name":"...","size":123,"contentType":"..."}
// 旧格式：直接是 url 字符串
function parseAttachmentContent(rawContent) {
    if (!rawContent || typeof rawContent !== 'string') return null;
    const trimmed = rawContent.trim();
    if (!trimmed.startsWith('{')) return null;
    try {
        const obj = JSON.parse(trimmed);
        if (obj && typeof obj === 'object' && obj.url) return obj;
    } catch (e) {
        // ignore
    }
    return null;
}

function renderMessage(msg, isSent) {
    if (typeof isSent === 'undefined') isSent = (msg.senderId === currentUser.id);

    const container = document.getElementById('messagesContainer');
    if (container.querySelector('.empty-state')) container.innerHTML = ''; // Clear empty state
    
    const div = document.createElement('div');
    div.className = `message ${isSent ? 'sent' : 'received'}`;
    
    // 处理不同类型的消息
    if (msg.messageType === 'IMAGE' || msg.messageType === 'FILE') {
        const attachment = parseAttachmentContent(msg.content);
        const fileDiv = document.createElement('div');
        fileDiv.className = 'message-file';
        
        if (msg.messageType === 'IMAGE') {
            const img = document.createElement('img');
            const url = (attachment && attachment.url) ? attachment.url : msg.content;
            img.src = url;
            img.alt = (attachment && attachment.name) ? attachment.name : (msg.fileName || '图片');
            img.onclick = () => window.open(url, '_blank');
            fileDiv.appendChild(img);
        } else {
            const link = document.createElement('a');
            const url = (attachment && attachment.url) ? attachment.url : msg.content;
            link.href = url;
            link.target = '_blank';
            link.className = 'message-file-link';
            if (attachment && attachment.name) link.download = attachment.name;
            
            const icon = document.createElement('span');
            icon.className = 'message-file-icon';
            icon.textContent = '📄';
            
            const info = document.createElement('div');
            info.className = 'message-file-info';
            
            const name = document.createElement('div');
            name.className = 'message-file-name';
            name.textContent = (attachment && attachment.name) ? attachment.name : (msg.fileName || '文件');
            
            const size = document.createElement('div');
            size.className = 'message-file-size';
            const sizeBytes = (attachment && typeof attachment.size === 'number') ? attachment.size : msg.fileSize;
            size.textContent = (typeof sizeBytes === 'number') ? formatFileSize(sizeBytes) : '';
            
            info.appendChild(name);
            info.appendChild(size);
            link.appendChild(icon);
            link.appendChild(info);
            fileDiv.appendChild(link);
        }
        
        div.appendChild(fileDiv);
    } else {
        div.textContent = msg.content;
    }
    
    const time = document.createElement('div');
    time.className = 'message-time';
    const date = msg.createdAt instanceof Date ? msg.createdAt : parseDate(msg.createdAt);
    time.textContent = date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    
    div.appendChild(time);
    container.appendChild(div);
}

function scrollToBottom() {
    const container = document.getElementById('messagesContainer');
    container.scrollTop = container.scrollHeight;
}

function markAsRead(conversationId) {
    if (stompClient && conversationId) {
        stompClient.send("/app/chat.markRead", {}, JSON.stringify({ conversationId: conversationId }));
    }
}

// Discover & Profile Logic
async function discoverUsers(keyword = '') {
    const grid = document.getElementById('discoverGrid');
    const resultsSection = document.getElementById('searchResultsSection');
    if(!keyword) {
        resultsSection.classList.add('hidden');
        grid.innerHTML = '';
        return;
    }

    resultsSection.classList.remove('hidden');
    grid.innerHTML = '<div class="spinner"></div>';
    try {
        const users = await API.searchUsers(keyword);
        renderUserGrid(users, 'discoverGrid', 'No users found matching your search.');
    } catch (error) {
        grid.innerHTML = '<div class="empty-state"><p>Could not load users.</p></div>';
    }
}

// Helper to update badge
function updateBadge(elementId, count) {
    const badge = document.getElementById(elementId);
    if (!badge) return;
    badge.textContent = count;
    if (count > 0) {
        badge.classList.remove('hidden');
    } else {
        badge.classList.add('hidden');
    }
}

async function updateFriendRequestCount() {
    try {
        const requests = await API.getFriendRequests();
        const count = requests ? requests.length : 0;
        updateBadge('requestsBadge', count);
    } catch (error) {
        console.error('Failed to update request count:', error);
    }
}

async function loadRecommendations() {
    const container = document.getElementById('recommendationsSection');
    const grid = document.getElementById('recommendationsGrid');
    
    try {
        const users = await API.recommendFriends(6); // Fetch 6 recommendations
        if (users && users.length > 0) {
            container.classList.remove('hidden');
            renderUserGrid(users, 'recommendationsGrid', 'No recommendations.');
        } else {
            container.classList.add('hidden');
        }
    } catch (error) {
        console.error('Failed to load recommendations:', error);
        container.classList.add('hidden');
    }
}

function renderUserGrid(users, containerId, emptyMessage) {
    const container = document.getElementById(containerId);
    container.innerHTML = '';
    if (!users || users.length === 0) {
        const emptyState = document.createElement('div');
        emptyState.className = 'empty-state';
        emptyState.style.gridColumn = '1 / -1';
        emptyState.innerHTML = `<p>${emptyMessage}</p>`; 
        container.appendChild(emptyState);
        return;
    }

    users.forEach(user => {
        if (user.userId === currentUser.id) return;

        const card = document.createElement('div');
        card.className = 'user-card';

        // Header
        const cardHeader = document.createElement('div');
        cardHeader.className = 'card-header';
        const cardAvatar = document.createElement('div');
        cardAvatar.className = 'card-avatar';
        const avatarChar = (user.nickname || 'U').charAt(0).toUpperCase();

        if (user.avatar) {
            const img = document.createElement('img');
            img.src = user.avatar;
            img.alt = avatarChar;
            img.className = 'avatar-img';
            cardAvatar.appendChild(img);
        } else {
            cardAvatar.textContent = avatarChar;
        }
        cardHeader.appendChild(cardAvatar);

        // Body
        const cardBody = document.createElement('div');
        cardBody.className = 'card-body';

        const cardName = document.createElement('div');
        cardName.className = 'card-name';
        cardName.textContent = user.nickname || 'User';

        const cardInfo = document.createElement('div');
        cardInfo.className = 'card-info';
        const genderSpan = document.createElement('span');
        genderSpan.textContent = user.gender || '...';
        cardInfo.appendChild(genderSpan);

        if (user.dateOfBirth) {
            const ageSpan = document.createElement('span');
            const age = new Date().getFullYear() - parseDate(user.dateOfBirth).getFullYear();
            ageSpan.textContent = `${age} y/o`;
            cardInfo.appendChild(ageSpan);
        }

        const cardBio = document.createElement('div');
        cardBio.className = 'card-bio';
        cardBio.textContent = user.bio || 'No bio provided.';

        const cardTags = document.createElement('div');
        cardTags.className = 'card-tags';

        if (user.city) {
            const cityTag = document.createElement('span');
            cityTag.className = 'card-tag';
            cityTag.style.background = '#e3f2fd';
            cityTag.style.color = '#1976d2';
            cityTag.textContent = user.city;
            cardTags.appendChild(cityTag);
        }
        if (user.interests) {
            user.interests.slice(0, 3).forEach(interestText => {
                const interestTag = document.createElement('span');
                interestTag.className = 'card-tag';
                interestTag.textContent = interestText;
                cardTags.appendChild(interestTag);
            });
        }

        const cardActions = document.createElement('div');
        cardActions.className = 'card-actions';
        const addFriendBtn = document.createElement('button');
        addFriendBtn.className = 'btn';
        addFriendBtn.textContent = 'Add Friend';
        addFriendBtn.onclick = (e) => sendFriendRequest(user.userId, e.currentTarget);
        cardActions.appendChild(addFriendBtn);

        cardBody.appendChild(cardName);
        cardBody.appendChild(cardInfo);
        cardBody.appendChild(cardBio);
        cardBody.appendChild(cardTags);
        cardBody.appendChild(cardActions);
        
        card.appendChild(cardHeader);
        card.appendChild(cardBody);

        container.appendChild(card);
    });
}

function renderDiscoverList(users) {
    renderUserGrid(users, 'discoverGrid', 'No users found.');
}

window.sendFriendRequest = async function(userId, btn) {
    btn.disabled = true;
    btn.textContent = 'Sending...';
    try {
        await API.sendFriendRequest(userId);
        showToast('Friend request sent!', 'success');
        btn.textContent = 'Sent';
    } catch (error) {
        btn.disabled = false;
        btn.textContent = 'Add Friend';
    }
};

async function loadProfile() {
    try {
        const user = await API.authenticatedFetch('/profile/me');
        currentUser = { ...currentUser, ...user }; // Update global user object
        localStorage.setItem('user', JSON.stringify(currentUser));

        document.getElementById('profileName').textContent = user.nickname || currentUser.username;
        const avatarEl = document.getElementById('profileAvatar');
        renderAvatar(avatarEl, user);

        document.getElementById('profileBio').textContent = user.bio || 'No bio yet.';
        document.getElementById('profileCity').textContent = user.city || 'Unknown';
        
        const interestsContainer = document.getElementById('profileInterests');
        interestsContainer.innerHTML = '';
        if (user.interests && user.interests.length > 0) {
            user.interests.forEach(interest => {
                const tag = document.createElement('span');
                tag.className = 'card-tag';
                tag.textContent = interest;
                interestsContainer.appendChild(tag);
            });
        } else {
            interestsContainer.innerHTML = '<span style="color:#888; font-size:0.9rem;">No interests selected.</span>';
        }
    } catch (error) { console.error('Failed to load profile:', error); }
}

async function loadUserSettings() {
    try {
        const settings = await API.authenticatedFetch('/settings');
        if (settings) {
            document.getElementById('notificationSetting').value = settings.notification || 'all';
            document.getElementById('soundSetting').value = settings.sound || 'on';
            document.getElementById('autoDownloadSetting').value = settings.autoDownload || 'off';
            document.getElementById('themeSetting').value = settings.theme || 'light';
        }
    } catch (error) {
        console.error('Failed to load user settings:', error);
    }
}

async function saveUserSettings() {
    try {
        const settings = {
            notification: document.getElementById('notificationSetting').value,
            sound: document.getElementById('soundSetting').value,
            autoDownload: document.getElementById('autoDownloadSetting').value,
            theme: document.getElementById('themeSetting').value
        };
        await API.authenticatedFetch('/settings', {
            method: 'PUT',
            body: JSON.stringify(settings)
        });
        showToast('设置已保存', 'success');
    } catch (error) {
        showToast('保存设置失败', 'error');
        console.error('Failed to save user settings:', error);
    }
}

function logout() {
    stopHeartbeat(); // 停止心跳
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    if (stompClient) stompClient.disconnect();
    window.location.href = 'index.html';
}
