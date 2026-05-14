function getUser() {
    try {
        const raw = localStorage.getItem('user');
        return raw ? JSON.parse(raw) : null;
    } catch {
        return null;
    }
}

function handleUnauthorized() {
    localStorage.removeItem('user');
    alert('登录已过期，请重新登录');
    window.location.href = '/login';
}

const state = {
    user: null,
    sessionId: null,
    sessions: [],
    contextMenuSessionId: null
};

function setCurrentUserText() {
    const el = document.getElementById('currentUser');
    if (!el) return;
    el.textContent = state.user ? state.user.displayName : '';
}

function appendMessage(role, text) {
    const chatBox = document.getElementById('chatBox');
    const item = document.createElement('div');
    item.className = `msg ${role}`;
    item.textContent = text;
    chatBox.appendChild(item);
    chatBox.scrollTop = chatBox.scrollHeight;
}

function resetChatBox() {
    document.getElementById('chatBox').innerHTML = '';
}

async function postJson(url, payload) {
    const response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });
    if (response.status === 401 || response.status === 403) {
        handleUnauthorized();
        throw new Error('登录已过期');
    }
    if (!response.ok) {
        const err = await response.json().catch(() => ({ reply: '请求失败' }));
        throw new Error(err.reply || '请求失败');
    }
    return response.json();
}

async function getJson(url) {
    const response = await fetch(url);
    if (response.status === 401 || response.status === 403) {
        handleUnauthorized();
        throw new Error('登录已过期');
    }
    if (!response.ok) {
        throw new Error('请求失败');
    }
    return response.json();
}

function renderSessionList() {
    const sessionList = document.getElementById('sessionList');
    sessionList.innerHTML = '';

    if (!state.sessions || state.sessions.length === 0) {
        const empty = document.createElement('div');
        empty.className = 'session-item';
        empty.textContent = '暂无会话，点击上方"新会话"开始';
        empty.style.cursor = 'default';
        empty.style.color = '#888';
        sessionList.appendChild(empty);
        return;
    }

    // 倒序显示，最新的在前
    const reversed = [...state.sessions].reverse();
    reversed.forEach((session, index) => {
        const item = document.createElement('button');
        item.type = 'button';
        item.className = 'session-item';
        if (session.id === state.sessionId) {
            item.classList.add('active');
        }
        // 显示会话标题
        item.textContent = session.title || '新会话';
        item.addEventListener('click', async () => {
            state.sessionId = session.id;
            renderSessionList();
            await loadMessages(session.id);
        });
        // 右键菜单
        item.addEventListener('contextmenu', (e) => {
            e.preventDefault();
            state.contextMenuSessionId = session.id;
            showContextMenu(e.clientX, e.clientY);
        });
        sessionList.appendChild(item);
    });
}

function showContextMenu(x, y) {
    const menu = document.getElementById('contextMenu');
    menu.style.display = 'block';
    menu.style.left = x + 'px';
    menu.style.top = y + 'px';
    // 确保菜单不超出视窗
    const rect = menu.getBoundingClientRect();
    if (rect.right > window.innerWidth) {
        menu.style.left = (x - rect.width) + 'px';
    }
    if (rect.bottom > window.innerHeight) {
        menu.style.top = (y - rect.height) + 'px';
    }
}

function hideContextMenu() {
    document.getElementById('contextMenu').style.display = 'none';
    state.contextMenuSessionId = null;
}

async function handleRename() {
    if (!state.contextMenuSessionId) return;
    const session = state.sessions.find(s => s.id === state.contextMenuSessionId);
    if (!session) return;

    const newTitle = prompt('请输入新的会话名称:', session.title || '新会话');
    if (newTitle === null) return; // 用户取消

    const trimmedTitle = newTitle.trim();
    if (!trimmedTitle) {
        alert('会话名称不能为空');
        return;
    }

    try {
        const response = await fetch(`/api/sessions/${state.contextMenuSessionId}`, {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ title: trimmedTitle })
        });
        if (!response.ok) {
            const err = await response.json().catch(() => ({ reply: '重命名失败' }));
            throw new Error(err.reply || '重命名失败');
        }
        await loadSessions();
    } catch (e) {
        alert(e.message);
    }
    hideContextMenu();
}

