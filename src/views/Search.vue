<template>
  <div class="search-container">
    <el-card>
      <template #header>
        <div class="search-header">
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
      </template>
      
      <div class="filters">
        <el-select v-model="ethnicGroup" placeholder="选择民族" clearable @change="handleSearch">
          <el-option v-for="g in ethnicGroups" :key="g" :label="g" :value="g" />
        </el-select>
        <el-select v-model="categoryL1" placeholder="选择分类" clearable @change="handleSearch">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <span class="result-count" v-if="keyword">找到 {{ total }} 条结果</span>
      </div>
      
      <div class="search-results" v-loading="loading">
        <div v-if="results.length === 0 && keyword" class="no-results">
          <el-empty description="未找到相关资源" />
        </div>
        
        <div v-for="item in results" :key="item.id" class="result-item" @click="viewDetail(item.id)">
          <h3>{{ item.title }}</h3>
          <div class="result-meta">
            <el-tag size="small">{{ item.ethnicGroup }}</el-tag>
            <el-tag size="small" type="info">{{ item.categoryL1 }}</el-tag>
            <span class="source">{{ item.sourceName }}</span>
            <el-tag size="small">{{ item.license }}</el-tag>
          </div>
          <p class="result-snippet" v-if="item.content">{{ item.content.substring(0, 200) }}...</p>
        </div>
      </div>
      
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { searchApi, type SearchQuery } from '@/api/search'
import { type Resource } from '@/api/resource'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
const ethnicGroup = ref('')
const categoryL1 = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const results = ref<Resource[]>([])

const ethnicGroups = ['藏族', '蒙古族', '维吾尔族', '苗族', '彝族', '壮族', '回族', '满族']
const categories = ['艺术', '技艺', '民俗', '历史', '文献']

const handleSearch = async () => {
  loading.value = true
  try {
    const params: SearchQuery = {
      keyword: keyword.value,
      ethnicGroup: ethnicGroup.value,
      categoryL1: categoryL1.value,
      page: page.value,
      size: size.value
    }
    const res = await searchApi.search(params)
    results.value = res.records
    total.value = res.total
  } catch (error) {
    results.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const viewDetail = (id: number) => {
  router.push(`/resources/${id}`)
}

onMounted(() => {
  if (route.query.keyword) {
    keyword.value = route.query.keyword as string
  }
  handleSearch()
})
</script>

<style scoped>
.search-container {
  max-width: 900px;
  margin: 0 auto;
}

.search-header {
  max-width: 600px;
  margin: 0 auto;
}

.filters {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 20px;
}

.filters .el-select {
  width: 140px;
}

.result-count {
  color: #999;
  font-size: 14px;
}

.no-results {
  padding: 40px 0;
}

.result-item {
  padding: 16px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  transition: background 0.3s;
}

.result-item:hover {
  background: #f5f7fa;
}

.result-item h3 {
  margin: 0 0 8px;
  color: #409eff;
}

.result-meta {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 8px;
}

.result-meta .source {
  color: #666;
  font-size: 14px;
}

.result-snippet {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
