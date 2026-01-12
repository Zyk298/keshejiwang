// 授权管理页面逻辑

let currentAuthTab = 'roles';

// 初始化授权管理页面
document.addEventListener('DOMContentLoaded', () => {
    // 授权管理标签切换
    document.querySelectorAll('.auth-tab-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const tab = e.currentTarget.dataset.tab;
            switchAuthTab(tab);
        });
    });

    // 刷新按钮
    document.getElementById('refreshRolesBtn')?.addEventListener('click', () => loadRoles());
    document.getElementById('refreshUsersBtn')?.addEventListener('click', () => loadUsers());
    document.getElementById('refreshUserRolesBtn')?.addEventListener('click', () => {
        const selectedUserId = document.getElementById('selectedUserSection')?.dataset.userId;
        if (selectedUserId) {
            loadUserRoles(selectedUserId);
        }
    });
});

// 切换授权管理标签
function switchAuthTab(tab) {
    currentAuthTab = tab;
    
    // 更新按钮状态
    document.querySelectorAll('.auth-tab-btn').forEach(btn => {
        if (btn.dataset.tab === tab) {
            btn.classList.add('active');
        } else {
            btn.classList.remove('active');
        }
    });

    // 更新内容显示
    document.querySelectorAll('.auth-tab-content').forEach(content => {
        if (content.id === `${tab}-tab`) {
            content.classList.add('active');
        } else {
            content.classList.remove('active');
        }
    });

    // 加载对应标签的数据
    if (tab === 'roles') {
        loadRoles();
    } else if (tab === 'user-roles') {
        loadUsers();
    }
}

// 加载授权管理页面
async function loadAuthorizationPage() {
    console.log("Loading authorization page...");
    try {
        showSpinner(true);
        await loadRoles();
    } catch (error) {
        console.error("Failed to load authorization data:", error);
        showToast("加载授权数据失败", 'error');
    } finally {
        showSpinner(false);
    }
}

