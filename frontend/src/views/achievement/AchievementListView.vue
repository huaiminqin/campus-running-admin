<template>
  <div class="achievement-list">
    <a-card title="学生跑步成绩统计">
      <template #extra>
        <a-space>
          <a-select v-model="semesterId" placeholder="选择学期" style="width:200px" @change="loadData">
            <a-option v-for="s in semesters" :key="s.id" :value="s.id">{{ s.name }}</a-option>
          </a-select>
          <a-select v-model="collegeId" placeholder="全部学院" allow-clear style="width:150px" @change="loadData">
            <a-option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</a-option>
          </a-select>
          <a-button type="primary" @click="exportData">导出Excel</a-button>
        </a-space>
      </template>

      <a-row :gutter="16" class="stats-row">
        <a-col :span="6"><a-statistic title="总人数" :value="stats.total" /></a-col>
        <a-col :span="6"><a-statistic title="已达标" :value="stats.passed" :value-style="{ color: '#00b42a' }" /></a-col>
        <a-col :span="6"><a-statistic title="未达标" :value="stats.notPassed" :value-style="{ color: '#f53f3f' }" /></a-col>
        <a-col :span="6">
          <div class="arco-statistic">
            <div class="arco-statistic-title">达标率</div>
            <div class="arco-statistic-value">{{ stats.passRate }}%</div>
          </div>
        </a-col>
      </a-row>

      <a-table :data="achievements" :loading="loading" :pagination="{ pageSize: 15 }">
        <template #columns>
          <a-table-column title="学号" data-index="studentId" />
          <a-table-column title="姓名" data-index="studentName" />
          <a-table-column title="学院" data-index="collegeName" />
          <a-table-column title="专业" data-index="majorName" />
          <a-table-column title="班级" data-index="className" />
          <a-table-column title="任务" data-index="taskName" />
          <a-table-column title="完成/要求">
            <template #cell="{ record }">
              <span :style="{ color: record.completedTimes >= record.requiredTimes ? '#00b42a' : '#f53f3f' }">
                {{ record.completedTimes }} / {{ record.requiredTimes }}
              </span>
            </template>
          </a-table-column>
          <a-table-column title="总距离(km)">
            <template #cell="{ record }">{{ record.totalDistance?.toFixed(1) }}</template>
          </a-table-column>
          <a-table-column title="达标">
            <template #cell="{ record }">
              <a-tag :color="record.isPassed ? 'green' : 'red'">{{ record.isPassed ? '是' : '否' }}</a-tag>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import request from '@/api/request'

const loading = ref(false)
const achievements = ref([])
const semesters = ref([])
const colleges = ref([])
const semesterId = ref<number | null>(null)
const collegeId = ref<number | null>(null)

const stats = computed(() => {
  const total = achievements.value.length
  const passed = achievements.value.filter((a: any) => a.isPassed).length
  return {
    total,
    passed,
    notPassed: total - passed,
    passRate: total > 0 ? ((passed / total) * 100).toFixed(1) : '0'
  }
})

async function loadData() {
  if (!semesterId.value) return
  loading.value = true
  let url = `/achievements?semesterId=${semesterId.value}`
  if (collegeId.value) url += `&collegeId=${collegeId.value}`
  const res = await request.get(url)
  if (res.code === 200) achievements.value = res.data
  loading.value = false
}

async function loadOptions() {
  const [semesterRes, collegeRes] = await Promise.all([
    request.get('/semesters'),
    request.get('/colleges')
  ])
  if (semesterRes.code === 200) {
    semesters.value = semesterRes.data
    const current = semesterRes.data.find((s: any) => s.isCurrent)
    if (current) { semesterId.value = current.id; loadData() }
  }
  if (collegeRes.code === 200) colleges.value = collegeRes.data
}

async function exportData() {
  const token = localStorage.getItem('token')
  let url = `/api/achievements/export?semesterId=${semesterId.value}`
  if (collegeId.value) url += `&collegeId=${collegeId.value}`
  
  // 使用当前页面的协议和主机，避免混合内容警告
  const baseURL = import.meta.env.PROD ? `${window.location.protocol}//${window.location.hostname}:8080` : ''
  
  try {
    const response = await fetch(baseURL + url, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    if (response.ok) {
      const blob = await response.blob()
      const downloadUrl = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = downloadUrl
      a.download = 'achievements.xlsx'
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

onMounted(loadOptions)
</script>

<style scoped>
.stats-row { margin-bottom: 16px; padding: 16px; background: #f7f8fa; border-radius: 4px; }
</style>
