<template>
  <div class="semester-list">
    <a-card title="学期管理">
      <template #extra>
        <a-button type="primary" @click="showModal = true">添加学期</a-button>
      </template>
      <a-table :data="semesters" :loading="loading">
        <template #columns>
          <a-table-column title="ID" data-index="id" :width="80" />
          <a-table-column title="学期名称" data-index="name" />
          <a-table-column title="开始日期" data-index="startDate" />
          <a-table-column title="结束日期" data-index="endDate" />
          <a-table-column title="当前学期">
            <template #cell="{ record }">
              <a-tag :color="record.isCurrent ? 'green' : 'gray'">{{ record.isCurrent ? '是' : '否' }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="操作" :width="200">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" size="small" @click="setCurrent(record.id)" :disabled="record.isCurrent">设为当前</a-button>
                <a-button type="text" size="small" @click="edit(record)">编辑</a-button>
                <a-popconfirm content="确定删除？" @ok="remove(record.id)">
                  <a-button type="text" status="danger" size="small">删除</a-button>
                </a-popconfirm>
              </a-space>
            </template>
          </a-table-column>
        </template>
      </a-table>
    </a-card>

    <a-modal v-model:visible="showModal" :title="form.id ? '编辑学期' : '添加学期'" @ok="save">
      <a-form :model="form" layout="vertical">
        <a-form-item label="学期名称" required><a-input v-model="form.name" placeholder="如：2024-2025学年第一学期" /></a-form-item>
        <a-form-item label="开始日期" required><a-date-picker v-model="form.startDate" style="width:100%" /></a-form-item>
        <a-form-item label="结束日期" required><a-date-picker v-model="form.endDate" style="width:100%" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import request from '@/api/request'

const loading = ref(false)
const semesters = ref([])
const showModal = ref(false)
const form = reactive({ id: null, name: '', startDate: '', endDate: '' })

async function loadData() {
  loading.value = true
  const res = await request.get('/semesters')
  if (res.code === 200) semesters.value = res.data
  loading.value = false
}

function edit(record: any) {
  Object.assign(form, record)
  showModal.value = true
}

async function save() {
  const method = form.id ? 'put' : 'post'
  const url = form.id ? `/semesters/${form.id}` : '/semesters'
  const res = await request[method](url, form)
  if (res.code === 200) {
    Message.success('保存成功')
    showModal.value = false
    Object.assign(form, { id: null, name: '', startDate: '', endDate: '' })
    loadData()
  }
}

async function setCurrent(id: number) {
  const res = await request.put(`/semesters/${id}/setCurrent`)
  if (res.code === 200) { Message.success('设置成功'); loadData() }
}

async function remove(id: number) {
  const res = await request.delete(`/semesters/${id}`)
  if (res.code === 200) { Message.success('删除成功'); loadData() }
}

onMounted(loadData)
</script>
