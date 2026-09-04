<template>
  <div>
    <div class="page-header"><h4>房间管理</h4></div>
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="楼栋"><el-select v-model="query.buildingId" clearable placeholder="全部" style="width:150px"><el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" /></el-select></el-form-item>
        <el-form-item label="房间号"><el-input v-model="query.roomNo" clearable style="width:120px" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" clearable placeholder="全部" style="width:100px"><el-option label="空置" :value="0" /><el-option label="已出租" :value="1" /><el-option label="待打扫" :value="2" /><el-option label="维修中" :value="3" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openDialog()">新增房间</el-button></div></div>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="roomNo" label="房间号" width="100" />
        <el-table-column prop="buildingName" label="所属楼栋" />
        <el-table-column prop="floor" label="楼层" width="60" />
        <el-table-column prop="layout" label="户型" width="80" />
        <el-table-column prop="area" label="面积" width="90" />
        <el-table-column prop="orientation" label="朝向" width="60" />
        <el-table-column prop="rentPrice" label="租金" width="100"><template #default="{row}">{{row.rentPrice}}元</template></el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{row}"><el-tag :type="row.status===1?'success':row.status===0?'info':'warning'" size="small">{{['空置','已出租','待打扫','维修中'][row.status]}}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{row}"><el-button link type="primary" @click="openDialog(row)">编辑</el-button><el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm></template>
        </el-table-column>
      </el-table>
      <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total,prev,pager,next" @change="loadData" /></div>
    </div>
    <el-dialog v-model="dialogVisible" :title="form.id?'编辑房间':'新增房间'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="房间号" prop="roomNo"><el-input v-model="form.roomNo" /></el-form-item>
        <el-form-item label="所属楼栋" prop="buildingId"><el-select v-model="form.buildingId" style="width:100%"><el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" /></el-select></el-form-item>
        <el-form-item label="楼层"><el-input-number v-model="form.floor" :min="0" :max="99" /></el-form-item>
        <el-form-item label="户型"><el-input v-model="form.layout" placeholder="例如：1室1厅" /></el-form-item>
        <el-form-item label="朝向"><el-select v-model="form.orientation"><el-option label="东" value="东" /><el-option label="南" value="南" /><el-option label="西" value="西" /><el-option label="北" value="北" /></el-select></el-form-item>
        <el-form-item label="面积"><el-input-number v-model="form.area" :precision="2" :min="0" :step="1" style="width:100%" /></el-form-item>
        <el-form-item label="租金"><el-input-number v-model="form.rentPrice" :precision="2" :min="0" :step="100" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="form.status"><el-option label="空置" :value="0" /><el-option label="已出租" :value="1" /><el-option label="待打扫" :value="2" /><el-option label="维修中" :value="3" /></el-select></el-form-item>
        <el-form-item label="设施"><el-input v-model="form.facilities" placeholder="如：空调、WiFi、独卫" /></el-form-item>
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
const tableData = ref([]), buildings = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const query = reactive({ buildingId: null, roomNo: "", status: null })
const form = reactive({ id: null, roomNo: "", buildingId: null, floor: 1, layout: "", area: null, orientation: "", rentPrice: null, status: 0, facilities: "", remark: "" })
const rules = { roomNo: [{ required: true, message: "请输入房间号" }], buildingId: [{ required: true, message: "请选择所属楼栋" }] }
const api = { page: p => request.get("/house/room/page",{params:p}), listBuilding: ()=>request.get("/house/building/list"), save: d => request.post("/house/room",d), update: d => request.put("/house/room",d), delete: id => request.delete("/house/room/"+id) }
const loadData = async () => { loading.value = true; try { const r = await api.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query }); tableData.value = r.data.list || []; total.value = r.data.total || 0 } finally { loading.value = false } }
const resetQuery = () => { query.buildingId = null; query.roomNo = ""; query.status = null; loadData() }
const openDialog = (row) => { Object.assign(form, { id: null, roomNo: "", buildingId: null, floor: 1, layout: "", area: null, orientation: "", rentPrice: null, status: 0, facilities: "", remark: "" }); if (row) Object.assign(form, row); dialogVisible.value = true }
const handleSave = async () => { const valid = await formRef.value?.validate().catch(()=>{}); if (!valid) return; if (form.id) await api.update(form); else await api.save(form); ElMessage.success("操作成功"); dialogVisible.value = false; loadData() }
const handleDelete = async (id) => { await api.delete(id); ElMessage.success("已删除"); loadData() }
onMounted(async () => { const r = await api.listBuilding(); buildings.value = r.data || []; loadData() })
</script>
