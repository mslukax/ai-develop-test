<template>
  <div>
    <div class="page-header"><h4>系统配置</h4></div>
    <div class="table-card">
      <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openDialog()">新增配置</el-button></div></div>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="configName" label="配置名称" />
        <el-table-column prop="configKey" label="配置键" />
        <el-table-column prop="configValue" label="配置值" />
        <el-table-column prop="configType" label="类型" width="80">
          <template #default="{ row }"><el-tag :type="row.configType === 'Y' ? 'primary' : 'info'" size="small">{{ row.configType === 'Y' ? '系统' : '非系统' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑配置' : '新增配置'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="configName"><el-input v-model="form.configName" /></el-form-item>
        <el-form-item label="键" prop="configKey"><el-input v-model="form.configKey" /></el-form-item>
        <el-form-item label="值" prop="configValue"><el-input v-model="form.configValue" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { configPage, configSave, configUpdate, configDelete } from '@/api/system'

const loading = ref(false), dialogVisible = ref(false)
const tableData = ref([]), formRef = ref(null)
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const form = ref({ id: null, configName: '', configKey: '', configValue: '', remark: '' })
const rules = { configName: [{ required: true, message: "请输入参数名称" }], configKey: [{ required: true, message: "请输入参数键名" }] }
const loadData = async () => {
  loading.value = true
  try { const r = await configPage({ pageNum: pageNum.value, pageSize: pageSize.value }); tableData.value = r.data.records || []; total.value = r.data.total || 0 } finally { loading.value = false }
}
const openDialog = (row) => { form.value = { id: null, configName: '', configKey: '', configValue: '', remark: '' }; if (row) Object.assign(form.value, row); dialogVisible.value = true }
const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => {})
  if (!valid) return
  if (form.value.id) await configUpdate(form.value); else await configSave(form.value)
  ElMessage.success('操作成功'); dialogVisible.value = false; loadData()
}
const handleDelete = async (id) => { await configDelete(id); ElMessage.success('已删除'); loadData() }
onMounted(loadData)
</script>
