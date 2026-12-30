<template>
  <div>
    <div class="page-header"><h4>费用管理</h4></div>
    <el-tabs v-model="tab">
      <el-tab-pane label="抄表记录" name="meter">
        <div class="search-form">
          <el-form :model="meterQuery" inline>
            <el-form-item label="楼栋">
              <el-select v-model="meterQuery.buildingId" clearable placeholder="全部" style="width:150px" @change="meterQuery.roomId = null">
                <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="房间号">
              <el-select v-model="meterQuery.roomId" clearable placeholder="请先选择楼栋" style="width:130px" :disabled="!meterQuery.buildingId">
                <el-option v-for="r in meterSearchRooms" :key="r.id" :label="r.roomNo" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="账期"><el-date-picker v-model="meterQuery.period" type="month" value-format="YYYY-MM" clearable style="width:130px" placeholder="选择月份" /></el-form-item>
            <el-form-item><el-button type="primary" @click="loadMeters">查询</el-button><el-button @click="resetMeters">重置</el-button></el-form-item>
          </el-form>
        </div>
        <div class="table-card">
          <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openMeterDialog()">新增抄表</el-button></div></div>
          <el-table :data="meterData" stripe v-loading="loading" style="width:100%" row-key="groupKey">
            <el-table-column type="expand" width="40">
              <template #default="{ row }">
                <div style="padding:8px 24px">
                  <el-table :data="row.details || []" size="small" border style="width:100%">
                    <el-table-column label="类型" min-width="90"><template #default="{row:d}">{{ meterTypeName(d.meterType) }}</template></el-table-column>
                    <el-table-column prop="lastReading" label="上次读数" min-width="110" />
                    <el-table-column prop="currentReading" label="本次读数" min-width="110" />
                    <el-table-column prop="unitPrice" label="单价" min-width="90" />
                    <el-table-column prop="meterThreshold" label="表阈值" min-width="90" />
                    <el-table-column prop="usageAmount" label="用量" min-width="80" />
                    <el-table-column label="金额" min-width="110"><template #default="{row:d}"><span class="money-cell">{{formatMoney(d.amount)}}元</span></template></el-table-column>
                  </el-table>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="buildingName" label="楼栋" min-width="130" />
            <el-table-column prop="roomNo" label="房间" min-width="80" />
            <el-table-column prop="period" label="账期" min-width="100" />
            <el-table-column prop="readingDate" label="抄表日期" min-width="110" />
            <el-table-column label="金额" min-width="120"><template #default="{row}"><span class="money-cell">{{formatMoney(row.amount)}}元</span></template></el-table-column>
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openMeterDialog(row)">编辑</el-button>
                <el-popconfirm title="确认删除该房间该账期的全部抄表？" @confirm="deleteMeterGroup(row)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:current-page="meterPage" v-model:page-size="meterSize" :total="meterTotal" layout="total,prev,pager,next" @change="loadMeters" /></div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="费用记录" name="fee">
        <div class="search-form">
          <el-form :model="feeQuery" inline>
            <el-form-item label="楼栋">
              <el-select v-model="feeQuery.buildingId" clearable placeholder="全部" style="width:150px" @change="feeQuery.roomId = null">
                <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="房间号">
              <el-select v-model="feeQuery.roomId" clearable placeholder="请先选择楼栋" style="width:130px" :disabled="!feeQuery.buildingId">
                <el-option v-for="r in feeSearchRooms" :key="r.id" :label="r.roomNo" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="账期"><el-date-picker v-model="feeQuery.period" type="month" value-format="YYYY-MM" clearable style="width:130px" placeholder="选择月份" /></el-form-item>
            <el-form-item><el-button type="primary" @click="loadFees">查询</el-button><el-button @click="resetFees">重置</el-button></el-form-item>
          </el-form>
        </div>
        <div class="table-card">
          <div class="table-toolbar"><div class="left"><el-button type="primary" @click="openFeeDialog()">新增费用</el-button></div></div>
          <el-table :data="feeData" stripe v-loading="loading" style="width:100%" row-key="groupKey">
            <el-table-column type="expand" width="40">
              <template #default="{ row }">
                <div style="padding:8px 24px">
                  <el-table :data="row.details || []" size="small" border style="width:100%">
                    <el-table-column prop="feeType" label="费用类型" min-width="120" />
                    <el-table-column label="金额" min-width="120"><template #default="{row:d}"><span class="money-cell">{{formatMoney(d.amount)}}元</span></template></el-table-column>
                    <el-table-column prop="remark" label="备注" />
                  </el-table>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="buildingName" label="楼栋" min-width="130" />
            <el-table-column prop="roomNo" label="房间" min-width="80" />
            <el-table-column prop="period" label="账期" min-width="100" />
            <el-table-column label="金额" min-width="120"><template #default="{row}"><span class="money-cell">{{formatMoney(row.amount)}}元</span></template></el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{row}">
                <el-button link type="primary" @click="openFeeDialog(row)">编辑</el-button>
                <el-popconfirm title="确认删除该房间该账期的全部费用？" @confirm="deleteFeeGroup(row)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:current-page="feePage" v-model:page-size="feeSize" :total="feeTotal" layout="total,prev,pager,next" @change="loadFees" /></div>
        </div>
      </el-tab-pane>
    </el-tabs>
    <el-dialog v-model="feeDialogVisible" :title="feeForm.editing ? '编辑费用' : '新增费用'" width="640px">
      <el-form ref="feeFormRef" :model="feeForm" :rules="feeRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="楼栋" prop="buildingId">
              <el-select v-model="feeForm.buildingId" style="width:100%" filterable @change="feeForm.roomId = null">
                <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间" prop="roomId">
              <el-select v-model="feeForm.roomId" style="width:100%" filterable :disabled="!feeForm.buildingId">
                <el-option v-for="r in feeFormRooms" :key="r.id" :label="r.roomNo" :value="r.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="账期" prop="period"><el-date-picker v-model="feeForm.period" type="month" value-format="YYYY-MM" style="width:100%" placeholder="选择月份" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="备注"><el-input v-model="feeForm.remark" /></el-form-item></el-col>
        </el-row>
        <el-table :data="feeForm.rows" border size="small" style="width:100%">
          <el-table-column prop="feeType" label="费用类型" width="150" />
          <el-table-column label="金额" min-width="220">
            <template #default="{row}"><el-input-number v-model="row.amount" :precision="2" :min="0" :controls="false" style="width:100%" placeholder="请输入金额" /></template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer><el-button @click="feeDialogVisible=false">取消</el-button><el-button type="primary" @click="handleSaveFee">保存</el-button></template>
    </el-dialog>
    <el-dialog v-model="meterDialogVisible" :title="meterForm.editing ? '编辑抄表' : '新增抄表'" width="920px">
      <el-form ref="meterFormRef" :model="meterForm" :rules="meterRules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="楼栋" prop="buildingId">
              <el-select v-model="meterForm.buildingId" style="width:100%" filterable @change="handleMeterBuildingChange">
                <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间" prop="roomId">
              <el-select v-model="meterForm.roomId" style="width:100%" filterable :disabled="!meterForm.buildingId" @change="handleMeterRoomChange">
                <el-option v-for="r in meterFormRooms" :key="r.id" :label="r.roomNo" :value="r.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="账期" prop="period"><el-date-picker v-model="meterForm.period" type="month" value-format="YYYY-MM" style="width:100%" placeholder="选择月份" @change="handleMeterPeriodChange" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="抄表日期"><el-date-picker v-model="meterForm.readingDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-table :data="meterForm.rows" border size="small" style="width:100%">
          <el-table-column label="仪表类型" width="130">
            <template #default="{row}">
              <el-select v-model="row.meterType" placeholder="请选择仪表类型" style="width:100%">
                <el-option v-for="t in meterTypeOptions" :key="t.value" :label="t.label" :value="t.value" :disabled="isMeterTypeDisabled(t.value, row)" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="上次读数" min-width="150">
            <template #default="{row}"><el-input-number v-model="row.lastReading" :precision="2" :min="0" :controls="false" style="width:100%" placeholder="请输入上次读数" /></template>
          </el-table-column>
          <el-table-column label="本次读数" min-width="150">
            <template #default="{row}"><el-input-number v-model="row.currentReading" :precision="2" :min="0" :controls="false" style="width:100%" placeholder="请输入本次读数" /></template>
          </el-table-column>
          <el-table-column label="单价" min-width="150">
            <template #default="{row}"><el-input-number v-model="row.unitPrice" :precision="4" :min="0" :controls="false" style="width:100%" placeholder="请输入单价" /></template>
          </el-table-column>
          <el-table-column label="表阈值" min-width="150">
            <template #default="{row}"><el-input-number v-model="row.meterThreshold" :precision="2" :min="0" :controls="false" style="width:100%" placeholder="请输入表阈值" /></template>
          </el-table-column>
        </el-table>
        <template v-if="meterForm.extraRows.length">
          <div class="meter-extra-title">其他抄表</div>
          <el-table :data="meterForm.extraRows" border size="small" style="width:100%">
            <el-table-column label="仪表类型" width="130">
              <template #default="{row}">
                <el-select v-model="row.meterType" placeholder="请选择仪表类型" style="width:100%">
                  <el-option v-for="t in meterTypeOptions" :key="t.value" :label="t.label" :value="t.value" :disabled="isMeterTypeDisabled(t.value, row)" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="上次读数" min-width="150">
              <template #default="{row}"><el-input-number v-model="row.lastReading" :precision="2" :min="0" :controls="false" style="width:100%" placeholder="请输入上次读数" /></template>
            </el-table-column>
            <el-table-column label="本次读数" min-width="150">
              <template #default="{row}"><el-input-number v-model="row.currentReading" :precision="2" :min="0" :controls="false" style="width:100%" placeholder="请输入本次读数" /></template>
            </el-table-column>
            <el-table-column label="单价" min-width="150">
              <template #default="{row}"><el-input-number v-model="row.unitPrice" :precision="4" :min="0" :controls="false" style="width:100%" placeholder="请输入单价" /></template>
            </el-table-column>
            <el-table-column label="表阈值" min-width="150">
              <template #default="{row}"><el-input-number v-model="row.meterThreshold" :precision="2" :min="0" :controls="false" style="width:100%" placeholder="请输入表阈值" /></template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ $index }"><el-button link type="danger" @click="removeExtraMeterRow($index)">删除</el-button></template>
            </el-table-column>
          </el-table>
        </template>
        <div class="meter-add-row">
          <el-button type="primary" plain size="small" @click="addExtraMeterRow">新增其他抄表</el-button>
        </div>
      </el-form>
      <template #footer><el-button @click="meterDialogVisible=false">取消</el-button><el-button type="primary" @click="handleSaveMeter">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue"
