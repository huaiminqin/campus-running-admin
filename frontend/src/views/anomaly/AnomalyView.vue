<template>
  <div class="anomaly-view">
    <a-row :gutter="16" class="stats-row">
      <a-col :span="4">
        <a-card class="stat-card">
          <a-statistic title="总记录数" :value="stats.totalRecords" />
        </a-card>
      </a-col>
      <a-col :span="4">
        <a-card class="stat-card">
          <a-statistic title="异常记录" :value="stats.anomalyCount" :value-style="{ color: '#f53f3f' }" />
        </a-card>
      </a-col>
      <a-col :span="4">
        <a-card class="stat-card">
          <a-statistic title="速度异常" :value="stats.speedAnomalies" />
        </a-card>
      </a-col>
      <a-col :span="4">
        <a-card class="stat-card">
          <a-statistic title="配速异常" :value="stats.paceAnomalies" />
        </a-card>
      </a-col>
      <a-col :span="4">
        <a-card class="stat-card">
          <a-statistic title="距离异常" :value="stats.distanceAnomalies" />
        </a-card>
      </a-col>
      <a-col :span="4">
        <a-card class="stat-card">
          <a-statistic title="步数异常" :value="stats.stepsMismatch" />
        </a-card>
      </a-col>
    </a-row>

    <a-card title="异常数据列表" class="list-card">
      <template #extra>
        <a-button type="primary" @click="loadData" :loading="loading">刷新检测</a-button>
      </template>
      <a-table :data="anomalies" :loading="loading" :pagination="{ pageSize: 10 }">
        <template #columns>
          <a-table-column title="记录ID" data-index="record.id" :width="80" />
          <a-table-column title="用户ID" data-index="record.userId" :width="80" />
          <a-table-column title="日期" data-index="record.date" />
          <a-table-column title="距离(km)" data-index="record.distance" />
          <a-table-column title="时长(分)" :render="({ record }) => Math.round((record.record?.duration || 0) / 60)" />
          <a-table-column title="异常类型">
            <template #cell="{ record }">
              <a-tag :color="getAnomalyColor(record.anomalyType)">{{ getAnomalyLabel(record.anomalyType) }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="异常描述" data-index="description" />
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import request from '@/api/request'

const loading = ref(false)
const anomalies = ref([])
const stats = reactive({
  totalRecords: 0,
  anomalyCount: 0,
  speedAnomalies: 0,
  paceAnomalies: 0,
  distanceAnomalies: 0,
  stepsMismatch: 0
})

const anomalyLabels: Record<string, string> = {
  SPEED_TOO_HIGH: '速度过快',
  PACE_TOO_FAST: '配速异常',
  DISTANCE_TOO_LONG: '距离过长',
  DURATION_TOO_LONG: '时长过长',
  STEPS_MISMATCH: '步数异常',
  ZERO_DISTANCE: '零距离'
}

const anomalyColors: Record<string, string> = {
  SPEED_TOO_HIGH: 'red',
  PACE_TOO_FAST: 'orange',
  DISTANCE_TOO_LONG: 'gold',
  DURATION_TOO_LONG: 'blue',
  STEPS_MISMATCH: 'purple',
  ZERO_DISTANCE: 'gray'
}

function getAnomalyLabel(type: string) { return anomalyLabels[type] || type }
function getAnomalyColor(type: string) { return anomalyColors[type] || 'default' }

async function loadData() {
  loading.value = true
  const [listRes, statsRes] = await Promise.all([
    request.get('/anomaly/list'),
    request.get('/anomaly/stats')
  ])
  if (listRes.code === 200) anomalies.value = listRes.data
  if (statsRes.code === 200) Object.assign(stats, statsRes.data)
  loading.value = false
}

onMounted(loadData)
</script>

<style scoped>
.stats-row { margin-bottom: 16px; }
.stat-card { text-align: center; }
</style>
