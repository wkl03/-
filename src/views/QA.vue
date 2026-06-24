<template>
  <div class="qa-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>智能问答</span>
          <el-tag type="info">基于 RAG 的文化资源问答</el-tag>
        </div>
      </template>
      
      <div class="chat-container" ref="chatContainer">
        <div v-if="messages.length === 0" class="welcome">
          <el-empty description="欢迎提问关于少数民族文化的问题" />
          <div class="example-questions">
            <p>示例问题：</p>
            <el-tag v-for="q in exampleQuestions" :key="q" class="example-tag" @click="inputQuestion(q)">
              {{ q }}
            </el-tag>
          </div>
        </div>
        
        <div v-for="(msg, index) in messages" :key="index" :class="['message', msg.role]">
          <div class="message-avatar">
            <el-icon v-if="msg.role === 'user'" :size="24"><User /></el-icon>
            <el-icon v-else :size="24"><ChatDotRound /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-text">{{ msg.content }}</div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>
      </div>
      
      <div class="input-area">
        <el-input
          v-model="question"
          placeholder="输入您的问题..."
          :disabled="loading"
          @keyup.enter="sendQuestion"
        >
          <template #append>
            <el-button :icon="Promotion" @click="sendQuestion" :loading="loading">发送</el-button>
          </template>
        </el-input>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { User, ChatDotRound, Promotion } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

interface Message {
  role: 'user' | 'assistant'
  content: string
  time: string
  citations?: any[]
}

const question = ref('')
const loading = ref(false)
const messages = ref<Message[]>([])
const chatContainer = ref<HTMLElement>()

const exampleQuestions = [
  '藏族有哪些传统节日？',
  '苗族银饰的制作工艺是什么？',
  '蒙古族的长调有什么特点？'
]

const getTime = () => {
  return new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  })
}

const inputQuestion = (q: string) => {
  question.value = q
}

const sendQuestion = async () => {
  if (!question.value.trim()) return
  if (loading.value) return
  
  const q = question.value.trim()
  question.value = ''
  
  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: q,
    time: getTime()
  })
  scrollToBottom()
  
  loading.value = true
  
  try {
    // TODO: 调用后端问答接口
    // const res = await qaApi.ask({ question: q })
    
    // 模拟 AI 回复
    await new Promise(resolve => setTimeout(resolve, 1000))
    messages.value.push({
      role: 'assistant',
      content: `【AI 回复占位】您的问题 "${q}" 已收到。\n\n智能问答功能正在开发中，RAG 链路完成后将提供基于文化资源库的智能回答。\n\n系统将：\n1. 从资源库检索相关片段\n2. 组装 Prompt 调用 AI\n3. 进行事实核验\n4. 附加引用与版权声明`,
      time: getTime()
    })
    scrollToBottom()
  } catch (error) {
    ElMessage.error('问答服务暂时不可用')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.qa-container {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-container {
  height: 500px;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.welcome {
  text-align: center;
}

.example-questions {
  margin-top: 20px;
}

.example-questions p {
  color: #666;
  margin-bottom: 12px;
}

.example-tag {
  margin: 4px;
  cursor: pointer;
}

.message {
  display: flex;
  margin-bottom: 16px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: #409eff;
  color: #fff;
}

.message.assistant .message-avatar {
  background: #67c23a;
  color: #fff;
}

.message-content {
  max-width: 70%;
  margin: 0 12px;
}

.message.user .message-content {
  text-align: right;
}

.message-text {
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.message.user .message-text {
  background: #409eff;
  color: #fff;
}

.message.assistant .message-text {
  background: #fff;
  color: #333;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.input-area {
  display: flex;
  gap: 12px;
}
</style>
