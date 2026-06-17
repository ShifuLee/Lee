<template>
  <div class="chat-container">
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <h2>在线用户 ({{ onlineUsers.length }})</h2>
      </div>
      <div class="user-list">
        <div 
          v-for="user in onlineUsers" 
          :key="user.id"
          class="user-item"
          :class="{ active: selectedUser?.id === user.id }"
          @click="startPrivateChat(user)"
        >
          <div class="user-avatar">{{ user.nickname.charAt(0) }}</div>
          <div class="user-info">
            <div class="user-name">{{ user.nickname }}</div>
          </div>
          <div class="online-status"></div>
        </div>
      </div>
    </div>

    <div class="chat-main">
      <div class="chat-header">
        <div>
          <h3>{{ selectedUser ? `私聊 - ${selectedUser.nickname}` : '群聊大厅' }}</h3>
        </div>
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </div>

      <div class="chat-messages" ref="messagesContainer">
        <div 
          v-for="msg in currentMessages" 
          :key="msg.id || msg.sendTime"
          class="message-item"
          :class="{ self: msg.fromUserId === user.id }"
        >
          <div class="message-avatar">{{ getAvatarName(msg) }}</div>
          <div class="message-content">
            <div class="message-bubble">{{ msg.content }}</div>
            <div class="message-time">{{ formatTime(msg.sendTime) }}</div>
          </div>
        </div>
        
        <div v-if="currentMessages.length === 0" class="empty-state">
          {{ selectedUser ? '开始与 ' + selectedUser.nickname + ' 的私聊吧' : '欢迎来到群聊大厅，开始聊天吧' }}
        </div>
      </div>

      <div class="message-input-area">
        <input 
          type="text" 
          class="message-input"
          v-model="inputMessage"
          placeholder="输入消息..."
          @keyup.enter="sendMessage"
        />
        <button 
          class="send-btn" 
          @click="sendMessage"
          :disabled="!inputMessage.trim()"
        >
          发送
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { get } from '../utils/request'
import WebSocketClient from '../utils/websocket'

const props = defineProps({
  user: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['logout'])

const onlineUsers = ref([])
const selectedUser = ref(null)
const inputMessage = ref('')
const groupMessages = ref([])
const privateChats = ref({})
const messagesContainer = ref(null)

const wsClient = new WebSocketClient()

const currentMessages = computed(() => {
  if (selectedUser.value) {
    return privateChats.value[selectedUser.value.id] || []
  }
  return groupMessages.value
})

onMounted(async () => {
  await loadHistoryMessages()
  connectWebSocket()
})

onUnmounted(() => {
  wsClient.close()
})

watch(currentMessages, async () => {
  await nextTick()
  scrollToBottom()
})

async function loadHistoryMessages() {
  try {
    const response = await get('/message/group')
    if (response.code === 200) {
      groupMessages.value = response.data
    }
  } catch (error) {
    console.error('加载历史消息失败:', error)
  }
}

function connectWebSocket() {
  wsClient.onMessage = handleMessage
  wsClient.onClose = handleDisconnect
  wsClient.connect(props.user.id)
}

function handleMessage(message) {
  switch (message.type) {
    case 'group':
      groupMessages.value.push(message)
      break
    case 'private':
      if (!privateChats.value[message.fromUserId]) {
        privateChats.value[message.fromUserId] = []
      }
      privateChats.value[message.fromUserId].push(message)
      
      if (!privateChats.value[message.toUserId]) {
        privateChats.value[message.toUserId] = []
      }
      privateChats.value[message.toUserId].push(message)
      
      if (selectedUser.value && 
          (selectedUser.value.id === message.fromUserId || 
           selectedUser.value.id === message.toUserId)) {
      }
      break
    case 'online_list':
      try {
        onlineUsers.value = JSON.parse(message.content).filter(u => u.id !== props.user.id)
      } catch (e) {
        console.error('解析在线用户列表失败:', e)
      }
      break
  }
}

function handleDisconnect() {
  console.log('WebSocket连接断开')
}

function startPrivateChat(user) {
  selectedUser.value = user
  
  if (!privateChats.value[user.id]) {
    loadPrivateHistory(user.id)
  }
}

async function loadPrivateHistory(targetUserId) {
  try {
    const response = await get(`/message/private/${props.user.id}`, { targetUserId })
    if (response.code === 200) {
      privateChats.value[targetUserId] = response.data
    }
  } catch (error) {
    console.error('加载私聊历史失败:', error)
  }
}

function sendMessage() {
  const content = inputMessage.value.trim()
  if (!content) return
  
  if (selectedUser.value) {
    wsClient.sendPrivateMessage(props.user.id, selectedUser.value.id, content)
  } else {
    wsClient.sendGroupMessage(props.user.id, content)
  }
  
  inputMessage.value = ''
}

function handleLogout() {
  wsClient.logout(props.user.id)
  emit('logout')
}

function scrollToBottom() {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

function getAvatarName(msg) {
  return msg.fromNickname ? msg.fromNickname.charAt(0) : '?'
}

function formatTime(timeStr) {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}
</script>
