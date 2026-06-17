<template>
  <div class="login-container">
    <div class="login-form">
      <h2>{{ isLogin ? '登录' : '注册' }}</h2>
      
      <el-form ref="formRef" :model="formData" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="formData.username" 
            placeholder="请输入用户名"
            :rules="[
              { required: true, message: '用户名不能为空' },
              { min: 3, max: 20, message: '用户名长度在3-20之间' }
            ]"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="formData.password" 
            type="password" 
            placeholder="请输入密码"
            :rules="[
              { required: true, message: '密码不能为空' },
              { min: 6, max: 20, message: '密码长度在6-20之间' }
            ]"
          />
        </el-form-item>
        
        <el-form-item v-if="!isLogin" label="昵称" prop="nickname">
          <el-input 
            v-model="formData.nickname" 
            placeholder="请输入昵称"
            :rules="[
              { required: true, message: '昵称不能为空' },
              { min: 2, max: 20, message: '昵称长度在2-20之间' }
            ]"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleSubmit" 
            style="width: 100%;"
            :loading="loading"
          >
            {{ isLogin ? '登录' : '注册' }}
          </el-button>
        </el-form-item>
        
        <div style="text-align: center; margin-top: 15px;">
          <span>{{ isLogin ? '还没有账号？' : '已有账号？' }}</span>
          <a href="#" @click.prevent="toggleMode" style="color: #3498db; margin-left: 5px;">
            {{ isLogin ? '立即注册' : '立即登录' }}
          </a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { post } from '../utils/request'

const emit = defineEmits(['login'])

const isLogin = ref(true)
const loading = ref(false)
const formRef = ref(null)

const formData = reactive({
  username: '',
  password: '',
  nickname: ''
})

function toggleMode() {
  isLogin.value = !isLogin.value
  formData.username = ''
  formData.password = ''
  formData.nickname = ''
}

async function handleSubmit() {
  if (!formRef.value) return
  
  try {
    const valid = await formRef.value.validate()
    if (!valid) return
    
    loading.value = true
    
    const url = isLogin.value ? '/user/login' : '/user/register'
    const response = await post(url, {
      username: formData.username,
      password: formData.password,
      nickname: formData.nickname
    })
    
    if (response.code === 200) {
      emit('login', response.data)
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>
