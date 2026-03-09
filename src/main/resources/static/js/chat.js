// ============================================
// AI CHATBOT - FRONTEND LOGIC
// ============================================

let sessionId = null;
const chatMessages = document.getElementById('chatMessages');
const messageInput = document.getElementById('messageInput');
const sendBtn = document.getElementById('sendBtn');
const newChatBtn = document.getElementById('newChatBtn');
const sessionList = document.getElementById('sessionList');

// Initialize
document.addEventListener('DOMContentLoaded', () => {
  initSessionAndLoadList();
  setupEventListeners();
});

function setupEventListeners() {
  // Send on Enter (Shift+Enter for new line)
  messageInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  });

  // Auto-resize textarea
  messageInput.addEventListener('input', () => {
    messageInput.style.height = 'auto';
    messageInput.style.height = Math.min(messageInput.scrollHeight, 120) + 'px';
  });

  // New chat button
  newChatBtn.addEventListener('click', () => {
    createNewSession(true);
  });

  // Sidebar suggestion clicks
  document.querySelectorAll('.info-card li').forEach(li => {
    li.addEventListener('click', () => {
      sendQuickMessage(li.textContent.replace(/"/g, ''));
    });
  });
}

async function initSessionAndLoadList() {
  try {
    await createNewSession(false);
    await loadSessionList();
    setActiveSession(sessionId);
  } catch (error) {
    console.error('Failed to create session:', error);
  }
}

async function createNewSession(resetMessages) {
  const response = await fetch('/api/chat/new-session', { method: 'POST' });
  const data = await response.json();
  sessionId = data.sessionId;
  if (resetMessages) {
    chatMessages.innerHTML = getWelcomeHTML();
  }
  await loadSessionList();
  setActiveSession(sessionId);
}

async function loadSessionList() {
  try {
    const response = await fetch('/api/chat/sessions');
    const sessions = await response.json();
    renderSessionList(sessions);
  } catch (error) {
    console.error('Failed to load sessions:', error);
  }
}

function renderSessionList(sessions) {
  if (!sessions || sessions.length === 0) {
    sessionList.innerHTML = '<div class="session-empty">No chats yet</div>';
    return;
  }

  sessionList.innerHTML = sessions.map(session => `
    <button class="session-item ${session.sessionId === sessionId ? 'active' : ''}"
            data-session-id="${session.sessionId}">
      <span class="session-title">${escapeHtml(session.title || 'New Chat')}</span>
      <span class="session-meta">${session.messageCount || 0} msgs</span>
    </button>
  `).join('');

  sessionList.querySelectorAll('.session-item').forEach(btn => {
    btn.addEventListener('click', async () => {
      const selected = btn.getAttribute('data-session-id');
      await selectSession(selected);
    });
  });
}

function setActiveSession(activeId) {
  sessionList.querySelectorAll('.session-item').forEach(btn => {
    btn.classList.toggle('active', btn.getAttribute('data-session-id') === activeId);
  });
}

async function selectSession(selectedSessionId) {
  sessionId = selectedSessionId;
  setActiveSession(sessionId);

  try {
    const response = await fetch(`/api/chat/session/${sessionId}/history`);
    const history = await response.json();
    renderHistory(history);
  } catch (error) {
    console.error('Failed to load history:', error);
  }
}

function renderHistory(history) {
  if (!history || history.length === 0) {
    chatMessages.innerHTML = getWelcomeHTML();
    return;
  }

  chatMessages.innerHTML = '';
  history.forEach(item => {
    const role = (item.role || '').toString().toLowerCase() === 'user' ? 'user' : 'assistant';
    appendMessage(role, item.content || '');
  });
}

async function sendMessage() {
  const message = messageInput.value.trim();
  if (!message) return;

  // Clear input
  messageInput.value = '';
  messageInput.style.height = 'auto';

  // Remove welcome message if present
  const welcome = chatMessages.querySelector('.welcome-message');
  if (welcome) welcome.remove();

  // Add user message to UI
  appendMessage('user', message);

  // Show typing indicator
  const typingId = showTypingIndicator();

  // Disable input while processing
  setInputEnabled(false);

  try {
    const response = await fetch('/api/chat/send', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        message: message,
        sessionId: sessionId
      })
    });

    const data = await response.json();

    // Remove typing indicator
    removeTypingIndicator(typingId);

    if (data.success) {
      // Update session ID if new
      if (data.sessionId) sessionId = data.sessionId;
      // Add AI response
      appendMessage('assistant', data.message);
      await loadSessionList();
      setActiveSession(sessionId);
    } else {
      appendMessage('assistant', '❌ ' + (data.error || 'Something went wrong.'));
    }

  } catch (error) {
    removeTypingIndicator(typingId);
    appendMessage('assistant',
        '❌ Connection error. Make sure the server and Ollama are running.');
    console.error('Chat error:', error);
  }

  setInputEnabled(true);
  messageInput.focus();
}

function sendQuickMessage(message) {
  messageInput.value = message;
  sendMessage();
}

function appendMessage(role, content) {
  const messageDiv = document.createElement('div');
  messageDiv.className = `message ${role}`;

  const avatar = role === 'user' ? '👤' : '🤖';

  // Render markdown for assistant messages
  const renderedContent = role === 'assistant'
      ? marked.parse(content)
      : escapeHtml(content);

  messageDiv.innerHTML = `
        <div class="message-avatar">${avatar}</div>
        <div class="message-content">${renderedContent}</div>
    `;

  chatMessages.appendChild(messageDiv);

  // Highlight code blocks
  messageDiv.querySelectorAll('pre code').forEach(block => {
    hljs.highlightElement(block);
  });

  // Scroll to bottom
  scrollToBottom();
}

function showTypingIndicator() {
  const id = 'typing-' + Date.now();
  const typingDiv = document.createElement('div');
  typingDiv.id = id;
  typingDiv.className = 'message assistant';
  typingDiv.innerHTML = `
        <div class="message-avatar">🤖</div>
        <div class="message-content">
            <div class="typing-indicator">
                <span></span><span></span><span></span>
            </div>
        </div>
    `;
  chatMessages.appendChild(typingDiv);
  scrollToBottom();
  return id;
}

function removeTypingIndicator(id) {
  const el = document.getElementById(id);
  if (el) el.remove();
}

function setInputEnabled(enabled) {
  messageInput.disabled = !enabled;
  sendBtn.disabled = !enabled;
}

function scrollToBottom() {
  chatMessages.scrollTop = chatMessages.scrollHeight;
}

function escapeHtml(text) {
  const div = document.createElement('div');
  div.textContent = text;
  return div.innerHTML;
}

function getWelcomeHTML() {
  return `
        <div class="welcome-message">
            <div class="welcome-icon">🤖</div>
            <h2>Welcome to JavaBot!</h2>
            <p>I'm your AI programming assistant. Ask me anything!</p>
            <div class="quick-actions">
                <button class="quick-btn" 
                    onclick="sendQuickMessage('Explain Java 17 new features')">
                    Java 17 Features
                </button>
                <button class="quick-btn" 
                    onclick="sendQuickMessage('Write a Spring Boot REST controller')">
                    Spring Boot Example
                </button>
                <button class="quick-btn" 
                    onclick="sendQuickMessage('What are design patterns?')">
                    Design Patterns
                </button>
            </div>
        </div>
    `;
}
