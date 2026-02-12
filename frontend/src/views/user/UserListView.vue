<template>
  <div class="user-list">
    <a-card title="用户管理">
      <template #extra>
        <a-input-search v-model="keyword" placeholder="搜索用户名/昵称" @search="handleSearch" style="width: 250px" />
      </template>
      <a-table :data="users" :pagination="pagination" @page-change="handlePageChange" :loading="loading">
        <template #columns>
          <a-table-column title="ID" data-index="id" :width="80" />
          <a-table-column title="用户名" data-index="username" />
          <a-table-column title="昵称" data-index="nickname" />
          <a-table-column title="体重(kg)" data-index="weight" />
          <a-table-column title="注册时间" data-index="createdAt" />
          <a-table-column title="操作" :width="180">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" size="small" @click="viewDetail(record.id)">详情</a-button>
                <a-popconfirm content="确定删除该用户？" @ok="handleDelete(record.id)">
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
import { userApi } from '@/api/user'

const router = useRouter()
const loading = ref(false)
const keyword = ref('')
const users = ref([])
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })

async function loadUsers() {
  loading.value = true
  const res = await userApi.getList({ page: pagination.current, size: pagination.pageSize, keyword: keyword.value })
  if (res.code === 200) {
    users.value = res.data.list
    pagination.total = res.data.total
  }
  loading.value = false
}

function handleSearch() { pagination.current = 1; loadUsers() }
function handlePageChange(page: number) { pagination.current = page; loadUsers() }
function viewDetail(id: number) { router.push(`/users/${id}`) }

async function handleDelete(id: number) {
  const res = await userApi.delete(id)
  if (res.code === 200) { Message.success('删除成功'); loadUsers() }
}

onMounted(loadUsers)
</script>
