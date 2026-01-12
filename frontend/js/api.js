const API = {
    async login(account, password) {
        const response = await fetch(CONFIG.API_BASE_URL + '/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ account, password })
        });
        return this.handleResponse(response);
    },

    async register(account, password) {
        const response = await fetch(CONFIG.API_BASE_URL + '/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ account, password })
        });
        return this.handleResponse(response);
    },

    async getConversations() {
        return this.authenticatedFetch('/conversations');
    },

    async createConversation(otherUserId) {
        return this.authenticatedFetch('/conversations', {
            method: 'POST',
            body: JSON.stringify({ otherUserId })
        });
    },

    async getFriends() {
        return this.authenticatedFetch('/friends');
    },

    async searchUsers(keyword) {
        return this.authenticatedFetch('/friends/search', {
            method: 'POST',
            body: JSON.stringify({ keyword, page: 1, pageSize: 20 })
        });
    },

    async sendFriendRequest(toUserId, message = "Hi, let's be friends!") {
        return this.authenticatedFetch('/friends/request', {
            method: 'POST',
            body: JSON.stringify({ toUserId, message })
        });
    },

    async getFriendRequests() {
        return this.authenticatedFetch('/friends/requests/received');
    },

    async handleFriendRequest(requestId, accept) {
        return this.authenticatedFetch('/friends/request/' + requestId, {
            method: 'PUT',
            body: JSON.stringify({ accept })
        });
    },

    async getMessages(conversationId, page = 1) {
        return this.authenticatedFetch('/messages/conversation/' + conversationId + '?page=' + page);
    },

    async uploadPhoto(file) {
        const formData = new FormData();
        formData.append('file', file);
        return this.authenticatedFetch('/profile/photo', {
            method: 'POST',
            body: formData,
            // Let the browser set the Content-Type for multipart/form-data
            headers: {} 
        });
    },

    async updateRemark(friendId, remark) {
        return this.authenticatedFetch(`/friends/${friendId}/remark?remark=${encodeURIComponent(remark)}`, {
            method: 'PUT'
        });
    },

    async recommendFriends(limit = 10) {
        return this.authenticatedFetch(`/friends/recommend?limit=${limit}`);
    },

    async uploadFile(file) {
        const formData = new FormData();
        formData.append('file', file);
        return this.authenticatedFetch('/messages/upload', {
            method: 'POST',
            body: formData,
            headers: {} // Let browser set Content-Type for FormData
        });
    },

    async getOfflineMessages(limit = 50) {
        return this.authenticatedFetch(`/messages/offline?limit=${limit}`);
    },
    
    async getUserSettings() {
        return this.authenticatedFetch('/settings');
    },
    
    async saveUserSettings(settings) {
        return this.authenticatedFetch('/settings', {
            method: 'PUT',
            body: JSON.stringify(settings)
        });
    },

    // 授权管理 API (仅 SuperAdmin 可用)
    async getAllRoles() {
        return this.authenticatedFetch('/admin/authorization/roles');
    },

    async getAllPermissions() {
        return this.authenticatedFetch('/admin/authorization/permissions');
    },

    async getUserRoles(userId) {
        return this.authenticatedFetch(`/admin/authorization/users/${userId}/roles`);
    },

    async assignRoleToUser(userId, roleId) {
        return this.authenticatedFetch(`/admin/authorization/users/${userId}/roles`, {
            method: 'POST',
            body: JSON.stringify({ roleId })
        });
    },

    async removeRoleFromUser(userId, roleId) {
        return this.authenticatedFetch(`/admin/authorization/users/${userId}/roles/${roleId}`, {
            method: 'DELETE'
        });
    },

    async getAllUsers() {
        return this.authenticatedFetch('/admin/authorization/users');
    },

    async updateUserStatus(userId, status) {
        return this.authenticatedFetch(`/admin/authorization/users/${userId}/status`, {
            method: 'PUT',
            body: JSON.stringify({ status })
        });
    },

    async authenticatedFetch(endpoint, options = {}) {
        const token = localStorage.getItem('token');
        if (!token) {
            window.location.href = 'index.html';
            return Promise.reject(new Error('No token found'));
        }

        const defaultHeaders = {
            'Authorization': 'Bearer ' + token
        };

        // Do not set Content-Type for FormData
        if (!(options.body instanceof FormData)) {
            defaultHeaders['Content-Type'] = 'application/json';
        }

        const headers = {
            ...defaultHeaders,
            ...options.headers
        };

        const response = await fetch(CONFIG.API_BASE_URL + endpoint, {
            ...options,
            headers
        });

        return this.handleResponse(response, options.suppressErrorToast);
    },

    async handleResponse(response, suppressErrorToast = false) {
        if (response.status === 401) {
            localStorage.removeItem('token');
            window.location.href = 'index.html';
            throw new Error('Unauthorized. Please login again.');
        }
        
        const data = await response.json();
        if (!response.ok) {
            const msg = data.message || 'Request failed';
            if (!suppressErrorToast) {
                if (window.Toastify) {
                    Toastify({ 
                        text: msg, 
                        duration: 3000,
                        style: { background: "#ff4757" }
                    }).showToast();
                } else {
                    alert(msg);
                }
            }
            throw new Error(msg);
        }
        return data.data;
    }
};
