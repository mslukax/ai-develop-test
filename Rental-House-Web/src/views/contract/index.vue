<template>
  <div>
    <div class="page-header"><h4>合同管理</h4></div>
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="租客姓名"><el-input v-model="query.tenantName" clearable style="width:140px" /></el-form-item>
        <el-form-item label="楼栋">
          <el-select v-model="query.buildingId" clearable placeholder="全部" style="width:140px" @change="query.roomId = null">
            <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号">
          <el-select v-model="query.roomId" clearable placeholder="请先选择楼栋" style="width:120px" :disabled="!query.buildingId">
            <el-option v-for="r in searchRooms" :key="r.id" :label="r.roomNo" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" clearable placeholder="全部" style="width:110px">
          <el-option label="生效中" :value="1" /><el-option label="已到期" :value="2" /><el-option label="已解约" :value="3" /><el-option label="已归档" :value="4" />
        </el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openDialog()">新增合同</el-button></div></div>
      <el-table :data="tableData" stripe v-loading="loading" style="width:100%">
        <el-table-column prop="contractNo" label="合同编号" min-width="150" />
        <el-table-column prop="tenantName" label="租客" min-width="100" />
        <el-table-column prop="buildingName" label="楼栋" min-width="120" />
        <el-table-column prop="roomNo" label="房间" min-width="80" />
        <el-table-column prop="startDate" label="起租日期" min-width="110" />
        <el-table-column prop="endDate" label="到期日期" min-width="110" />
        <el-table-column prop="monthlyRent" label="月租金" min-width="110"><template #default="{row}"><span class="money-cell">{{row.monthlyRent}}元</span></template></el-table-column>
        <el-table-column prop="deposit" label="押金" min-width="100"><template #default="{row}"><span class="money-cell">{{row.deposit}}元</span></template></el-table-column>
        <el-table-column prop="payType" label="付款方式" min-width="100"><template #default="{row}">{{['','月付','季付','半年付','年付'][row.payType]}}</template></el-table-column>
        <el-table-column prop="status" label="状态" min-width="90">
          <template #default="{row}">
            <el-tag :type="row.status===1?'success':row.status===2?'info':row.status===3?'warning':'danger'" size="small">{{['','生效中','已到期','已解约','已归档'][row.status]}}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{row}">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="row.status===1" link type="warning" @click="handleTerminate(row.id)">解约</el-button>
            <el-popconfirm title="确认删除？" @confirm="handleDelete(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total,prev,pager,next" @change="loadData" /></div>
    </div>
    <el-dialog v-model="dialogVisible" :title="form.id?'编辑合同':'新增合同'" width="650px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="租客" prop="tenantId"><el-select v-model="form.tenantId" style="width:100%" filterable><el-option v-for="t in tenants" :key="t.id" :label="t.name+' ('+t.phone+')'" :value="t.id" /></el-select></el-form-item>
        <el-form-item label="楼栋" prop="buildingId"><el-select v-model="form.buildingId" style="width:100%" filterable @change="form.roomId = null"><el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" /></el-select></el-form-item>
        <el-form-item label="房间" prop="roomId"><el-select v-model="form.roomId" style="width:100%" filterable :disabled="!form.buildingId"><el-option v-for="r in formRooms" :key="r.id" :label="r.roomNo+' ('+r.buildingName+')'" :value="r.id" /></el-select></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="起租日期" prop="startDate"><el-date-picker v-model="form.startDate" type="date" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="到期日期" prop="endDate"><el-date-picker v-model="form.endDate" type="date" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="月租金" prop="monthlyRent"><el-input-number v-model="form.monthlyRent" :precision="2" :min="0" :step="100" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="押金"><el-input-number v-model="form.deposit" :precision="2" :min="0" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="付款方式"><el-select v-model="form.payType"><el-option label="月付" :value="1" /><el-option label="季付" :value="2" /><el-option label="半年付" :value="3" /><el-option label="年付" :value="4" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="handleSave">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue"
import { ElMessage } from "element-plus"
import request from "@/api/request"
const loading = ref(false), dialogVisible = ref(false), formRef = ref(null)
const tableData = ref([]), tenants = ref([]), rooms = ref([]), buildings = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const query = reactive({ tenantName: "", buildingId: null, roomId: null, status: null })
const form = reactive({ id: null, tenantId: null, buildingId: null, roomId: null, startDate: "", endDate: "", monthlyRent: null, deposit: 0, payType: 1, remark: "" })
const rules = {
  tenantId: [{ required: true, message: "请选择租客" }],
  buildingId: [{ required: true, message: "请选择楼栋" }],
  roomId: [{ required: true, message: "请选择房间" }],
  startDate: [{ required: true, message: "请选择起租日期" }],
  endDate: [{ required: true, message: "请选择到期日期" }],
  monthlyRent: [{ required: true, message: "请输入月租金" }]
}
const api = { page: p => request.get("/contract/page",{params:p}), save: d => request.post("/contract",d), update: d => request.put("/contract",d), delete: id => request.delete("/contract/"+id), terminate: id => request.put("/contract/terminate/"+id), listTenant: ()=>request.get("/tenant/list"), listRoom: ()=>request.get("/house/room/list"), listBuilding: ()=>request.get("/house/building/list") }
const searchRooms = computed(() => query.buildingId ? rooms.value.filter(r => r.buildingId === query.buildingId) : [])
const formRooms = computed(() => form.buildingId ? rooms.value.filter(r => r.buildingId === form.buildingId) : [])
const loadData = async () => { loading.value = true; try { const r = await api.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query }); tableData.value = r.data.list || []; total.value = r.data.total || 0 } finally { loading.value = false } }
const loadBuildings = async () => { const r = await api.listBuilding(); buildings.value = r.data || [] }
const loadRooms = async () => { const r = await api.listRoom(); rooms.value = r.data || [] }
const resetQuery = () => { query.tenantName = ""; query.buildingId = null; query.roomId = null; query.status = null; loadData() }
const openDialog = async (row) => {
  Object.assign(form, { id: null, tenantId: null, buildingId: null, roomId: null, startDate: "", endDate: "", monthlyRent: null, deposit: 0, payType: 1, remark: "" })
  const [tr, rr, br] = await Promise.all([api.listTenant(), api.listRoom(), api.listBuilding()])
  tenants.value = tr.data || []; rooms.value = rr.data || []; buildings.value = br.data || []
  if (row) {
    Object.assign(form, row)
    if (!form.buildingId) {
      const room = rooms.value.find(r => r.id === row.roomId)
      form.buildingId = room?.buildingId || null
    }
  }
  dialogVisible.value = true
}
const handleSave = async () => { const valid = await formRef.value?.validate().catch(()=>{}); if (!valid) return; if (form.id) await api.update(form); else await api.save(form); ElMessage.success("操作成功"); dialogVisible.value = false; loadData() }
const handleDelete = async (id) => { await api.delete(id); ElMessage.success("已删除"); loadData() }
const handleTerminate = async (id) => { await api.terminate(id); ElMessage.success("已解约"); loadData() }
onMounted(async () => { await Promise.all([loadBuildings(), loadRooms()]); loadData() })
</script>

<style scoped>
.money-cell { font-weight: 600; font-variant-numeric: tabular-nums; }
</style>
