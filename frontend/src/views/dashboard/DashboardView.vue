<template>
  <div class="dashboard">
    <a-row :gutter="16" class="stat-cards">
      <a-col :span="6">
        <a-card class="stat-card">
          <a-statistic title="用户总数" :value="overview.userCount" />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="stat-card">
          <a-statistic title="跑步记录" :value="overview.recordCount" />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="stat-card">
          <a-statistic title="问卷提交" :value="overview.surveyCount" />
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card class="stat-card">
          <a-statistic title="总里程(km)" :value="overview.totalDistance" :precision="2" />
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" class="charts">
      <a-col :span="14">
        <a-card title="近7天跑步趋势">
          <div ref="trendChartRef" style="height: 300px"></div>
        </a-card>
      </a-col>
      <a-col :span="10">
        <a-card title="用户活跃度分布">
          <div ref="activityChartRef" style="height: 300px"></div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" class="recent">
      <a-col :span="12">
        <a-card title="最近注册用户">
          <a-table :data="recent.recentUsers" :pagination="false" size="small">
            <template #columns>
              <a-table-column title="用户名" data-index="username" />
              <a-table-column title="昵称" data-index="nickname" />
              <a-table-column title="注册时间" data-index="createdAt" />
            </template>
          </a-table>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="最近跑步记录">
          <a-table :data="recent.recentRecords" :pagination="false" size="small">
            <template #columns>
              <a-table-column title="距离(km)" data-index="distance" />
              <a-table-column title="时长(分)" :render="({ record }) => Math.round(record.duration / 60)" />
              <a-table-column title="日期" data-index="date" />
            </template>
          </a-table>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>


<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import { dashboardApi } from '@/api/dashboard'

const trendChartRef = ref<HTMLElement>()
const activityChartRef = ref<HTMLElement>()

const overview = reactive({
  userCount: 0,
  recordCount: 0,
  surveyCount: 0,
  totalDistance: 0
})

const recent = reactive({
  recentUsers: [],
  recentRecords: []
})

onMounted(async () => {
  const [overviewRes, trendRes, recentRes] = await Promise.all([
    dashboardApi.getOverview(),
    dashboardApi.getTrend(),
    dashboardApi.getRecent()
  ])

  if (overviewRes.code === 200) {
    Object.assign(overview, overviewRes.data)
  }

  if (recentRes.code === 200) {
    recent.recentUsers = recentRes.data.recentUsers || []
    recent.recentRecords = recentRes.data.recentRecords || []
  }

  if (trendRes.code === 200 && trendChartRef.value) {
    const trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      xAxis: { type: 'category', data: trendRes.data.dates },
      yAxis: { type: 'value' },
      series: [{ data: trendRes.data.recordCounts, type: 'line', smooth: true, areaStyle: {} }],
      color: ['#165DFF']
    })
  }

  if (trendRes.code === 200 && activityChartRef.value) {
    const activityChart = echarts.init(activityChartRef.value)
    const dist = trendRes.data.userActivityDistribution || {}
    activityChart.setOption({
      xAxis: { type: 'category', data: Object.keys(dist) },
      yAxis: { type: 'value' },
      series: [{ data: Object.values(dist), type: 'bar' }],
      color: ['#165DFF']
    })
  }
})
</script>

<style scoped>
.dashboard { display: flex; flex-direction: column; gap: 16px; }
.stat-card { text-align: center; }
</style>
