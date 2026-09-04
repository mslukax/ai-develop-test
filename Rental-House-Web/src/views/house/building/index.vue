<template>
  <div>
    <div class="page-header"><h4>楼栋管理</h4></div>
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="楼栋名称"><el-input v-model="query.name" clearable /></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button><el-button @click="query.name='';loadData()">重置</el-button></el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openDialog()">新增楼栋</el-button></div></div>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="楼栋名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="floors" label="楼层数" width="80" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }"><el-button link type="primary" @click="openDialog(row)">编辑</el-button><el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm></template>
        </el-table-column>
      </el-table>
      <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total,prev,pager,next" @change="loadData" /></div>
    </div>
    <el-dialog v-model="dialogVisible" :title="form.id?'编辑楼栋':'新增楼栋'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="楼层数"><el-input-number v-model="form.floors" :min="1" :max="99" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="handleSave">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue"
import { ElMessage } from "element-plus"
import request from "@/api/request"
const loading = ref(false), dialogVisible = ref(false), formRef = ref(null)
const tableData = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const query = reactive({ name: "" })
const form = reactive({ id: null, name: "", address: "", floors: 1, remark: "" })
const rules = { name: [{ required: true, message: "请输入楼栋名称" }] }
const api = { page: p => request.get("/house/building/page", { params: p }), save: d => request.post("/house/building", d), update: d => request.put("/house/building", d), delete: id => request.delete("/house/building/" + id) }
const loadData = async () => { loading.value = true; try { const r = await api.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query }); tableData.value = r.data.list || []; total.value = r.data.total || 0 } finally { loading.value = false } }
const openDialog = (row) => { Object.assign(form, { id: null, name: "", address: "", floors: 1, remark: "" }); if (row) Object.assign(form, row); dialogVisible.value = true }
const handleSave = async () => { const valid = await formRef.value?.validate().catch(()=>{}); if (!valid) return; if (form.id) await api.update(form); else await api.save(form); ElMessage.success("操作成功"); dialogVisible.value = false; loadData() }
const handleDelete = async (id) => { await api.delete(id); ElMessage.success("已删除"); loadData() }
onMounted(loadData)
</script>
