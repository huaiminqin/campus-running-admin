<template>
  <div class="record-list">
    <a-card title="跑步记录管理">
      <template #extra>
        <a-space>
          <a-range-picker v-model="dateRange" @change="handleSearch" />
          <a-input-number v-model="userId" placeholder="用户ID" @change="handleSearch" style="width: 120px" />
        </a-space>
      </template>
      <a-table :data="records" :pagination="pagination" @page-change="handlePageChange" :loading="loading">
        <template #columns>
          <a-table-column title="ID" data-index="id" :width="80" />
          <a-table-column title="用户ID" data-index="userId" />
          <a-table-column title="日期" data-index="date" />
          <a-table-column title="距离(km)" data-index="distance" />
          <a-table-column title="时长(分)">
            <template #cell="{ record }">
              {{ record.duration ? Math.round(record.duration / 60) : '-' }}
            </template>
          </a-table-column>
          <a-table-column title="步数" data-index="steps" />
          <a-table-column title="卡路里" data-index="calories" />
          <a-table-column title="操作" :width="150">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" size="small" @click="viewDetail(record.id)">详情</a-button>
                <a-popconfirm content="确定删除该记录？" @ok="handleDelete(record.id)">
                  <a-button type="text" status="danger" size="small">删除</a-button>
                </a-popconfirm>
              </a-space>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { recordApi } from '@/api/record'

const router = useRouter()
const loading = ref(false)
const dateRange = ref<string[]>([])
const userId = ref<number>()
const records = ref([])
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })

async function loadRecords() {
  loading.value = true
  const params: any = { page: pagination.current, size: pagination.pageSize }
  if (dateRange.value?.length === 2) { params.startDate = dateRange.value[0]; params.endDate = dateRange.value[1] }
  if (userId.value) params.userId = userId.value
  const res = await recordApi.getList(params)
  if (res.code === 200) { records.value = res.data.list; pagination.total = res.data.total }
  loading.value = false
}

function handleSearch() { pagination.current = 1; loadRecords() }
function handlePageChange(page: number) { pagination.current = page; loadRecords() }
function viewDetail(id: number) { router.push(`/records/${id}`) }
async function handleDelete(id: number) {
  const res = await recordApi.delete(id)
  if (res.code === 200) { Message.success('删除成功'); loadRecords() }
}

onMounted(loadRecords)
</script>