import { ElMessage } from "element-plus"
import request from "@/api/request"
const tab = ref("meter"), loading = ref(false)
const buildings = ref([]), rooms = ref([])
// Fee
const feeDialogVisible = ref(false), feeFormRef = ref(null)
const feeData = ref([]), feePage = ref(1), feeSize = ref(10), feeTotal = ref(0)
const feeQuery = reactive({ buildingId: null, roomId: null, period: null })
const feeForm = reactive({ id: null, buildingId: null, roomId: null, period: null, remark: "", editing: false, originalIds: [], rows: [] })
const feeRules = {
  buildingId: [{ required: true, message: "请选择楼栋" }],
  roomId: [{ required: true, message: "请选择房间" }],
  period: [{ required: true, message: "请选择账期" }]
}
// Meter
const meterDialogVisible = ref(false), meterFormRef = ref(null)
const meterData = ref([]), meterPage = ref(1), meterSize = ref(10), meterTotal = ref(0)
const meterQuery = reactive({ buildingId: null, roomId: null, period: null })
const meterForm = reactive({ id: null, buildingId: null, roomId: null, period: null, readingDate: null, editing: false, originalIds: [], rows: [], extraRows: [] })
const meterRules = {
  buildingId: [{ required: true, message: "请选择楼栋" }],
  roomId: [{ required: true, message: "请选择房间" }],
  period: [{ required: true, message: "请选择账期" }]
}
const feeSearchRooms = computed(() => feeQuery.buildingId ? rooms.value.filter(r => r.buildingId === feeQuery.buildingId) : [])
const meterSearchRooms = computed(() => meterQuery.buildingId ? rooms.value.filter(r => r.buildingId === meterQuery.buildingId) : [])
const feeFormRooms = computed(() => feeForm.buildingId ? rooms.value.filter(r => r.buildingId === feeForm.buildingId) : [])
const meterFormRooms = computed(() => meterForm.buildingId ? rooms.value.filter(r => r.buildingId === meterForm.buildingId) : [])
const api = {
  feePage: p => request.get("/fee/page",{params:p}), saveFees: d => request.post("/fee/batch",d), updateFees: d => request.put("/fee/batch",d), deleteFee: id => request.delete("/fee/"+id),
  meterPage: p => request.get("/fee/meter/page",{params:p}), saveMeters: d => request.post("/fee/meter/batch",d), updateMeters: d => request.put("/fee/meter/batch",d), deleteMeter: id => request.delete("/fee/meter/"+id),
  listBuilding: ()=>request.get("/house/building/list"), listRoom: ()=>request.get("/house/room/list")
}
const loadBuildings = async () => { const r = await api.listBuilding(); buildings.value = r.data || [] }
const loadRooms = async () => { const r = await api.listRoom(); rooms.value = r.data || [] }
const formatMoney = v => Number(v || 0).toFixed(2)
const meterTypeOptions = [
  { value: 1, label: "水表" },
  { value: 2, label: "电表" },
  { value: 3, label: "燃气表" }
]
const meterTypeName = t => (meterTypeOptions.find(o => o.value === t) || {}).label || "其他"
const groupMeterData = list => {
  const map = new Map()
  for (const item of list || []) {
    const key = `${item.roomId}_${item.period}`
    if (!map.has(key)) {
      map.set(key, {
        groupKey: key,
        buildingId: item.buildingId,
        buildingName: item.buildingName,
        roomId: item.roomId,
        roomNo: item.roomNo,
        period: item.period,
        readingDate: item.readingDate || "",
        amount: 0,
        details: []
      })
    }
    const group = map.get(key)
    group.details.push(item)
    group.amount = Number(group.amount || 0) + Number(item.amount || 0)
    if (item.readingDate) group.readingDate = item.readingDate
  }
  return Array.from(map.values()).map(group => {
    group.details.sort((a, b) => Number(a.meterType || 0) - Number(b.meterType || 0))
    return group
  })
}
const groupFeeData = list => {
  const map = new Map()
  for (const item of list || []) {
    const key = `${item.roomId}_${item.period}`
    if (!map.has(key)) {
      map.set(key, {
        groupKey: key,
        buildingId: item.buildingId,
        buildingName: item.buildingName,
        roomId: item.roomId,
        roomNo: item.roomNo,
        period: item.period,
        amount: 0,
        remark: "",
        details: []
      })
    }
    const group = map.get(key)
    group.details.push(item)
    group.amount = Number(group.amount || 0) + Number(item.amount || 0)
  }
  return Array.from(map.values()).map(group => {
    const feeTypes = ["物业费", "网络费", "停车费"]
    group.details = feeTypes.map(feeType => {
      const detail = group.details.find(d => d.feeType === feeType)
      return detail || { feeType, amount: 0, remark: "" }
    })
    group.remark = [...new Set(group.details.map(d => d.remark).filter(Boolean))].join("；")
    return group
  })
}
const loadFees = async () => { loading.value = true; try { const r = await api.feePage({pageNum:feePage.value,pageSize:feeSize.value,...feeQuery}); feeData.value = groupFeeData(r.data.list||[]); feeTotal.value = r.data.total||0 } finally { loading.value=false } }
const loadMeters = async () => { loading.value = true; try { const r = await api.meterPage({pageNum:meterPage.value,pageSize:meterSize.value,...meterQuery}); meterData.value = groupMeterData(r.data.list||[]); meterTotal.value = r.data.total||0 } finally { loading.value=false } }
const resetFees = () => { feeQuery.buildingId = null; feeQuery.roomId = null; feeQuery.period = null; loadFees() }
const resetMeters = () => { meterQuery.buildingId = null; meterQuery.roomId = null; meterQuery.period = null; loadMeters() }
const createFeeRows = () => [
  { id: null, feeType: "物业费", amount: null },
  { id: null, feeType: "网络费", amount: null },
  { id: null, feeType: "停车费", amount: null }
]
const openFeeDialog = async (row) => {
  await Promise.all([loadBuildings(), loadRooms()])
  if (!row) {
    Object.assign(feeForm, { id: null, buildingId: null, roomId: null, period: null, remark: "", editing: false, originalIds: [], rows: createFeeRows() })
  } else {
    const details = (row.details || [row]).filter(d => d && d.feeType)
    const rows = createFeeRows().map(item => {
      const detail = details.find(d => d.feeType === item.feeType)
      return detail ? { id: detail.id || null, feeType: detail.feeType, amount: detail.amount } : item
    })
    Object.assign(feeForm, {
      id: row.groupKey || null,
      buildingId: row.buildingId,
      roomId: row.roomId,
      period: row.period,
      remark: row.remark || "",
      editing: true,
      originalIds: details.map(d => d.id).filter(Boolean),
      rows
    })
  }
  feeDialogVisible.value = true
}
const handleSaveFee = async () => {
  const valid = await feeFormRef.value?.validate().catch(()=>{})
  if (!valid) return
  const rows = feeForm.rows.filter(r => r.amount !== null && r.amount !== undefined && r.amount !== "")
  if (!rows.length) { ElMessage.warning("请至少填写一项费用金额"); return }
  const payload = rows.map(r => ({
    id: r.id || null,
    buildingId: feeForm.buildingId,
    roomId: feeForm.roomId,
    period: feeForm.period,
    feeType: r.feeType,
    amount: r.amount,
    remark: feeForm.remark
  }))
  if (feeForm.editing) {
    const payloadIds = new Set(payload.map(p => p.id).filter(Boolean))
    for (const id of feeForm.originalIds) {
      if (!payloadIds.has(id)) await api.deleteFee(id)
    }
    if (payload.length) await api.updateFees(payload)
  } else if (payload.length) {
    await api.saveFees(payload)
  }
  ElMessage.success("操作成功")
  feeDialogVisible.value = false
  loadFees()
}
const deleteFee = async (id) => { await api.deleteFee(id); ElMessage.success("已删除"); loadFees() }
const deleteFeeGroup = async (row) => {
  const ids = (row.details || []).map(d => d.id).filter(Boolean)
  for (const id of ids) await api.deleteFee(id)
  ElMessage.success("已删除")
  loadFees()
}
const createMeterRows = () => [1, 2].map(meterType => ({
  id: null,
  meterType,
  lastReading: 0,
  currentReading: null,
  unitPrice: null,
  meterThreshold: null
}))
const createExtraMeterRow = (meterType = 3) => ({
  id: null,
  meterType,
  lastReading: 0,
  currentReading: null,
  unitPrice: null,
  meterThreshold: null
})
const addExtraMeterRow = async () => {
  const usedTypes = new Set([...meterForm.rows, ...meterForm.extraRows].map(row => row.meterType))
  const nextType = meterTypeOptions.find(t => !usedTypes.has(t.value))
  if (!nextType) {
    ElMessage.warning("仪表类型不能重复，已无可添加的仪表类型")
    return
  }
  meterForm.extraRows.push(createExtraMeterRow(nextType.value))
  if (meterForm.roomId && meterForm.period) await backfillMeterRows()
}
const removeExtraMeterRow = index => {
  meterForm.extraRows.splice(index, 1)
}
// 同一账期同一房间内，仪表类型不能重复
const isMeterTypeDisabled = (type, currentRow) =>
  [...meterForm.rows, ...meterForm.extraRows].some(row => row !== currentRow && row.meterType === type)
