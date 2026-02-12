<template>
  <div class="survey-stats">
    <a-card title="问卷统计">
      <template #extra>
        <a-button @click="$router.back()">返回</a-button>
      </template>
      <a-statistic title="问卷总数" :value="stats.totalCount" style="margin-bottom: 24px" />
      <a-row :gutter="16">
        <a-col :span="8">
          <a-card title="跑步频率分布">
            <div ref="frequencyChartRef" style="height: 300px"></div>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card title="跑步目的分布">
            <div ref="purposeChartRef" style="height: 300px"></div>
          </a-card>
        </a-col>
        <a-col :span="8">
          <a-card title="满意度分布">
            <div ref="satisfactionChartRef" style="height: 300px"></div>
          </a-card>
        </a-col>
      </a-row>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import { surveyApi } from '@/api/survey'

const frequencyChartRef = ref<HTMLElement>()
const purposeChartRef = ref<HTMLElement>()
const satisfactionChartRef = ref<HTMLElement>()
const stats = reactive({ totalCount: 0 })

onMounted(async () => {
  const res = await surveyApi.getStats()
  if (res.code === 200) {
    stats.totalCount = res.data.totalCount

    if (frequencyChartRef.value) {
      const chart = echarts.init(frequencyChartRef.value)
      const data = Object.entries(res.data.frequencyDistribution || {}).map(([name, value]) => ({ name, value }))
      chart.setOption({ series: [{ type: 'pie', data, radius: '60%' }] })
    }

    if (purposeChartRef.value) {
      const chart = echarts.init(purposeChartRef.value)
      const data = Object.entries(res.data.purposeDistribution || {}).map(([name, value]) => ({ name, value }))
      chart.setOption({ series: [{ type: 'pie', data, radius: '60%' }] })
    }

    if (satisfactionChartRef.value) {
      const chart = echarts.init(satisfactionChartRef.value)
      const dist = res.data.satisfactionDistribution || {}
      chart.setOption({
        xAxis: { type: 'category', data: Object.keys(dist).map(k => k + '星') },
        yAxis: { type: 'value' },
        series: [{ type: 'bar', data: Object.values(dist) }],
        color: ['#165DFF']
      })
    }
  }
})
</script>