// 加载角色列表（实际是用户列表，用于账户管理）
async function loadRoles() {
    const tbody = document.getElementById('rolesTableBody');
    if (!tbody) return;
    
    tbody.innerHTML = '<tr><td colspan="5" class="empty-state">加载中...</td></tr>';
    
    try {
        const users = await API.getAllUsers();
        tbody.innerHTML = '';
        
        if (users && users.length > 0) {
            users.forEach(user => {
                const tr = document.createElement('tr');
                
                const idCell = document.createElement('td');
                idCell.textContent = user.id;
                
                const accountCell = document.createElement('td');
                const accountStrong = document.createElement('strong');
                accountStrong.textContent = user.account || '-';
                accountCell.appendChild(accountStrong);
                
                const statusCell = document.createElement('td');
                const statusBadge = document.createElement('span');
                statusBadge.className = `status-badge ${user.status === 'ACTIVE' ? 'status-active' : 'status-inactive'}`;
                statusBadge.textContent = user.status === 'ACTIVE' ? '正常' : user.status === 'BANNED' ? '已冻结' : user.status || '-';
                statusCell.appendChild(statusBadge);
                
                const dateCell = document.createElement('td');
                dateCell.textContent = formatDate(user.createdAt);
                
                const actionCell = document.createElement('td');
                const actionBtn = document.createElement('button');
                actionBtn.className = user.status === 'ACTIVE' ? 'btn btn-danger btn-sm' : 'btn btn-sm';
                actionBtn.textContent = user.status === 'ACTIVE' ? '冻结账户' : '解冻账户';
                actionBtn.onclick = () => toggleUserStatus(user.id, user.status === 'ACTIVE' ? 'BANNED' : 'ACTIVE', user.account || '');
                actionCell.appendChild(actionBtn);
                
                tr.appendChild(idCell);
                tr.appendChild(accountCell);
                tr.appendChild(statusCell);
                tr.appendChild(dateCell);
                tr.appendChild(actionCell);
                
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-state">暂无用户</td></tr>';
        }
    } catch (error) {
        console.error("Failed to load users:", error);
        tbody.innerHTML = '<tr><td colspan="5" class="empty-state">加载失败</td></tr>';
        showToast("加载用户列表失败", 'error');
    }
}

// 切换用户状态（冻结/解冻）
async function toggleUserStatus(userId, newStatus, account) {
    const action = newStatus === 'BANNED' ? '冻结' : '解冻';
    if (!confirm(`确定要${action}用户 ${account} (ID: ${userId}) 的账户吗？`)) {
        return;
    }
    
    try {
        await API.updateUserStatus(userId, newStatus);
        showToast(`${action}成功`, 'success');
        await loadRoles(); // 刷新列表
    } catch (error) {
        console.error(`Failed to ${action} user:`, error);
        showToast(`${action}失败: ` + (error.message || '未知错误'), 'error');
    }
}

// 加载用户列表（从 t_user 表获取所有用户）
async function loadUsers() {
    const tbody = document.getElementById('usersTableBody');
    if (!tbody) {
        console.warn('usersTableBody not found');
        return;
    }
    
    tbody.innerHTML = '<tr><td colspan="5" class="empty-state">加载中...</td></tr>';
    
    try {
        console.log('Loading all users from t_user table...');
        const users = await API.getAllUsers();
        console.log('Received users from API:', users);
        tbody.innerHTML = '';
        
        if (users && users.length > 0) {
            console.log(`Found ${users.length} users`);
            users.forEach(user => {
                const tr = document.createElement('tr');
                const accountCell = document.createElement('td');
                accountCell.textContent = user.id;
                
                const accountTd = document.createElement('td');
                const accountStrong = document.createElement('strong');
                accountStrong.textContent = user.account || '-';
                accountTd.appendChild(accountStrong);
                
                const statusTd = document.createElement('td');
                const statusBadge = document.createElement('span');
                statusBadge.className = `status-badge ${user.status === 'ACTIVE' ? 'status-active' : 'status-inactive'}`;
                statusBadge.textContent = user.status || '-';
                statusTd.appendChild(statusBadge);
                
                const dateTd = document.createElement('td');
                dateTd.textContent = formatDate(user.createdAt);
                
                const actionTd = document.createElement('td');
                const actionBtn = document.createElement('button');
                actionBtn.className = 'btn btn-sm';
                actionBtn.textContent = '管理角色';
                actionBtn.onclick = () => selectUser(user.id, user.account || '');
                actionTd.appendChild(actionBtn);
                
                tr.appendChild(accountCell);
                tr.appendChild(accountTd);
                tr.appendChild(statusTd);
                tr.appendChild(dateTd);
                tr.appendChild(actionTd);
                
                tbody.appendChild(tr);
            });
        } else {
            console.warn('No users found in database');
            tbody.innerHTML = '<tr><td colspan="5" class="empty-state">暂无用户</td></tr>';
        }
    } catch (error) {
        console.error("Failed to load users:", error);
        console.error("Error details:", error.message, error.stack);
        tbody.innerHTML = '<tr><td colspan="5" class="empty-state">加载失败: ' + (error.message || '未知错误') + '</td></tr>';
        showToast("加载用户列表失败: " + (error.message || '未知错误'), 'error');
    }
}

// 选择用户进行角色管理（全局函数，供 HTML onclick 调用）
window.selectUser = function(userId, account) {
    const section = document.getElementById('selectedUserSection');
    const nameElement = document.getElementById('selectedUserName');
    
    if (section) {
        section.style.display = 'block';
        section.dataset.userId = userId;
        nameElement.textContent = `用户 ${account} (ID: ${userId}) 的角色管理`;
        loadUserRoles(userId);
        
        // 滚动到选中用户区域
        section.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }
}

// 加载用户角色
async function loadUserRoles(userId) {
    const content = document.getElementById('userRolesContent');
    if (!content) return;
    
    content.innerHTML = '<div class="empty-state">加载中...</div>';
    
    try {
        const [userRoles, allRoles] = await Promise.all([
            API.getUserRoles(userId),
            API.getAllRoles()
        ]);
        
        content.innerHTML = '';
        
        // 显示已分配的角色
        const assignedSection = document.createElement('div');
        assignedSection.className = 'user-roles-section';
        assignedSection.innerHTML = '<h4>已分配的角色</h4>';
        const assignedList = document.createElement('div');
        assignedList.className = 'roles-list';
        
        if (userRoles && userRoles.length > 0) {
            userRoles.forEach(role => {
                const item = createRoleItem(role, true, userId);
                assignedList.appendChild(item);
            });
        } else {
            assignedList.innerHTML = '<p class="text-muted">该用户暂无角色</p>';
        }
        assignedSection.appendChild(assignedList);
        content.appendChild(assignedSection);
        
        // 显示可分配的角色
        const availableSection = document.createElement('div');
        availableSection.className = 'user-roles-section';
        availableSection.style.marginTop = '2rem';
        availableSection.innerHTML = '<h4>可分配的角色</h4>';
        const availableList = document.createElement('div');
        availableList.className = 'roles-list';
        
        const assignedRoleIds = new Set((userRoles || []).map(r => r.id));
        const availableRoles = allRoles.filter(r => !assignedRoleIds.has(r.id));
        
        if (availableRoles.length > 0) {
            availableRoles.forEach(role => {
                const item = createRoleItem(role, false, userId);
                availableList.appendChild(item);
            });
        } else {
            availableList.innerHTML = '<p class="text-muted">所有角色已分配</p>';
        }
        availableSection.appendChild(availableList);
        content.appendChild(availableSection);
        
    } catch (error) {
        console.error("Failed to load user roles:", error);
        content.innerHTML = '<div class="empty-state">加载失败</div>';
        showToast("加载用户角色失败", 'error');
    }
}

// 创建角色项
function createRoleItem(role, isAssigned, userId) {
    const item = document.createElement('div');
    item.className = 'role-assign-item';
    
    const info = document.createElement('div');
    info.className = 'role-info';
    info.innerHTML = `
        <strong>${role.roleName}</strong>
        <span class="role-code">${role.roleCode}</span>
        ${role.description ? `<p class="role-desc">${role.description}</p>` : ''}
    `;
    
    const button = document.createElement('button');
    button.className = isAssigned ? 'btn btn-danger' : 'btn btn-assign';
    button.textContent = isAssigned ? '移除角色' : '分配角色';
    button.onclick = () => {
        if (isAssigned) {
            removeUserRole(userId, role.id);
        } else {
            assignUserRole(userId, role.id);
        }
    };
    
    item.appendChild(info);
    item.appendChild(button);
    return item;
}

// 分配角色给用户
async function assignUserRole(userId, roleId) {
    try {
        await API.assignRoleToUser(userId, roleId);
        showToast("角色分配成功", 'success');
        loadUserRoles(userId); // 刷新列表
    } catch (error) {
        console.error("Failed to assign role:", error);
        showToast("角色分配失败", 'error');
    }
}

// 移除用户角色
async function removeUserRole(userId, roleId) {
    try {
        await API.removeRoleFromUser(userId, roleId);
        showToast("角色移除成功", 'success');
        loadUserRoles(userId); // 刷新列表
    } catch (error) {
        console.error("Failed to remove role:", error);
        showToast("角色移除失败", 'error');
    }
}

// 格式化日期
function formatDate(dateStr) {
    if (!dateStr) return '-';
    const date = new Date(dateStr);
    return date.toLocaleString('zh-CN');
}

