<template>
  <div class="announcement-list">
    <a-card title="公告管理">
      <template #extra>
        <a-button type="primary" @click="showModal = true">发布公告</a-button>
      </template>
      <a-table :data="announcements" :loading="loading">
        <template #columns>
          <a-table-column title="ID" data-index="id" :width="60" />
          <a-table-column title="标题" data-index="title" />
          <a-table-column title="类型">
            <template #cell="{ record }">
              <a-tag :color="typeColors[record.type]">{{ typeLabels[record.type] }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="置顶">
            <template #cell="{ record }">
              <a-tag :color="record.isTop ? 'orange' : 'gray'">{{ record.isTop ? '是' : '否' }}</a-tag>
            </template>
          </a-table-column>
          <a-table-column title="发布时间" data-index="publishTime" />
          <a-table-column title="发布人" data-index="creatorName" />
          <a-table-column title="操作" :width="180">
            <template #cell="{ record }">
              <a-space>
                <a-button type="text" size="small" @click="toggleTop(record.id)">{{ record.isTop ? '取消置顶' : '置顶' }}</a-button>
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

    <a-modal v-model:visible="showModal" :title="form.id ? '编辑公告' : '发布公告'" @ok="save" width="600px">
      <a-form :model="form" layout="vertical">
        <a-form-item label="标题" required><a-input v-model="form.title" /></a-form-item>
        <a-form-item label="类型">
          <a-select v-model="form.type">
            <a-option value="notice">通知</a-option>
            <a-option value="update">更新</a-option>
            <a-option value="activity">活动</a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="内容" required><a-textarea v-model="form.content" :auto-size="{ minRows: 5 }" /></a-form-item>
        <a-form-item label="置顶"><a-switch v-model="form.isTop" :checked-value="1" :unchecked-value="0" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import request from '@/api/request'

const loading = ref(false)
const announcements = ref([])
const showModal = ref(false)
const form = reactive({ id: null, title: '', content: '', type: 'notice', isTop: 0, isPublished: 1 })

const typeLabels: Record<string, string> = { notice: '通知', update: '更新', activity: '活动' }
const typeColors: Record<string, string> = { notice: 'blue', update: 'green', activity: 'orange' }

async function loadData() {
  loading.value = true
  const res = await request.get('/announcements')
  if (res.code === 200) announcements.value = res.data
  loading.value = false
}

function edit(record: any) { Object.assign(form, record); showModal.value = true }

async function save() {
  const method = form.id ? 'put' : 'post'
  const url = form.id ? `/announcements/${form.id}` : '/announcements'
  const res = await request[method](url, form)
  if (res.code === 200) {
    Message.success('保存成功'); showModal.value = false
    Object.assign(form, { id: null, title: '', content: '', type: 'notice', isTop: 0, isPublished: 1 })
    loadData()
  }
}

async function toggleTop(id: number) {
  const res = await request.put(`/announcements/${id}/top`)
  if (res.code === 200) { Message.success('操作成功'); loadData() }
}

async function remove(id: number) {
  const res = await request.delete(`/announcements/${id}`)
  if (res.code === 200) { Message.success('删除成功'); loadData() }
}

onMounted(loadData)
</script>
