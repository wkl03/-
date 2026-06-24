<template>
  <div class="resources-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>文化资源列表</span>
        </div>
      </template>
      
      <div class="filters">
        <el-select v-model="queryParams.ethnicGroup" placeholder="选择民族" clearable @change="handleQuery">
          <el-option v-for="g in ethnicGroups" :key="g" :label="g" :value="g" />
        </el-select>
        <el-select v-model="queryParams.categoryL1" placeholder="选择分类" clearable @change="handleQuery">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="queryParams.contentType" placeholder="内容类型" clearable @change="handleQuery">
          <el-option label="文本" value="TEXT" />
          <el-option label="图片" value="IMAGE" />
          <el-option label="音频" value="AUDIO" />
          <el-option label="视频" value="VIDEO" />
        </el-select>
      </div>
      
      <el-table :data="resources" v-loading="loading" stripe>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ethnicGroup" label="民族" width="100" />
        <el-table-column prop="categoryL1" label="分类" width="100" />
        <el-table-column prop="contentType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ typeMap[row.contentType] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sourceName" label="来源" width="150" show-overflow-tooltip />
        <el-table-column prop="license" label="许可" width="100">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.license }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row.id)">查看详情</el-button>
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
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { resourceApi, type Resource } from '@/api/resource'

const router = useRouter()

const loading = ref(false)
const resources = ref<Resource[]>([])
const total = ref(0)

const queryParams = reactive({
  page: 1,
  size: 10,
  ethnicGroup: '',
  categoryL1: '',
  contentType: ''
})

const ethnicGroups = ['藏族', '蒙古族', '维吾尔族', '苗族', '彝族', '壮族', '回族', '满族']
const categories = ['艺术', '技艺', '民俗', '历史', '文献']
const typeMap: Record<string, string> = {
  TEXT: '文本',
  IMAGE: '图片',
  AUDIO: '音频',
  VIDEO: '视频'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await resourceApi.list(queryParams)
    resources.value = res.records
    total.value = res.total
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  loadData()
}

const viewDetail = (id: number) => {
  router.push(`/resources/${id}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.resources-container {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.filters {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.filters .el-select {
  width: 160px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