const prevMonth = period => {
  const [year, month] = period.split("-").map(Number)
  const date = new Date(year, month - 2, 1)
  return date.getFullYear() + "-" + String(date.getMonth() + 1).padStart(2, "0")
}
const backfillMeterRows = async () => {
  if (!meterForm.roomId || !meterForm.period) return
  const r = await api.meterPage({ pageNum: 1, pageSize: 100, buildingId: meterForm.buildingId, roomId: meterForm.roomId, period: prevMonth(meterForm.period) })
  const prevList = r.data.list || []
  ;[...meterForm.rows, ...meterForm.extraRows].forEach(row => {
    const prev = prevList.find(p => p.meterType === row.meterType)
    if (prev) {
      row.lastReading = prev.currentReading
      row.unitPrice = prev.unitPrice
      row.meterThreshold = prev.meterThreshold
    }
  })
}
const handleMeterBuildingChange = () => {
  meterForm.roomId = null
  if (!meterForm.editing) {
    meterForm.rows = createMeterRows()
    meterForm.extraRows = []
  }
}
const handleMeterRoomChange = async () => {
  if (!meterForm.editing) {
    meterForm.rows = createMeterRows()
    meterForm.extraRows = []
  }
  if (meterForm.roomId) await backfillMeterRows()
}
const handleMeterPeriodChange = async () => {
  if (!meterForm.period) return
  if (!meterForm.editing) {
    meterForm.rows = createMeterRows()
    meterForm.extraRows = []
  }
  if (meterForm.roomId) await backfillMeterRows()
}
const openMeterDialog = async (row) => {
  await Promise.all([loadBuildings(), loadRooms()])
  if (!row) {
    Object.assign(meterForm, { id: null, buildingId: null, roomId: null, period: null, readingDate: null, editing: false, originalIds: [], rows: createMeterRows(), extraRows: [] })
  } else {
    const details = (row.details || []).filter(d => d && d.meterType)
    const usedIds = new Set()
    const toFormRow = detail => ({
      id: detail.id || null,
      meterType: detail.meterType,
      lastReading: detail.lastReading,
      currentReading: detail.currentReading,
      unitPrice: detail.unitPrice,
      meterThreshold: detail.meterThreshold
    })
    // 水表、电表固定在主表；其余（燃气表/其他表）放到“其他抄表”表
    const rows = createMeterRows().map(item => {
      const detail = details.find(d => d.meterType === item.meterType && !usedIds.has(d.id))
      if (detail) {
        usedIds.add(detail.id)
        return toFormRow(detail)
      }
      return item
    })
    const extraRows = details.filter(d => !usedIds.has(d.id)).map(toFormRow)
    Object.assign(meterForm, {
      id: row.groupKey,
      buildingId: row.buildingId,
      roomId: row.roomId,
      period: row.period,
      readingDate: row.readingDate,
      editing: true,
      originalIds: details.map(d => d.id).filter(Boolean),
      rows,
      extraRows
    })
  }
  meterDialogVisible.value = true
}
const handleSaveMeter = async () => {
  const valid = await meterFormRef.value?.validate().catch(()=>{})
  if (!valid) return
  const rows = [...meterForm.rows, ...meterForm.extraRows].filter(r => r.currentReading !== null && r.currentReading !== undefined && r.currentReading !== "")
  if (!rows.length) { ElMessage.warning("请至少填写一条本次读数"); return }
  const types = rows.map(r => r.meterType)
  if (types.some(t => t === null || t === undefined || t === "")) { ElMessage.warning("请选择仪表类型"); return }
  if (new Set(types).size !== types.length) { ElMessage.warning("仪表类型不能重复"); return }
  for (const r of rows) {
    if (r.unitPrice === null || r.unitPrice === undefined || r.unitPrice === "") {
      ElMessage.warning("请填写单价"); return
    }
  }
  const payload = rows.map(r => ({
    id: r.id || null,
    buildingId: meterForm.buildingId,
    roomId: meterForm.roomId,
    period: meterForm.period,
    readingDate: meterForm.readingDate,
    meterType: r.meterType,
    lastReading: r.lastReading,
    currentReading: r.currentReading,
    unitPrice: r.unitPrice,
    meterThreshold: r.meterThreshold
  }))
  if (meterForm.editing) {
    const payloadIds = new Set(payload.map(p => p.id).filter(Boolean))
    for (const id of meterForm.originalIds) {
      if (!payloadIds.has(id)) await api.deleteMeter(id)
    }
    await api.updateMeters(payload)
  } else {
    await api.saveMeters(payload)
  }
  ElMessage.success("抄表成功")
  meterDialogVisible.value = false
  loadMeters()
}
const deleteMeter = async (id) => { await api.deleteMeter(id); ElMessage.success("已删除"); loadMeters() }
const deleteMeterGroup = async (row) => {
  const ids = (row.details || []).map(d => d.id).filter(Boolean)
  for (const id of ids) await api.deleteMeter(id)
  ElMessage.success("已删除")
  loadMeters()
}
onMounted(async () => { await Promise.all([loadBuildings(), loadRooms()]); loadFees(); loadMeters() })
</script>

<style scoped>
.money-cell { color: #f56c6c; font-weight: 700; font-variant-numeric: tabular-nums; }
.meter-extra-title { margin: 14px 0 8px; font-size: 14px; font-weight: 700; }
.meter-add-row { margin-top: 10px; }
</style>
