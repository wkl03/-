<template>
  <div class="detail-container" v-loading="loading">
    <el-card v-if="resource">
      <template #header>
        <div class="card-header">
          <h2>{{ resource.title }}</h2>
          <el-tag type="success">{{ resource.reviewedStatus === 'APPROVED' ? '已审核' : '待审核' }}</el-tag>
        </div>
      </template>
      
      <div class="resource-meta">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="所属民族">{{ resource.ethnicGroup }}</el-descriptions-item>
          <el-descriptions-item label="一级分类">{{ resource.categoryL1 }}</el-descriptions-item>
          <el-descriptions-item label="二级分类">{{ resource.categoryL2 || '-' }}</el-descriptions-item>
          <el-descriptions-item label="内容类型">{{ typeMap[resource.contentType] }}</el-descriptions-item>
          <el-descriptions-item label="来源名称">{{ resource.sourceName }}</el-descriptions-item>
          <el-descriptions-item label="许可证">{{ resource.license }}</el-descriptions-item>
        </el-descriptions>
      </div>
      
      <div class="resource-content" v-if="resource.content">
        <h3>正文内容</h3>
        <div class="content-text">{{ resource.content }}</div>
      </div>
      
      <div class="resource-summary" v-if="resource.summary || userStore.isLoggedIn">
        <h3>内容摘要</h3>
        <div v-if="resource.summary" class="summary-text">{{ resource.summary }}</div>
        <el-button v-else type="primary" @click="generateSummary" :loading="summaryLoading">
          生成摘要
        </el-button>
      </div>
      
      <div class="resource-source">
        <h3>来源与版权</h3>
        <p><strong>来源：</strong>{{ resource.sourceName }}</p>
        <p><strong>来源链接：</strong><a :href="resource.sourceUrl" target="_blank">{{ resource.sourceUrl || '-' }}</a></p>
        <p><strong>许可证：</strong>{{ resource.license }}</p>
        <p><strong>版权说明：</strong>{{ resource.copyrightNote || '无' }}</p>
        <el-alert type="warning" :closable="false" style="margin-top: 12px;">
          本回答基于公开资料生成，引用片段版权见各资源条目，二次使用请遵循原始许可。
        </el-alert>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { resourceApi, type Resource } from '@/api/resource'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const summaryLoading = ref(false)
const resource = ref<Resource | null>(null)

const typeMap: Record<string, string> = {
  TEXT: '文本',
  IMAGE: '图片',
  AUDIO: '音频',
  VIDEO: '视频'
}

const loadDetail = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    resource.value = await resourceApi.getById(id)
  } catch (error) {
    ElMessage.error('加载失败')
    router.back()
  } finally {
    loading.value = false
  }
}

const generateSummary = async () => {
  if (!resource.value) return
  summaryLoading.value = true
  try {
    const res = await resourceApi.getSummary(resource.value.id)
    resource.value.summary = res.summary
    ElMessage.success('摘要生成成功')
  } catch (error) {
    ElMessage.error('摘要生成失败')
  } finally {
    summaryLoading.value = false
  }
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped>
.detail-container {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  font-size: 20px;
}

.resource-meta {
  margin-bottom: 24px;
}

.resource-content,
.resource-summary,
.resource-source {
  margin-bottom: 24px;
}

.resource-content h3,
.resource-summary h3,
.resource-source h3 {
  font-size: 16px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.content-text,
.summary-text {
  line-height: 1.8;
  color: #333;
  text-indent: 2em;
}

.resource-source p {
  margin: 8px 0;
  color: #666;
}

.resource-source a {
  color: #409eff;
}
</style>
