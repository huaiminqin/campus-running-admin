<template>
  <div class="college-list">
    <a-card title="学院专业管理">
      <template #extra>
        <a-space>
          <a-button type="primary" @click="showCollegeModal = true">添加学院</a-button>
          <a-button @click="showMajorModal = true">添加专业</a-button>
        </a-space>
      </template>
      
      <a-tabs>
        <a-tab-pane key="colleges" title="学院列表">
          <a-table :data="colleges" :loading="loading">
            <template #columns>
              <a-table-column title="ID" data-index="id" :width="80" />
              <a-table-column title="学院名称" data-index="name" />
              <a-table-column title="学院代码" data-index="code" />
              <a-table-column title="描述" data-index="description" />
              <a-table-column title="操作" :width="150">
                <template #cell="{ record }">
                  <a-space>
                    <a-button type="text" size="small" @click="editCollege(record)">编辑</a-button>
                    <a-popconfirm content="确定删除？" @ok="deleteCollege(record.id)">
                      <a-button type="text" status="danger" size="small">删除</a-button>
                    </a-popconfirm>
                  </a-space>
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>
        <a-tab-pane key="majors" title="专业列表">
          <a-table :data="majors" :loading="loading">
            <template #columns>
              <a-table-column title="ID" data-index="id" :width="80" />
              <a-table-column title="专业名称" data-index="name" />
              <a-table-column title="专业代码" data-index="code" />
              <a-table-column title="所属学院" data-index="collegeName" />
              <a-table-column title="描述" data-index="description" />
              <a-table-column title="操作" :width="150">
                <template #cell="{ record }">
                  <a-space>
                    <a-button type="text" size="small" @click="editMajor(record)">编辑</a-button>
                    <a-popconfirm content="确定删除？" @ok="deleteMajor(record.id)">
                      <a-button type="text" status="danger" size="small">删除</a-button>
                    </a-popconfirm>
                  </a-space>
                </template>
              </a-table-column>
            </template>
          </a-table>
        </a-tab-pane>
      </a-tabs>
    </a-card>

    <!-- 学院弹窗 -->
    <a-modal v-model:visible="showCollegeModal" :title="collegeForm.id ? '编辑学院' : '添加学院'" @ok="saveCollege">
      <a-form :model="collegeForm" layout="vertical">
        <a-form-item label="学院名称" required><a-input v-model="collegeForm.name" /></a-form-item>
        <a-form-item label="学院代码" required><a-input v-model="collegeForm.code" /></a-form-item>
        <a-form-item label="描述"><a-textarea v-model="collegeForm.description" /></a-form-item>
      </a-form>
    </a-modal>

    <!-- 专业弹窗 -->
    <a-modal v-model:visible="showMajorModal" :title="majorForm.id ? '编辑专业' : '添加专业'" @ok="saveMajor">
      <a-form :model="majorForm" layout="vertical">
        <a-form-item label="专业名称" required><a-input v-model="majorForm.name" /></a-form-item>
        <a-form-item label="专业代码" required><a-input v-model="majorForm.code" /></a-form-item>
        <a-form-item label="所属学院" required>
          <a-select v-model="majorForm.collegeId">
            <a-option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="描述"><a-textarea v-model="majorForm.description" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import request from '@/api/request'

const loading = ref(false)
const colleges = ref([])
const majors = ref([])
const showCollegeModal = ref(false)
const showMajorModal = ref(false)
const collegeForm = reactive({ id: null, name: '', code: '', description: '' })
const majorForm = reactive({ id: null, name: '', code: '', collegeId: null, description: '' })

async function loadData() {
  loading.value = true
  const [collegeRes, majorRes] = await Promise.all([
    request.get('/colleges'),
    request.get('/majors')
  ])
  if (collegeRes.code === 200) colleges.value = collegeRes.data
  if (majorRes.code === 200) majors.value = majorRes.data
  loading.value = false
}

function editCollege(record: any) {
  Object.assign(collegeForm, record)
  showCollegeModal.value = true
}

async function saveCollege() {
  const method = collegeForm.id ? 'put' : 'post'
  const url = collegeForm.id ? `/colleges/${collegeForm.id}` : '/colleges'
  const res = await request[method](url, collegeForm)
  if (res.code === 200) {
    Message.success('保存成功')
    showCollegeModal.value = false
    Object.assign(collegeForm, { id: null, name: '', code: '', description: '' })
    loadData()
  }
}

async function deleteCollege(id: number) {
  const res = await request.delete(`/colleges/${id}`)
  if (res.code === 200) { Message.success('删除成功'); loadData() }
}

function editMajor(record: any) {
  Object.assign(majorForm, record)
  showMajorModal.value = true
}

async function saveMajor() {
  const method = majorForm.id ? 'put' : 'post'
  const url = majorForm.id ? `/majors/${majorForm.id}` : '/majors'
  const res = await request[method](url, majorForm)
  if (res.code === 200) {
    Message.success('保存成功')
    showMajorModal.value = false
    Object.assign(majorForm, { id: null, name: '', code: '', collegeId: null, description: '' })
    loadData()
  }
}

async function deleteMajor(id: number) {
  const res = await request.delete(`/majors/${id}`)
  if (res.code === 200) { Message.success('删除成功'); loadData() }
}

onMounted(loadData)
</script>