async function handleDelete() {
    if (!state.contextMenuSessionId) return;

    if (!confirm('确定要删除该会话吗？删除后无法恢复。')) {
        hideContextMenu();
        return;
    }

    try {
        const response = await fetch(`/api/sessions/${state.contextMenuSessionId}/delete`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' }
        });
        if (!response.ok) {
            const err = await response.json().catch(() => ({ reply: '删除失败' }));
            throw new Error(err.reply || '删除失败');
        }
        if (state.sessionId === state.contextMenuSessionId) {
            state.sessionId = null;
        }
        await loadSessions();
    } catch (e) {
        alert(e.message);
    }
    hideContextMenu();
}

async function loadSessions() {
    if (!state.user) return;

    try {
        state.sessions = await getJson('/api/sessions');
    } catch (e) {
        state.sessions = [];
    }

    if (!state.sessionId && state.sessions.length > 0) {
        state.sessionId = state.sessions[0].id;
    }
    renderSessionList();

    if (state.sessionId) {
        await loadMessages(state.sessionId);
    } else {
        resetChatBox();
        appendMessage('system', '欢迎使用智能客服，请点击左侧"新会话"开始咨询。');
    }
}

async function loadMessages(sessionId) {
    resetChatBox();
    try {
        const messages = await getJson(`/api/sessions/${sessionId}/messages`);
        if (messages.length === 0) {
            appendMessage('system', '新会话已创建，请开始提问。');
            return;
        }
        for (const msg of messages) {
            appendMessage(msg.role, msg.content);
        }
    } catch (e) {
        appendMessage('system', '加载历史消息失败。');
    }
}

async function ensureSession() {
    if (state.sessionId) return state.sessionId;
    try {
        const session = await postJson('/api/sessions', {});
        state.sessionId = session.id;
        await loadSessions();
    } catch (e) {
        appendMessage('system', '创建会话失败，请刷新重试。');
    }
    return state.sessionId;
}

async function createSession() {
    if (!state.user) {
        appendMessage('system', '请先登录。');
        return;
    }
    try {
        const session = await postJson('/api/sessions', {});
        state.sessionId = session.id;
        await loadSessions();
    } catch (e) {
        appendMessage('system', '创建会话失败。');
    }
}

async function sendMessage() {
    const messageInput = document.getElementById('messageInput');
    if (!state.user) {
        appendMessage('system', '请先登录。');
        return;
    }
    const message = messageInput.value.trim();
    if (!message) {
        appendMessage('system', '请输入消息内容。');
        return;
    }

    const sessionId = await ensureSession();
    if (!sessionId) return;

    appendMessage('user', message);
    messageInput.value = '';

    try {
        const data = await postJson('/api/chat', { sessionId, message });
        if (!data.success) {
            appendMessage('system', data.reply || '请求失败');
            return;
        }
        appendMessage('assistant', data.reply || '未获取到回复');
        await loadSessions();
    } catch (error) {
        appendMessage('system', '网络异常，请检查服务状态。');
    }
}

function logout() {
    localStorage.removeItem('user');
    // 调用服务端 logout 接口清除 HttpSession
    fetch('/api/auth/logout', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' }
    }).finally(() => {
        window.location.href = '/login';
    });
}

// 所有逻辑在 DOM 加载完成后执行
document.addEventListener('DOMContentLoaded', function () {
    state.user = getUser();
    setCurrentUserText();

    if (!state.user) {
        window.location.href = '/login';
        return;
    }

    loadSessions();

    document.getElementById('logoutBtn').addEventListener('click', logout);
    document.getElementById('newSessionBtn').addEventListener('click', createSession);
    document.getElementById('sendBtn').addEventListener('click', sendMessage);
    document.getElementById('messageInput').addEventListener('keydown', (event) => {
        if (event.key === 'Enter') sendMessage();
    });

    // 上下文菜单事件
    document.getElementById('renameBtn').addEventListener('click', handleRename);
    document.getElementById('deleteBtn').addEventListener('click', handleDelete);
    document.addEventListener('click', hideContextMenu);
});
