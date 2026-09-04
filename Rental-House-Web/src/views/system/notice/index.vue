<template>
  <div>
    <div class="page-header"><h4>通知公告</h4></div>
    <div class="table-card">
      <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openDialog()">发布公告</el-button></div></div>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="noticeType" label="类型" width="80">
          <template #default="{ row }"><el-tag :type="row.noticeType === 2 ? 'danger' : 'info'" size="small">{{ row.noticeType === 2 ? '公告' : '通知' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '发布' : '关闭' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="padding: 16px; display: flex; justify-content: flex-end">
        <el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公告' : '发布公告'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型"><el-radio-group v-model="form.noticeType"><el-radio :value="1">通知</el-radio><el-radio :value="2">公告</el-radio></el-radio-group></el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { noticePage, noticeSave, noticeUpdate, noticeDelete } from '@/api/system'

const loading = ref(false), dialogVisible = ref(false)
const tableData = ref([]), formRef = ref(null)
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const form = ref({ id: null, title: '', content: '', noticeType: 1, status: 1 })
const rules = { title: [{ required: true, message: "请输入标题" }] }
const loadData = async () => {
  loading.value = true
  try { const r = await noticePage({ pageNum: pageNum.value, pageSize: pageSize.value }); tableData.value = r.data.records || []; total.value = r.data.total || 0 } finally { loading.value = false }
}
const openDialog = (row) => { form.value = { id: null, title: '', content: '', noticeType: 1, status: 1 }; if (row) Object.assign(form.value, row); dialogVisible.value = true }
const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => {})
  if (!valid) return
  if (form.value.id) await noticeUpdate(form.value); else await noticeSave(form.value)
  ElMessage.success('发布成功'); dialogVisible.value = false; loadData()
}
const handleDelete = async (id) => { await noticeDelete(id); ElMessage.success('已删除'); loadData() }
onMounted(loadData)
</script>
