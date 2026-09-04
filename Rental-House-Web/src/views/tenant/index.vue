<template>
  <div>
    <div class="page-header"><h4>租客管理</h4></div>
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="姓名"><el-input v-model="query.name" clearable style="width:120px" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="query.phone" clearable style="width:140px" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" clearable placeholder="全部" style="width:100px"><el-option label="正常" :value="1" /><el-option label="黑名单" :value="0" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button><el-button @click="query.name='';query.phone='';query.status=null;loadData()">重置</el-button></el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openDialog()">新增租客</el-button></div></div>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="idCard" label="身份证" width="180" />
        <el-table-column prop="gender" label="性别" width="60"><template #default="{row}">{{['未知','男','女'][row.gender||0]}}</template></el-table-column>
        <el-table-column prop="occupation" label="职业" />
        <el-table-column prop="emergencyContact" label="紧急联系人" width="120" />
        <el-table-column prop="emergencyPhone" label="紧急电话" width="130" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{row.status===1?'正常':'黑名单'}}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{row}">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link :type="row.status===1?'warning':'success'" @click="toggleStatus(row)">{{row.status===1?'拉黑':'恢复'}}</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total,prev,pager,next" @change="loadData" /></div>
    </div>
    <el-dialog v-model="dialogVisible" :title="form.id?'编辑租客':'新增租客'" width="550px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="手机号" prop="phone"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="form.idCard" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio :value="1">男</el-radio><el-radio :value="2">女</el-radio><el-radio :value="0">未知</el-radio></el-radio-group></el-form-item>
        <el-form-item label="职业"><el-input v-model="form.occupation" /></el-form-item>
        <el-form-item label="紧急联系人"><el-input v-model="form.emergencyContact" /></el-form-item>
        <el-form-item label="紧急电话"><el-input v-model="form.emergencyPhone" /></el-form-item>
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
const query = reactive({ name: "", phone: "", status: null })
const form = reactive({ id: null, name: "", phone: "", idCard: "", gender: 0, occupation: "", emergencyContact: "", emergencyPhone: "", idCardImg: "", remark: "" })
const rules = { name: [{ required: true, message: "请输入姓名" }] }
const api = { page: p => request.get("/tenant/page",{params:p}), save: d => request.post("/tenant",d), update: d => request.put("/tenant",d), delete: id => request.delete("/tenant/"+id), status: (id,st) => request.put("/tenant/status/"+id+"/"+st) }
const loadData = async () => { loading.value = true; try { const r = await api.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query }); tableData.value = r.data.list || []; total.value = r.data.total || 0 } finally { loading.value = false } }
const openDialog = (row) => { Object.assign(form, { id: null, name: "", phone: "", idCard: "", gender: 0, occupation: "", emergencyContact: "", emergencyPhone: "", idCardImg: "", remark: "" }); if (row) Object.assign(form, row); dialogVisible.value = true }
const handleSave = async () => { const valid = await formRef.value?.validate().catch(()=>{}); if (!valid) return; if (form.id) await api.update(form); else await api.save(form); ElMessage.success("操作成功"); dialogVisible.value = false; loadData() }
const toggleStatus = async (row) => { await api.status(row.id, row.status===1?0:1); ElMessage.success(row.status===1?"已加入黑名单":"已恢复"); loadData() }
const handleDelete = async (id) => { await api.delete(id); ElMessage.success("已删除"); loadData() }
onMounted(loadData)
</script>
