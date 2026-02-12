<template>
  <div class="checkpoint-list">
    <a-card title="打卡点管理">
      <template #extra>
        <a-button type="primary" @click="showModal = true">添加打卡点</a-button>
      </template>
      <a-table :data="checkpoints" :loading="loading">
        <template #columns>
          <a-table-column title="ID" data-index="id" :width="60" />
          <a-table-column title="名称" data-index="name" />
          <a-table-column title="纬度" data-index="latitude" />
          <a-table-column title="经度" data-index="longitude" />
          <a-table-column title="半径(m)" data-index="radius" />
          <a-table-column title="描述" data-index="description" />
          <a-table-column title="状态">
            <template #cell="{ record }">
              <a-tag :color="record.isActive ? 'green' : 'gray'">{{ record.isActive ? '启用' : '禁用' }}</a-tag>
            </template>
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

    <a-modal v-model:visible="showModal" :title="form.id ? '编辑打卡点' : '添加打卡点'" @ok="save">
      <a-form :model="form" layout="vertical">
        <a-form-item label="名称" required><a-input v-model="form.name" /></a-form-item>
        <a-row :gutter="16">
          <a-col :span="12"><a-form-item label="纬度" required><a-input-number v-model="form.latitude" :precision="7" /></a-form-item></a-col>
          <a-col :span="12"><a-form-item label="经度" required><a-input-number v-model="form.longitude" :precision="7" /></a-form-item></a-col>
        </a-row>
        <a-form-item label="打卡半径(米)"><a-input-number v-model="form.radius" :min="10" :max="500" /></a-form-item>
        <a-form-item label="描述"><a-textarea v-model="form.description" /></a-form-item>
        <a-form-item label="状态"><a-switch v-model="form.isActive" :checked-value="1" :unchecked-value="0" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import request from '@/api/request'

const loading = ref(false)
const checkpoints = ref([])
const showModal = ref(false)
const form = reactive({ id: null, name: '', latitude: 30.0, longitude: 120.0, radius: 50, description: '', isActive: 1 })

async function loadData() {
  loading.value = true
  const res = await request.get('/checkpoints')
  if (res.code === 200) checkpoints.value = res.data
  loading.value = false
}

function edit(record: any) { Object.assign(form, record); showModal.value = true }

async function save() {
  const method = form.id ? 'put' : 'post'
  const url = form.id ? `/checkpoints/${form.id}` : '/checkpoints'
  const res = await request[method](url, form)
  if (res.code === 200) {
    Message.success('保存成功'); showModal.value = false
    Object.assign(form, { id: null, name: '', latitude: 30.0, longitude: 120.0, radius: 50, description: '', isActive: 1 })
    loadData()
  }
}

async function remove(id: number) {
  const res = await request.delete(`/checkpoints/${id}`)
  if (res.code === 200) { Message.success('删除成功'); loadData() }
}

onMounted(loadData)
</script>
