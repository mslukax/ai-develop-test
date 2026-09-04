<template>
  <div>
    <div class="page-header"><h4>报修与工单管理</h4></div>
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 110px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型"><el-input v-model="query.repairType" clearable style="width: 120px" /></el-form-item>
        <el-form-item label="房间"><el-input v-model="query.roomNo" clearable style="width: 100px" /></el-form-item>
        <el-form-item label="租客"><el-input v-model="query.tenantName" clearable style="width: 120px" /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openDialog()">新建工单</el-button></div></div>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="workOrderNo" label="工单编号" width="150" />
        <el-table-column prop="roomNo" label="房间" width="90" />
        <el-table-column prop="tenantName" label="租客" width="100" />
        <el-table-column prop="repairType" label="类型" min-width="100" />
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="row.priority === 3 ? 'danger' : row.priority === 2 ? 'warning' : 'info'" size="small">
              {{ ['低', '普通', '紧急'][row.priority - 1] || '普通' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handler" label="处理人" width="90" />
        <el-table-column prop="cost" label="费用" width="90"><template #default="{ row }">{{ row.cost }} 元</template></el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 2 ? 'success' : row.status === 1 ? 'primary' : row.status === 3 ? 'info' : 'warning'" size="small">
              {{ ['待处理', '处理中', '已完成', '已取消'][row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" link type="primary" @click="changeStatus(row, 1)">开始处理</el-button>
            <el-button v-if="row.status === 1" link type="success" @click="changeStatus(row, 2)">完成</el-button>
            <el-button v-if="row.status === 0" link type="info" @click="changeStatus(row, 3)">取消</el-button>
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button link type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="padding: 16px; display: flex; justify-content: flex-end">
        <el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑工单' : '新建工单'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="房间" prop="roomId">
              <el-select v-model="form.roomId" filterable style="width: 100%">
                <el-option v-for="r in rooms" :key="r.id" :label="r.roomNo + (r.buildingName ? '（' + r.buildingName + '）' : '')" :value="r.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="租客">
              <el-select v-model="form.tenantId" filterable clearable style="width: 100%">
                <el-option v-for="t in tenants" :key="t.id" :label="t.name + '（' + t.phone + '）'" :value="t.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="报修类型" prop="repairType">
              <el-select v-model="form.repairType" filterable allow-create default-first-option style="width: 100%">
                <el-option label="水电维修" value="水电维修" />
                <el-option label="门窗维修" value="门窗维修" />
                <el-option label="家电维修" value="家电维修" />
                <el-option label="墙面渗水" value="墙面渗水" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级">
              <el-select v-model="form.priority" style="width: 100%">
                <el-option label="低" :value="1" />
                <el-option label="普通" :value="2" />
                <el-option label="紧急" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="处理人"><el-input v-model="form.handler" placeholder="维修师傅或负责人" /></el-form-item>
        <el-form-item label="报修说明" prop="description"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="维修费用"><el-input-number v-model="form.cost" :precision="2" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态"><el-select v-model="form.status" style="width: 100%"><el-option label="待处理" :value="0" /><el-option label="处理中" :value="1" /><el-option label="已完成" :value="2" /><el-option label="已取消" :value="3" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)
const tableData = ref([])
const rooms = ref([])
const tenants = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const query = reactive({ status: null, repairType: '', roomNo: '', tenantName: '' })
const form = reactive({
  id: null, roomId: null, tenantId: null, repairType: '水电维修', priority: 2,
  description: '', handler: '', status: 0, cost: 0, remark: ''
})
const rules = {
  roomId: [{ required: true, message: '请选择房间' }],
  repairType: [{ required: true, message: '请填写报修类型' }],
  description: [{ required: true, message: '请填写报修说明' }]
}

const api = {
  page: p => request.get('/repair/page', { params: p }),
  save: d => request.post('/repair', d),
  update: d => request.put('/repair', d),
  delete: id => request.delete('/repair/' + id),
  status: (id, status) => request.put('/repair/status/' + id + '/' + status),
  listRoom: () => request.get('/house/room/list'),
  listTenant: () => request.get('/tenant/list')
}

const loadData = async () => {
  loading.value = true
  try {
    const r = await api.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query })
    tableData.value = r.data.list || []
    total.value = r.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.status = null
  query.repairType = ''
  query.roomNo = ''
  query.tenantName = ''
  loadData()
}

const openDialog = async row => {
  Object.assign(form, {
    id: null, roomId: null, tenantId: null, repairType: '水电维修', priority: 2,
    description: '', handler: '', status: 0, cost: 0, remark: ''
  })
  if (row) Object.assign(form, row)
  const [rr, tr] = await Promise.all([api.listRoom(), api.listTenant()])
  rooms.value = rr.data || []
  tenants.value = tr.data || []
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => {})
  if (!valid) return
  if (form.id) await api.update(form)
  else await api.save(form)
  ElMessage.success('操作成功')
  dialogVisible.value = false
  loadData()
}

const changeStatus = async (row, status) => {
  await api.status(row.id, status)
  ElMessage.success('状态已更新')
  loadData()
}

const handleDelete = async id => {
  await api.delete(id)
  ElMessage.success('已删除')
  loadData()
}

onMounted(loadData)
</script>
