<template>
  <div>
    <div class="page-header"><h4>字典管理</h4></div>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="字典类型" name="type">
        <div class="table-card">
          <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openTypeDialog()">新增字典</el-button></div></div>
          <el-table :data="typeData" stripe v-loading="loading">
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="dictName" label="字典名称" />
            <el-table-column prop="dictType" label="字典类型" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openTypeDialog(row)">编辑</el-button>
                <el-button link @click="activeTab = 'data'; currentType = row.dictType; loadData()">数据项</el-button>
                <el-popconfirm title="确认删除？" @confirm="deleteType(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <div style="padding: 16px; display: flex; justify-content: flex-end">
            <el-pagination v-model:page="typePage" v-model:size="typeSize" :total="typeTotal" layout="total, prev, pager, next" @change="loadData" />
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="字典数据" name="data">
        <div class="table-card">
          <div class="table-toolbar">
            <div class="left">
              <el-button type="primary" @click="openDataDialog()">新增数据</el-button>
              <el-tag>当前字典：{{ currentType }}</el-tag>
            </div>
          </div>
          <el-table :data="dataData" stripe>
            <el-table-column prop="dictLabel" label="标签" />
            <el-table-column prop="dictValue" label="值" />
            <el-table-column prop="sort" label="排序" width="60" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openDataDialog(row)">编辑</el-button>
                <el-popconfirm title="确认删除？" @confirm="deleteData(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="typeDialogVisible" :title="typeForm.id ? '编辑字典' : '新增字典'" width="450px">
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="80px">
        <el-form-item label="字典名称" prop="dictName"><el-input v-model="typeForm.dictName" /></el-form-item>
        <el-form-item label="字典类型" prop="dictType"><el-input v-model="typeForm.dictType" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="typeForm.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveType">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="dataDialogVisible" :title="dataForm.id ? '编辑数据' : '新增数据'" width="450px">
      <el-form ref="dataFormRef" :model="dataForm" label-width="80px">
        <el-form-item label="字典类型"><el-input v-model="dataForm.dictType" :disabled="!!dataForm.id" /></el-form-item>
        <el-form-item label="标签" prop="dictLabel"><el-input v-model="dataForm.dictLabel" /></el-form-item>
        <el-form-item label="值" prop="dictValue"><el-input v-model="dataForm.dictValue" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="dataForm.sort" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveData">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { dictTypePage, dictTypeSave, dictTypeUpdate, dictTypeDelete, dictDataPage, dictDataSave, dictDataUpdate, dictDataDelete } from '@/api/system'

const activeTab = ref('type'), loading = ref(false)
const currentType = ref('')
const typeData = ref([]), typePage = ref(1), typeSize = ref(10), typeTotal = ref(0)
const dataData = ref([])
const typeDialogVisible = ref(false), dataDialogVisible = ref(false)
const typeFormRef = ref(null), dataFormRef = ref(null)

const typeForm = ref({ id: null, dictName: '', dictType: '', remark: '' })
const typeRules = { dictName: [{ required: true, message: "请输入字典名称" }], dictType: [{ required: true, message: "请输入字典类型" }] }
const dataForm = ref({ id: null, dictType: '', dictLabel: '', dictValue: '', sort: 0 })

const loadData = async () => {
  loading.value = true
  try {
    if (activeTab.value === 'type') {
      const r = await dictTypePage({ pageNum: typePage.value, pageSize: typeSize.value })
      typeData.value = r.data.records || []; typeTotal.value = r.data.total || 0
    } else if (currentType.value) {
      const r = await dictDataPage({ dictType: currentType.value })
      dataData.value = r.data.records || []
    }
  } finally { loading.value = false }
}

const openTypeDialog = (row) => {
  typeForm.value = { id: null, dictName: '', dictType: '', remark: '' }
  if (row) Object.assign(typeForm.value, row)
  typeDialogVisible.value = true
}
const saveType = async () => {
  const valid = await typeFormRef.value?.validate().catch(() => {})
  if (!valid) return
  if (typeForm.value.id) await dictTypeUpdate(typeForm.value)
  else await dictTypeSave(typeForm.value)
  ElMessage.success('操作成功'); typeDialogVisible.value = false; loadData()
}
const deleteType = async id => { await dictTypeDelete(id); ElMessage.success('已删除'); loadData() }
const openDataDialog = (row) => {
  dataForm.value = { id: null, dictType: currentType.value, dictLabel: '', dictValue: '', sort: 0 }
  if (row) Object.assign(dataForm.value, row)
  dataDialogVisible.value = true
}
const saveData = async () => {
  if (dataForm.value.id) await dictDataUpdate(dataForm.value)
  else await dictDataSave(dataForm.value)
  ElMessage.success('操作成功'); dataDialogVisible.value = false; loadData()
}
const deleteData = async id => { await dictDataDelete(id); ElMessage.success('已删除'); loadData() }

onMounted(loadData)
</script>
