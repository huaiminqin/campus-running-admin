<template>
  <div class="task-list">
    <a-card title="跑步任务管理">
      <template #extra>
        <a-button type="primary" @click="showModal = true">添加任务</a-button>
      </template>
      <a-table :data="tasks" :loading="loading">
        <template #columns>
          <a-table-column title="ID" data-index="id" :width="60" />
          <a-table-column title="任务名称" data-index="name" />
          <a-table-column title="学期" data-index="semesterName" />
          <a-table-column title="距离要求(km)">
            <template #cell="{ record }">{{ record.minDistance }} - {{ record.maxDistance }}</template>
          </a-table-column>
          <a-table-column title="配速要求(min/km)">
            <template #cell="{ record }">{{ record.minPace }} - {{ record.maxPace }}</template>
          </a-table-column>
          <a-table-column title="要求次数" data-index="requiredTimes" />
          <a-table-column title="时间段">
            <template #cell="{ record }">{{ record.startTime }} - {{ record.endTime }}</template>
          </a-table-column>
          <a-table-column title="操作" :width="120">
            <template #cell="{ record }">
              <a-space>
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

    <a-modal v-model:visible="showModal" :title="form.id ? '编辑任务' : '添加任务'" @ok="save" width="600px">
      <a-form :model="form" layout="vertical">
        <a-form-item label="任务名称" required><a-input v-model="form.name" /></a-form-item>
        <a-form-item label="所属学期" required>
          <a-select v-model="form.semesterId">
            <a-option v-for="s in semesters" :key="s.id" :value="s.id">{{ s.name }}</a-option>
          </a-select>
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12"><a-form-item label="最小距离(km)"><a-input-number v-model="form.minDistance" :min="0" :precision="1" /></a-form-item></a-col>
          <a-col :span="12"><a-form-item label="最大距离(km)"><a-input-number v-model="form.maxDistance" :min="0" :precision="1" /></a-form-item></a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12"><a-form-item label="最小配速(min/km)"><a-input-number v-model="form.minPace" :min="0" :precision="1" /></a-form-item></a-col>
          <a-col :span="12"><a-form-item label="最大配速(min/km)"><a-input-number v-model="form.maxPace" :min="0" :precision="1" /></a-form-item></a-col>
        </a-row>
        <a-form-item label="要求完成次数"><a-input-number v-model="form.requiredTimes" :min="1" /></a-form-item>
        <a-row :gutter="16">
          <a-col :span="12"><a-form-item label="开始时间"><a-time-picker v-model="form.startTime" format="HH:mm:ss" /></a-form-item></a-col>
          <a-col :span="12"><a-form-item label="结束时间"><a-time-picker v-model="form.endTime" format="HH:mm:ss" /></a-form-item></a-col>
        </a-row>
        <a-form-item label="描述"><a-textarea v-model="form.description" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import request from '@/api/request'

const loading = ref(false)
const tasks = ref([])
const semesters = ref([])
const showModal = ref(false)
const form = reactive({ id: null, name: '', semesterId: null, minDistance: 2.0, maxDistance: 5.0, minPace: 4.0, maxPace: 9.0, requiredTimes: 30, startTime: '06:00:00', endTime: '22:00:00', description: '' })

async function loadData() {
  loading.value = true
  const [taskRes, semesterRes] = await Promise.all([request.get('/tasks'), request.get('/semesters')])
  if (taskRes.code === 200) tasks.value = taskRes.data
  if (semesterRes.code === 200) semesters.value = semesterRes.data
  loading.value = false
}

function edit(record: any) { Object.assign(form, record); showModal.value = true }

async function save() {
  const method = form.id ? 'put' : 'post'
  const url = form.id ? `/tasks/${form.id}` : '/tasks'
  const res = await request[method](url, form)
  if (res.code === 200) {
    Message.success('保存成功'); showModal.value = false
    Object.assign(form, { id: null, name: '', semesterId: null, minDistance: 2.0, maxDistance: 5.0, minPace: 4.0, maxPace: 9.0, requiredTimes: 30, startTime: '06:00:00', endTime: '22:00:00', description: '' })
    loadData()
  }
}

async function remove(id: number) {
  const res = await request.delete(`/tasks/${id}`)
  if (res.code === 200) { Message.success('删除成功'); loadData() }
}

onMounted(loadData)
</script>
