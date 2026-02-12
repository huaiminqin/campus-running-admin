<template>
  <div class="record-detail">
    <a-card title="跑步记录详情">
      <template #extra>
        <a-button @click="$router.back()">返回</a-button>
      </template>
      <a-descriptions :data="recordInfo" :column="2" />
      <a-divider />
      <h3>轨迹数据</h3>
      <pre v-if="record.track">{{ record.track }}</pre>
      <a-empty v-else description="暂无轨迹数据" />
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { recordApi } from '@/api/record'

const route = useRoute()
const recordId = Number(route.params.id)
const record = ref<any>({})

const recordInfo = computed(() => [
  { label: 'ID', value: record.value.id },
  { label: '用户ID', value: record.value.userId },
  { label: '日期', value: record.value.date },
  { label: '距离', value: (record.value.distance || 0) + ' km' },
  { label: '时长', value: record.value.duration ? Math.round(record.value.duration / 60) + ' 分钟' : '-' },
  { label: '步数', value: record.value.steps || 0 },
  { label: '卡路里', value: record.value.calories || 0 },
  { label: '配速', value: record.value.pace ? record.value.pace + ' min/km' : '-' }
])

onMounted(async () => {
  const res = await recordApi.getById(recordId)
  if (res.code === 200) record.value = res.data
})
</script>
