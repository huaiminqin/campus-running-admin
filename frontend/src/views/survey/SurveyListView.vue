<template>
  <div class="survey-list">
    <a-card title="问卷调查管理">
      <template #extra>
        <a-space>
          <a-select v-model="satisfaction" placeholder="满意度筛选" @change="handleSearch" style="width: 150px" allow-clear>
            <a-option :value="1">1星</a-option>
            <a-option :value="2">2星</a-option>
            <a-option :value="3">3星</a-option>
            <a-option :value="4">4星</a-option>
            <a-option :value="5">5星</a-option>
          </a-select>
          <a-button type="primary" @click="handleExport">导出Excel</a-button>
          <a-button @click="$router.push('/surveys/stats')">查看统计</a-button>
        </a-space>
      </template>
      <a-table :data="surveys" :pagination="pagination" @page-change="handlePageChange" :loading="loading">
        <template #columns>
          <a-table-column title="ID" data-index="id" :width="80" />
          <a-table-column title="用户ID" data-index="userId" />
          <a-table-column title="跑步频率" data-index="frequency" />
          <a-table-column title="跑步目的" data-index="purpose" />
          <a-table-column title="满意度" data-index="satisfaction">
            <template #cell="{ record }">
              <a-rate :model-value="record.satisfaction" readonly />
            </template>
          </a-table-column>
          <a-table-column title="提交时间" data-index="createdAt" />
          <a-table-column title="操作" :width="100">
            <template #cell="{ record }">
              <a-button type="text" size="small" @click="viewDetail(record)">详情</a-button>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="showDetail" title="问卷详情" :footer="false">
      <a-descriptions :data="detailInfo" :column="1" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { surveyApi } from '@/api/survey'

const loading = ref(false)
const satisfaction = ref<number>()
const surveys = ref([])
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })
const showDetail = ref(false)
const currentSurvey = ref<any>({})

const detailInfo = computed(() => [
  { label: '用户ID', value: currentSurvey.value.userId },
  { label: '跑步频率', value: currentSurvey.value.frequency },
  { label: '跑步目的', value: currentSurvey.value.purpose },
  { label: '满意度', value: currentSurvey.value.satisfaction + ' 星' },
  { label: '建议', value: currentSurvey.value.suggestion || '无' },
  { label: '提交时间', value: currentSurvey.value.createdAt }
])

async function loadSurveys() {
  loading.value = true
  const params: any = { page: pagination.current, size: pagination.pageSize }
  if (satisfaction.value) { params.minSatisfaction = satisfaction.value; params.maxSatisfaction = satisfaction.value }
  const res = await surveyApi.getList(params)
  if (res.code === 200) { surveys.value = res.data.list; pagination.total = res.data.total }
  loading.value = false
}

function handleSearch() { pagination.current = 1; loadSurveys() }
function handlePageChange(page: number) { pagination.current = page; loadSurveys() }
function viewDetail(record: any) { currentSurvey.value = record; showDetail.value = true }

async function handleExport() {
  const token = localStorage.getItem('token')
  const baseURL = import.meta.env.PROD ? 'http://113.44.92.166:8080' : ''
  
  try {
    const response = await fetch(baseURL + '/api/surveys/export', {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    if (response.ok) {
      const blob = await response.blob()
      const downloadUrl = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = downloadUrl
      a.download = 'surveys.xlsx'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(downloadUrl)
    } else {
      alert('导出失败，请重新登录')
    }
  } catch (e) {
    alert('导出失败: ' + e)
  }
}

onMounted(loadSurveys)
</script>
