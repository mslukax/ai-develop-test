<template>
  <div>
    <div class="page-header"><h4>角色管理</h4></div>
    <div class="table-card">
      <div class="table-toolbar">
        <div class="left"><el-button type="primary" @click="openDialog()">新增角色</el-button></div>
      </div>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="角色编码" />
        <el-table-column prop="dataScope" label="数据范围" width="100">
          <template #default="{ row }">{{ row.dataScope === 1 ? '全部' : '本人' }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="60" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="assignMenus(row)">分配菜单</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑角色' : '新增角色'" width="450px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="角色编码" prop="roleCode"><el-input v-model="form.roleCode" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="数据范围"><el-select v-model="form.dataScope"><el-option label="全部" :value="1" /><el-option label="本人" :value="2" /></el-select></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="menuDialogVisible" title="分配菜单" width="400px">
      <el-tree ref="treeRef" :data="menuTree" show-checkbox node-key="id" :default-checked-keys="checkedMenus" :props="{ label: 'menuName', children: 'children' }" default-expand-all />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { rolePage, roleSave, roleUpdate, roleDelete, roleMenuIds, roleAssignMenus } from '@/api/system'
import { menuTree as fetchMenuTree } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const dialogVisible = ref(false), menuDialogVisible = ref(false)
const formRef = ref(null), treeRef = ref(null)
const form = ref({ id: null, roleName: '', roleCode: '', sort: 0, dataScope: 1, status: 1, remark: '' })
const rules = { roleName: [{ required: true, message: "请输入角色名称" }], roleCode: [{ required: true, message: "请输入角色编码" }] }
const menuTree = ref([]), checkedMenus = ref([])
const currentRoleId = ref(null)

const loadData = async () => {
  loading.value = true
  try {
    const res = await rolePage({ pageNum: pageNum.value, pageSize: pageSize.value })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const openDialog = (row) => {
  form.value = { id: null, roleName: '', roleCode: '', sort: 0, dataScope: 1, status: 1, remark: '' }
  if (row) Object.assign(form.value, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => {})
  if (!valid) return
  if (form.value.id) await roleUpdate(form.value)
  else await roleSave(form.value)
  ElMessage.success('操作成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => { await roleDelete(id); ElMessage.success('已删除'); loadData() }

const assignMenus = async (row) => {
  currentRoleId.value = row.id
  const [treeRes, menuRes] = await Promise.all([fetchMenuTree(), roleMenuIds(row.id)])
  menuTree.value = treeRes.data || []
  checkedMenus.value = menuRes.data || []
  menuDialogVisible.value = true
}

const handleAssignMenus = async () => {
  const ids = treeRef.value?.getCheckedKeys() || []
  const halfIds = treeRef.value?.getHalfCheckedKeys() || []
  await roleAssignMenus(currentRoleId.value, [...ids, ...halfIds])
  ElMessage.success('分配成功')
  menuDialogVisible.value = false
}

onMounted(loadData)
</script>
