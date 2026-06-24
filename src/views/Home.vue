<template>
  <div class="home-container">
    <div class="hero-section">
      <h1>探索少数民族文化资源</h1>
      <p>基于 AI 的智能检索平台，为您提供便捷的文化资源发现之旅</p>
      <div class="search-box">
        <el-input
          v-model="keyword"
          placeholder="输入关键词搜索..."
          size="large"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
    </div>
    
    <div class="features-section">
      <el-row :gutter="20">
        <el-col :span="6" v-for="feature in features" :key="feature.title">
          <el-card shadow="hover" class="feature-card">
            <el-icon :size="40" :color="feature.color">
              <component :is="feature.icon" />
            </el-icon>
            <h3>{{ feature.title }}</h3>
            <p>{{ feature.desc }}</p>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <div class="stats-section">
      <el-row :gutter="40">
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-number">{{ stats.resources }}</span>
            <span class="stat-label">文化资源</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-number">{{ stats.ethnicGroups }}</span>
            <span class="stat-label">涉及民族</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-number">{{ stats.questions }}</span>
            <span class="stat-label">智能问答</span>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <span class="stat-number">{{ stats.licenses }}</span>
            <span class="stat-label">许可类型</span>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Document, ChatDotRound, Connection, Star } from '@element-plus/icons-vue'

const router = useRouter()
const keyword = ref('')

const features = [
  { icon: Document, title: '资源浏览', desc: '分类浏览丰富的少数民族文化资源', color: '#409EFF' },
  { icon: Search, title: '智能检索', desc: '基于全文索引的快速精准检索', color: '#67C23A' },
  { icon: ChatDotRound, title: 'AI 问答', desc: '基于 RAG 的智能问答服务', color: '#E6A23C' },
  { icon: Connection, title: '版权合规', desc: '来源可追溯，版权信息透明', color: '#F56C6C' }
]

const stats = reactive({
  resources: '1,000+',
  ethnicGroups: '50+',
  questions: '5,000+',
  licenses: '5种'
})

const handleSearch = () => {
  router.push({ path: '/search', query: { keyword: keyword.value } })
}
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
}

.hero-section {
  text-align: center;
  padding: 60px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: #fff;
  margin-bottom: 40px;
}

.hero-section h1 {
  font-size: 36px;
  margin-bottom: 16px;
}

.hero-section p {
  font-size: 18px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.search-box {
  max-width: 600px;
  margin: 0 auto;
}

.search-box .el-input {
  --el-input-bg-color: rgba(255, 255, 255, 0.95);
}

.features-section {
  margin-bottom: 40px;
}

.feature-card {
  text-align: center;
  padding: 20px;
  height: 100%;
  transition: transform 0.3s;
}

.feature-card:hover {
  transform: translateY(-5px);
}

.feature-card h3 {
  margin: 16px 0 8px;
  color: #333;
}

.feature-card p {
  color: #666;
  font-size: 14px;
}

.stats-section {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  text-align: center;
}

.stat-item {
  display: flex;
  flex-direction: column;
}

.stat-number {
  font-size: 36px;
  font-weight: bold;
  color: #1a5276;
}

.stat-label {
  font-size: 16px;
  color: #666;
  margin-top: 8px;
}
</style>
