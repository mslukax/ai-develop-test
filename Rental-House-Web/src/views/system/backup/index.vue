<template>
  <div>
    <div class="page-header"><h4>数据备份与恢复</h4></div>
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="8">
        <el-card shadow="never" class="info-card">
          <template #header><span>备份概览</span></template>
          <div class="info-item"><span class="info-label">数据库</span><span>{{info.dbName}}</span></div>
          <div class="info-item"><span class="info-label">类型</span><span>{{info.dbType}}</span></div>
          <div class="info-item"><span class="info-label">数据大小</span><span>{{info.dataSize}}</span></div>
          <div class="info-item"><span class="info-label">上次备份</span><span>{{info.lastBackup}}</span></div>
          <div class="info-item"><span class="info-label">备份数量</span><span>{{info.backupCount}} 份</span></div>
          <div class="info-item"><span class="info-label">自动备份</span><span><el-tag :type="info.autoBackup?'success':'info'" size="small">{{info.autoBackup?'已启用':'未启用'}}</el-tag></span></div>
          <div class="info-item"><span class="info-label">备份时间</span><span>{{info.backupSchedule}}</span></div>
          <div class="info-item"><span class="info-label">保留天数</span><span>{{info.retentionDays}} 天</span></div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="never" class="info-card">
          <template #header><span>操作</span></template>
          <div style="display:flex;gap:16px;flex-wrap:wrap">
            <el-button type="primary" :icon="FolderChecked" size="large" @click="handleExport" :loading="exporting">立即备份</el-button>
            <el-button :icon="Upload" size="large" @click="importVisible=true">导入备份</el-button>
            <el-button :icon="Setting" size="large" @click="showSettings=true">备份设置</el-button>
          </div>
          <el-alert v-if="exportMsg" :title="exportMsg" type="success" show-icon :closable="true" style="margin-top:16px" />
        </el-card>
      </el-col>
    </el-row>
    <div class="table-card" style="margin-top:16px">
      <div class="table-toolbar"><span style="font-weight:500">备份历史记录</span></div>
      <el-table :data="history" stripe>
        <el-table-column prop="fileName" label="文件名" min-width="300" />
        <el-table-column prop="fileSize" label="大小" width="100" />
        <el-table-column prop="backupTime" label="备份时间" width="170" />
        <el-table-column prop="status" label="状态" width="80"><template #default="{row}"><el-tag size="small" type="success">{{row.status}}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="120" fixed="right"><template #default="{row}"><el-button link type="primary">下载</el-button><el-button link type="danger">删除</el-button></template></el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showSettings" title="备份设置" width="450px">
      <el-form label-width="100px">
        <el-form-item label="自动备份"><el-switch v-model="autoBackup" /></el-form-item>
        <el-form-item label="备份时间"><el-time-select v-model="backupTime" start="00:00" step="01:00" end="23:00" /></el-form-item>
        <el-form-item label="保留天数"><el-input-number v-model="retentionDays" :min="7" :max="90" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="showSettings=false">取消</el-button><el-button type="primary" @click="showSettings=false">保存设置</el-button></template>
    </el-dialog>
    <el-dialog v-model="importVisible" title="导入备份" width="400px">
      <el-upload drag action="" :auto-upload="false"><el-icon :size="40" class="el-icon--upload"><UploadFilled /></el-icon><div class="el-upload__text">将备份文件拖到此处或<em>点击上传</em></div></el-upload>
      <template #footer><el-button @click="importVisible=false">取消</el-button><el-button type="primary">开始恢复</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import request from "@/api/request"
import { ElMessage } from "element-plus"
import { FolderChecked, Upload, Setting, UploadFilled } from "@element-plus/icons-vue"

const info = ref({})
const history = ref([])
const exporting = ref(false)
const exportMsg = ref("")
const showSettings = ref(false)
const importVisible = ref(false)
const autoBackup = ref(true)
const backupTime = ref("03:00")
const retentionDays = ref(30)

onMounted(async () => {
  const [i, h] = await Promise.all([request.get("/system/backup/info"), request.get("/system/backup/history")])
  info.value = i.data || {}
  history.value = h.data || []
})

const handleExport = async () => {
  exporting.value = true
  try {
    const r = await request.post("/system/backup/export")
    exportMsg.value = r.data?.message || "备份完成"
  } finally { exporting.value = false }
}
</script>

<style scoped>
.info-card { border-radius:8px; }
.info-item { display:flex; justify-content:space-between; padding:8px 0; border-bottom:1px solid var(--border-color); font-size:14px; }
.info-item:last-child { border-bottom:none; }
.info-label { color:var(--text-muted); }
</style>
