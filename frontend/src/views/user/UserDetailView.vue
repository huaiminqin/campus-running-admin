<template>
  <div class="user-detail">
    <a-card title="用户详情">
      <template #extra>
        <a-button @click="$router.back()">返回</a-button>
      </template>
      <a-descriptions :data="userInfo" :column="2" />
      <a-divider />
      <h3>跑步统计</h3>
      <a-row :gutter="16">
        <a-col :span="6"><a-statistic title="跑步次数" :value="stats.totalRecords" /></a-col>
        <a-col :span="6"><a-statistic title="总距离(km)" :value="stats.totalDistance" :precision="2" /></a-col>
        <a-col :span="6"><a-statistic title="总时长(分)" :value="Math.round(stats.totalDuration / 60)" /></a-col>
        <a-col :span="6"><a-statistic title="总卡路里" :value="stats.totalCalories" /></a-col>
      </a-row>
      <a-divider />
      <a-button type="primary" @click="openEditModal">编辑用户</a-button>
    </a-card>

    <a-modal v-model:visible="showEditModal" title="编辑用户" @ok="handleUpdate" width="500px">
      <a-form :model="editForm" layout="vertical">
        <a-form-item label="昵称"><a-input v-model="editForm.nickname" /></a-form-item>
        <a-form-item label="学院">
          <a-select v-model="editForm.collegeId" placeholder="选择学院" allow-clear @change="onCollegeChange">
            <a-option v-for="c in colleges" :key="c.id" :value="c.id">{{ c.name }}</a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="专业">
          <a-select v-model="editForm.majorId" placeholder="选择专业" allow-clear>
            <a-option v-for="m in filteredMajors" :key="m.id" :value="m.id">{{ m.name }}</a-option>
          </a-select>
        </a-form-item>
        <a-form-item label="年级"><a-input v-model="editForm.grade" placeholder="如: 2021" /></a-form-item>
        <a-form-item label="班级"><a-input v-model="editForm.className" placeholder="如: 计科2101" /></a-form-item>
        <a-form-item label="体重(kg)"><a-input-number v-model="editForm.weight" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { userApi } from '@/api/user'
import request from '@/api/request'

const route = useRoute()
const userId = Number(route.params.id)
const user = ref<any>({})
const stats = reactive({ totalRecords: 0, totalDistance: 0, totalDuration: 0, totalSteps: 0, totalCalories: 0 })
const showEditModal = ref(false)
const editForm = reactive({ nickname: '', weight: 0, collegeId: null as number | null, majorId: null as number | null, grade: '', className: '' })
const colleges = ref<any[]>([])
const majors = ref<any[]>([])

const filteredMajors = computed(() => {
  if (!editForm.collegeId) return majors.value
  return majors.value.filter((m: any) => m.collegeId === editForm.collegeId)
})

const userInfo = computed(() => [
  { label: 'ID', value: user.value.id },
  { label: '学号', value: user.value.studentId },
  { label: '用户名', value: user.value.username },
  { label: '昵称', value: user.value.nickname },
  { label: '学院', value: user.value.collegeName || '未设置' },
  { label: '专业', value: user.value.majorName || '未设置' },
  { label: '年级', value: user.value.grade || '未设置' },
  { label: '班级', value: user.value.className || '未设置' },
  { label: '体重', value: (user.value.weight || 0) + ' kg' },
  { label: '注册时间', value: user.value.createdAt }
])

async function loadOptions() {
  const [collegeRes, majorRes] = await Promise.all([
    request.get('/colleges'),
    request.get('/majors')
  ])
  if (collegeRes.code === 200) colleges.value = collegeRes.data
  if (majorRes.code === 200) majors.value = majorRes.data
}

async function loadUser() {
  const [userRes, statsRes] = await Promise.all([userApi.getById(userId), userApi.getStats(userId)])
  if (userRes.code === 200) { 
    user.value = userRes.data
  }
  if (statsRes.code === 200) Object.assign(stats, statsRes.data)
}

function openEditModal() {
  editForm.nickname = user.value.nickname || ''
  editForm.weight = user.value.weight || 0
  editForm.collegeId = user.value.collegeId || null
  editForm.majorId = user.value.majorId || null
  editForm.grade = user.value.grade || ''
  editForm.className = user.value.className || ''
  showEditModal.value = true
}

function onCollegeChange() {
  editForm.majorId = null
}

async function handleUpdate() {
  const res = await userApi.update(userId, editForm)
  if (res.code === 200) { Message.success('更新成功'); showEditModal.value = false; loadUser() }
}

onMounted(() => {
  loadOptions()
  loadUser()
})
</script>
