<template>
  <div class="user-import">
    <a-card title="批量导入学生">
      <a-space direction="vertical" fill>
        <a-alert type="info">
          请下载模板文件，按格式填写学生信息后上传。支持 .xlsx 格式文件。
        </a-alert>
        
        <a-space>
          <a-button type="outline" @click="downloadTemplate">
            <template #icon><icon-download /></template>
            下载导入模板
          </a-button>
        </a-space>
        
        <a-upload
          :action="uploadUrl"
          :headers="uploadHeaders"
          accept=".xlsx,.xls"
          @success="handleUploadSuccess"
          @error="handleUploadError"
        >
          <template #upload-button>
            <a-button type="primary">
              <template #icon><icon-upload /></template>
              选择文件上传
            </a-button>
          </template>
        </a-upload>
        
        <a-card v-if="importResult" title="导入结果">
          <a-space direction="vertical" fill>
            <a-statistic title="成功导入" :value="importResult.successCount" :value-style="{ color: '#00b42a' }" />
            <a-statistic title="导入失败" :value="importResult.failCount" :value-style="{ color: '#f53f3f' }" />
            <a-list v-if="importResult.errors?.length" :data="importResult.errors" size="small">
              <template #item="{ item }">
                <a-list-item>
                  <a-typography-text type="danger">{{ item }}</a-typography-text>
                </a-list-item>
              </template>
            </a-list>
          </a-space>
        </a-card>
      </a-space>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Message } from '@arco-design/web-vue'
import { IconDownload, IconUpload } from '@arco-design/web-vue/es/icon'

const importResult = ref<{ successCount: number; failCount: number; errors: string[] } | null>(null)

// 生产环境使用完整URL
const baseUrl = import.meta.env.PROD ? 'http://113.44.92.166:8080/api' : '/api'
const uploadUrl = `${baseUrl}/users/import`
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

function downloadTemplate() {
  // 使用fetch下载，带上token
  const token = localStorage.getItem('token')
  fetch(`${baseUrl}/users/import/template`, {
    headers: { Authorization: `Bearer ${token}` }
  })
    .then(res => res.blob())
    .then(blob => {
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = '学生导入模板.xlsx'
      a.click()
      window.URL.revokeObjectURL(url)
    })
    .catch(() => Message.error('下载失败'))
}

function handleUploadSuccess(response: any) {
  if (response.response?.code === 200) {
    importResult.value = response.response.data
    Message.success('导入完成')
  } else {
    Message.error(response.response?.message || '导入失败')
  }
}

function handleUploadError() {
  Message.error('上传失败')
}
</script>
