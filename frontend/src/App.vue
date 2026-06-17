<template>
  <LoginPage v-if="!currentUser" @login="handleLogin" />
  <ChatRoomPage 
    v-else 
    :user="currentUser" 
    @logout="handleLogout" 
  />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import LoginPage from './components/LoginPage.vue'
import ChatRoomPage from './components/ChatRoomPage.vue'

const currentUser = ref(null)

onMounted(() => {
  const savedUser = localStorage.getItem('chat_user')
  if (savedUser) {
    try {
      currentUser.value = JSON.parse(savedUser)
    } catch (e) {
      localStorage.removeItem('chat_user')
    }
  }
})

function handleLogin(user) {
  currentUser.value = user
  localStorage.setItem('chat_user', JSON.stringify(user))
}

function handleLogout() {
  currentUser.value = null
  localStorage.removeItem('chat_user')
}
</script>
