<template>
  <div>
    <div class="page-header"><h4>菜单管理</h4></div>
    <div class="table-card">
      <div class="table-toolbar">
        <div class="left"><el-button type="primary" @click="openDialog()">新增菜单</el-button></div>
      </div>
      <el-table :data="tableData" row-key="id" stripe v-loading="loading" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="icon" label="图标" width="80">
          <template #default="{ row }"><el-icon :size="18"><component :is="row.icon" /></el-icon></template>
        </el-table-column>
        <el-table-column prop="menuType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 'M'" type="info" size="small">目录</el-tag>
            <el-tag v-else-if="row.menuType === 'C'" type="primary" size="small">菜单</el-tag>
            <el-tag v-else type="warning" size="small">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="perms" label="权限标识" />
        <el-table-column prop="sort" label="排序" width="60" />
        <el-table-column prop="visible" label="可见" width="60">
          <template #default="{ row }">{{ row.visible === 1 ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)">
              <template #reference><el-button link type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑菜单' : '新增菜单'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="上级菜单"><el-tree-select v-model="form.parentId" :data="menuOptions" :props="{ label: 'menuName', value: 'id' }" check-strictly placeholder="顶级菜单" clearable /></el-form-item>
        <el-form-item label="菜单名称" prop="menuName"><el-input v-model="form.menuName" /></el-form-item>
        <el-form-item label="类型"><el-select v-model="form.menuType"><el-option label="目录" value="M" /><el-option label="菜单" value="C" /><el-option label="按钮" value="F" /></el-select></el-form-item>
        <el-form-item label="路由路径"><el-input v-model="form.path" placeholder="菜单路由" /></el-form-item>
        <el-form-item label="组件路径"><el-input v-model="form.component" placeholder="组件路径" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="form.perms" placeholder="system:user:list" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" placeholder="图标名称" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="显示"><el-switch v-model="form.visible" :active-value="1" :inactive-value="0" /></el-form-item>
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
import { menuTree, menuSave, menuUpdate, menuDelete } from '@/api/system'

const loading = ref(false), dialogVisible = ref(false)
const tableData = ref([]), menuOptions = ref([])
const formRef = ref(null)
const form = ref({ id: null, parentId: 0, menuName: '', menuType: 'C', path: '', component: '', perms: '', icon: '', sort: 0, visible: 1 })
const rules = { menuName: [{ required: true, message: '请输入菜单名称' }] }

const loadData = async () => {
  loading.value = true
  try {
    const res = await menuTree()
    tableData.value = res.data || []
    menuOptions.value = [{ id: 0, menuName: '顶级菜单', children: res.data || [] }]
  } finally { loading.value = false }
}

const openDialog = (row) => {
  form.value = { id: null, parentId: 0, menuName: '', menuType: 'C', path: '', component: '', perms: '', icon: '', sort: 0, visible: 1 }
  if (row) Object.assign(form.value, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value?.validate().catch(() => {})
  if (!valid) return
  if (form.value.id) await menuUpdate(form.value)
  else await menuSave(form.value)
  ElMessage.success('操作成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => { await menuDelete(id); ElMessage.success('已删除'); loadData() }
onMounted(loadData)
</script>
