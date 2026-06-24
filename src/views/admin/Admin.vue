<template>
  <div class="admin-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="资源管理" name="resources">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>资源列表</span>
              <el-button type="primary" :icon="Plus" @click="showResourceDialog = true">新增资源</el-button>
            </div>
          </template>
          
          <el-table :data="resources" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="ethnicGroup" label="民族" width="100" />
            <el-table-column prop="reviewedStatus" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusType[row.reviewedStatus]">{{ statusMap[row.reviewedStatus] }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="160" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="editResource(row)">编辑</el-button>
                <el-button 
                  v-if="row.reviewedStatus === 'PENDING'" 
                  type="success" link size="small" 
                  @click="reviewResource(row.id, 'APPROVED')">通过</el-button>
                <el-button 
                  v-if="row.reviewedStatus === 'PENDING'" 
                  type="danger" link size="small" 
                  @click="reviewResource(row.id, 'REJECTED')">拒绝</el-button>
                <el-button type="danger" link size="small" @click="deleteResource(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination">
            <el-pagination
              v-model:current-page="queryParams.page"
              v-model:page-size="queryParams.size"
              :total="total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @change="loadData"
            />
          </div>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="敏感词管理" name="sensitive">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>敏感词列表</span>
              <el-button type="primary" :icon="Plus">新增敏感词</el-button>
            </div>
          </template>
          <el-alert type="info" :closable="false">
            敏感词管理功能正在开发中。系统将对 AI 输出和用户输入进行敏感词检测。
          </el-alert>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { resourceApi, type Resource } from '@/api/resource'

const activeTab = ref('resources')
const loading = ref(false)
const resources = ref<Resource[]>([])
const total = ref(0)
const showResourceDialog = ref(false)

const queryParams = reactive({
  page: 1,
  size: 10
})

const statusMap: Record<string, string> = {
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已拒绝'
}

const statusType: Record<string, string> = {
  PENDING: 'warning',
  APPROVED: 'success',
  REJECTED: 'danger'
}

const loadData = async () => {
  loading.value = true
  try {
    // 管理员查看所有资源，包括待审核
    // TODO: 添加管理员专用接口
    const res = await resourceApi.list(queryParams)
    resources.value = res.records
    total.value = res.total
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const editResource = (row: Resource) => {
  ElMessage.info('编辑功能开发中')
}

const reviewResource = async (id: number, status: 'APPROVED' | 'REJECTED') => {
  try {
    await resourceApi.review(id, status)
    ElMessage.success('审核成功')
    loadData()
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

const deleteResource = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该资源吗？', '提示', { type: 'warning' })
    await resourceApi.delete(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.admin-container {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
