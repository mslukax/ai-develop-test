<template>
  <div>
    <div class="page-header"><h4>收租与账单管理</h4></div>
    <el-tabs v-model="tab">
      <el-tab-pane label="账单列表" name="bill">
        <div class="search-form">
          <el-form :model="query" inline>
            <el-form-item label="楼栋">
              <el-select v-model="query.buildingId" clearable placeholder="全部" style="width:150px" @change="query.roomId = null">
                <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="房间号">
              <el-select v-model="query.roomId" clearable placeholder="请先选择楼栋" style="width:130px" :disabled="!query.buildingId">
                <el-option v-for="r in billRooms" :key="r.id" :label="r.roomNo" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="租客"><el-input v-model="query.tenantName" clearable style="width:120px" /></el-form-item>
            <el-form-item label="账期"><el-date-picker v-model="query.billPeriod" type="month" value-format="YYYY-MM" clearable style="width:130px" placeholder="选择月份" /></el-form-item>
            <el-form-item label="状态"><el-select v-model="query.status" clearable placeholder="全部" style="width:100px">
              <el-option label="未付" :value="0" /><el-option label="部分" :value="1" /><el-option label="已付" :value="2" /><el-option label="逾期" :value="3" />
            </el-select></el-form-item>
            <el-form-item><el-button type="primary" @click="loadBills">查询</el-button><el-button @click="resetQuery">重置</el-button></el-form-item>
          </el-form>
        </div>
        <div class="table-card">
          <div class="table-toolbar">
            <div class="left">
              <el-select v-model="generateBuildingId" clearable placeholder="选择楼栋" style="width:160px">
                <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
              <el-date-picker v-model="generatePeriod" type="month" value-format="YYYY-MM" placeholder="生成月份" style="width:130px" />
              <el-button type="primary" @click="handleGenerate">生成月度账单</el-button>
            </div>
          </div>
          <el-table :data="billData" stripe v-loading="loading" style="width:100%">
            <el-table-column type="expand" width="40">
              <template #default="{ row }">
                <div class="bill-expand">
                  <div class="expand-section">
                    <div class="expand-title">抄表记录</div>
                    <el-table :data="row.meterReadings || []" size="small" border style="width:100%" empty-text="暂无抄表记录">
                      <el-table-column label="仪表类型" min-width="100"><template #default="{ row: meter }">{{ meterTypeName(meter.meterType) }}</template></el-table-column>
                      <el-table-column prop="lastReading" label="上次读数" min-width="100" />
                      <el-table-column prop="currentReading" label="本次读数" min-width="100" />
                      <el-table-column prop="unitPrice" label="单价" min-width="90" />
                      <el-table-column prop="meterThreshold" label="表阈值" min-width="90" />
                      <el-table-column prop="usageAmount" label="用量" min-width="80" />
                      <el-table-column label="金额" min-width="100"><template #default="{ row: meter }"><span class="money-cell">{{ formatMoney(meter.amount) }}元</span></template></el-table-column>
                    </el-table>
                  </div>
                  <div class="expand-section">
                    <div class="expand-title">费用记录</div>
                    <el-table :data="row.fees || []" size="small" border style="width:100%" empty-text="暂无费用记录">
                      <el-table-column prop="feeType" label="费用类型" min-width="120" />
                      <el-table-column label="金额" min-width="120"><template #default="{ row: fee }"><span class="money-cell">{{ formatMoney(fee.amount) }}元</span></template></el-table-column>
                      <el-table-column prop="remark" label="备注" />
                    </el-table>
                  </div>
                  <div class="expand-section">
                    <div class="expand-title">费用项合计</div>
                    <el-table :data="billDetailRows(row)" size="small" border style="width:100%" :row-class-name="detailRowClass" empty-text="暂无费用项">
                      <el-table-column label="费用项" min-width="140"><template #default="{ row: detail }"><span :class="{ 'total-cell': detail.total }">{{ detail.name }}</span></template></el-table-column>
                      <el-table-column label="金额" min-width="120"><template #default="{ row: detail }"><span class="money-cell" :class="{ 'total-cell': detail.total }">{{ formatMoney(detail.amount) }}元</span></template></el-table-column>
                    </el-table>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="billNo" label="账单编号" min-width="150" />
            <el-table-column prop="tenantName" label="租客" min-width="100" />
            <el-table-column prop="buildingName" label="楼栋" min-width="130" />
            <el-table-column prop="roomNo" label="房间" min-width="80" />
            <el-table-column prop="billPeriod" label="账期" min-width="90" />
            <el-table-column prop="amount" label="应收" min-width="100"><template #default="{row}"><span class="money-cell">{{formatMoney(row.amount)}}元</span></template></el-table-column>
            <el-table-column prop="paidAmount" label="已收" min-width="100"><template #default="{row}"><span class="money-cell">{{formatMoney(row.paidAmount)}}元</span></template></el-table-column>
            <el-table-column label="欠款" min-width="100"><template #default="{row}"><span class="money-cell">{{formatMoney(row.amount - row.paidAmount)}}元</span></template></el-table-column>
            <el-table-column prop="billType" label="类型" min-width="80"><template #default="{row}">{{['','租金','水电','物业','杂费','押金'][row.billType]}}</template></el-table-column>
            <el-table-column prop="dueDate" label="应缴日" min-width="100" />
            <el-table-column prop="status" label="状态" min-width="80">
              <template #default="{row}"><el-tag :type="row.status===2?'success':row.status===3?'danger':'warning'" size="small">{{['未付','部分','已付','逾期'][row.status]}}</el-tag></template>
            </el-table-column>
            <el-table-column label="操作" width="270" fixed="right">
              <template #default="{row}">
                <el-button link type="primary" @click="openCollect(row)">收款</el-button>
                <el-button link type="success" @click="openReceipt(row)">收据</el-button>
                <el-button v-if="row.status !== 2" link :type="row.status === 3 ? 'warning' : 'danger'" @click="handleToggleOverdue(row)">
                  {{ row.status === 3 ? '取消逾期' : '标记逾期' }}
                </el-button>
                <el-popconfirm title="确认删除？" @confirm="deleteBill(row.id)"><template #reference><el-button link type="danger">删除</el-button></template></el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:current-page="billPage" v-model:page-size="billSize" :total="billTotal" layout="total,prev,pager,next" @change="loadBills" /></div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="收款流水" name="payment">
        <div class="search-form">
          <el-form :model="payQuery" inline>
            <el-form-item label="楼栋">
              <el-select v-model="payQuery.buildingId" clearable placeholder="全部" style="width:150px" @change="payQuery.roomId = null">
                <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="房间号">
              <el-select v-model="payQuery.roomId" clearable placeholder="请先选择楼栋" style="width:130px" :disabled="!payQuery.buildingId">
                <el-option v-for="r in payRooms" :key="r.id" :label="r.roomNo" :value="r.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="租户"><el-input v-model="payQuery.tenantName" clearable style="width:120px" /></el-form-item>
            <el-form-item label="账单编号"><el-input v-model="payQuery.billNo" clearable style="width:150px" /></el-form-item>
            <el-form-item><el-button type="primary" @click="loadPayments">查询</el-button><el-button @click="resetPayQuery">重置</el-button></el-form-item>
          </el-form>
        </div>
        <div class="table-card">
          <div class="table-toolbar"><div class="left"><span style="font-size:14px;font-weight:500">收款记录</span></div></div>
          <el-table :data="paymentData" stripe v-loading="loading" style="width:100%">
            <el-table-column prop="billNo" label="账单编号" width="150" />
            <el-table-column prop="tenantName" label="租客" width="100" />
            <el-table-column prop="buildingName" label="楼栋" width="130" />
            <el-table-column prop="roomNo" label="房间" width="80" />
            <el-table-column prop="amount" label="金额" width="100"><template #default="{row}"><span class="money-cell">{{formatMoney(row.amount)}}元</span></template></el-table-column>
            <el-table-column prop="payType" label="方式" width="80"><template #default="{row}">{{['','现金','微信','支付宝','银行','对公'][row.payType]}}</template></el-table-column>
            <el-table-column prop="collector" label="收款人" width="100" />
            <el-table-column prop="payTime" label="收款时间" width="170" />
            <el-table-column prop="remark" label="备注" />
          </el-table>
          <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:current-page="payPage" v-model:page-size="paySize" :total="payTotal" layout="total,prev,pager,next" @change="loadPayments" /></div>
        </div>
      </el-tab-pane>
    </el-tabs>
    <el-dialog v-model="collectVisible" title="收款" width="400px">
      <el-form ref="collectFormRef" :model="collectForm" :rules="collectRules" label-width="80px">
        <el-form-item label="账单编号"><el-tag>{{currentBill?.billNo}}</el-tag></el-form-item>
        <el-form-item label="租客"><span>{{currentBill?.tenantName}}</span></el-form-item>
        <el-form-item label="楼栋"><span>{{currentBill?.buildingName}}</span></el-form-item>
        <el-form-item label="房间"><span>{{currentBill?.roomNo}}</span></el-form-item>
        <el-form-item label="应收">{{currentBill?.amount}}元</el-form-item>
        <el-form-item label="已收">{{currentBill?.paidAmount}}元</el-form-item>
        <el-form-item label="收款金额" prop="amount"><el-input-number v-model="collectForm.amount" :precision="2" :min="0.01" style="width:100%" /></el-form-item>
        <el-form-item label="收款方式"><el-select v-model="collectForm.payType"><el-option label="现金" :value="1" /><el-option label="微信" :value="2" /><el-option label="支付宝" :value="3" /><el-option label="银行转账" :value="4" /><el-option label="对公账户" :value="5" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="collectForm.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="collectVisible=false">取消</el-button><el-button type="primary" @click="handleCollect">确认收款</el-button></template>
    </el-dialog>
    <el-dialog v-model="receiptVisible" title="收据" width="900px" top="5vh" destroy-on-close>
      <div class="receipt-preview">
        <img v-if="receiptImage" :src="receiptImage" alt="收据" />
      </div>
      <template #footer>
        <el-button @click="receiptVisible=false">关闭</el-button>
        <el-button type="primary" :disabled="!receiptImage" @click="downloadReceipt">下载图片</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from "vue"
import { ElMessage } from "element-plus"
import request from "@/api/request"
import { renderReceiptImage } from "@/utils/receipt"
const tab = ref("bill"), loading = ref(false)
const collectVisible = ref(false), collectFormRef = ref(null)
const receiptVisible = ref(false), receiptImage = ref(""), receiptBill = ref(null)
const currentBill = ref(null)
const billData = ref([]), billPage = ref(1), billSize = ref(10), billTotal = ref(0)
const paymentData = ref([]), payPage = ref(1), paySize = ref(10), payTotal = ref(0)
const buildings = ref([]), rooms = ref([])
const query = reactive({ buildingId: null, roomId: null, tenantName: "", billPeriod: null, status: null })
const payQuery = reactive({ buildingId: null, roomId: null, tenantName: "", billNo: "" })
const generatePeriod = ref(null), generateBuildingId = ref(null)
const collectForm = reactive({ billId: null, amount: null, payType: 1, remark: "" })
const collectRules = { amount: [{ required: true, message: "请输入收款金额" }] }
const billRooms = computed(() => query.buildingId ? rooms.value.filter(r => r.buildingId === query.buildingId) : [])
const payRooms = computed(() => payQuery.buildingId ? rooms.value.filter(r => r.buildingId === payQuery.buildingId) : [])
const api = {
  billPage: p => request.get("/bill/page",{params:p}),
  payPage: p => request.get("/bill/payment/page",{params:p}),
  collect: d => request.post("/bill/collect",d),
  generate: params => request.post("/bill/generate", null, { params }),
  overdue: id => request.put("/bill/overdue/"+id),
  delete: id => request.delete("/bill/"+id),
  listBuilding: () => request.get("/house/building/list"),
  listRoom: () => request.get("/house/room/list")
}
const loadBills = async () => { loading.value = true; try { const r = await api.billPage({pageNum:billPage.value,pageSize:billSize.value,...query}); billData.value=r.data.list||[]; billTotal.value=r.data.total||0 } finally { loading.value=false } }
const loadPayments = async () => { loading.value = true; try { const r = await api.payPage({pageNum:payPage.value,pageSize:paySize.value,...payQuery}); paymentData.value=r.data.list||[]; payTotal.value=r.data.total||0 } finally { loading.value=false } }
const loadBuildings = async () => { const r = await api.listBuilding(); buildings.value = r.data || [] }
const loadRooms = async () => { const r = await api.listRoom(); rooms.value = r.data || [] }
const resetQuery = () => { query.buildingId = null; query.roomId = null; query.tenantName = ""; query.billPeriod = null; query.status = null; loadBills() }
const resetPayQuery = () => { payQuery.buildingId = null; payQuery.roomId = null; payQuery.tenantName = ""; payQuery.billNo = ""; loadPayments() }
const formatMoney = v => Number(v || 0).toFixed(2)
const meterTypeOptions = [
  { value: 1, label: "水表" },
  { value: 2, label: "电表" },
  { value: 3, label: "燃气表" }
]
const meterTypeName = t => (meterTypeOptions.find(o => o.value === t) || {}).label || "其他"
const billDetailRows = row => {
  const list = (row.details || []).filter(detail => Number(detail.amount || 0) !== 0)
  const total = list.reduce((sum, detail) => sum + Number(detail.amount || 0), 0)
  return [...list, { name: "总计", amount: total, total: true }]
}
const detailRowClass = ({ row }) => (row && row.total ? "total-row" : "")
const handleGenerate = async () => {
  if (!generateBuildingId.value) { ElMessage.warning("请先选择楼栋"); return }
  const r = await api.generate({ billPeriod: generatePeriod.value, buildingId: generateBuildingId.value })
  ElMessage.success("月度账单已生成 " + (r.data || 0) + " 条")
  loadBills()
}
const handleToggleOverdue = async (row) => { await api.overdue(row.id); ElMessage.success(row.status === 3 ? "已取消逾期" : "已标记逾期"); loadBills() }
const openCollect = (row) => { currentBill.value = row; collectForm.billId = row.id; collectForm.amount = null; collectForm.payType = 1; collectForm.remark = ""; collectVisible.value = true }
const handleCollect = async () => { const valid = await collectFormRef.value?.validate().catch(()=>{}); if (!valid) return; await api.collect(collectForm); ElMessage.success("收款成功"); collectVisible.value = false; loadBills(); loadPayments() }
const deleteBill = async (id) => { await api.delete(id); ElMessage.success("已删除"); loadBills(); loadPayments() }
const currentOperator = () => {
  try {
    const info = JSON.parse(localStorage.getItem("userInfo") || "{}")
    return info.nickname || info.username || "系统"
  } catch {
    return "系统"
  }
}
const openReceipt = (row) => {
  try {
    receiptBill.value = row
    receiptImage.value = renderReceiptImage(row, currentOperator())
    receiptVisible.value = true
  } catch (error) {
    ElMessage.error("收据生成失败：" + (error?.message || error))
  }
}
const downloadReceipt = () => {
  if (!receiptImage.value) return
  const link = document.createElement("a")
  link.href = receiptImage.value
  link.download = `收据_${receiptBill.value?.billNo || "账单"}.png`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}
onMounted(async () => { await Promise.all([loadBuildings(), loadRooms()]); loadBills(); loadPayments() })
</script>

<style scoped>
.money-cell { color: #f56c6c; font-weight: 700; font-variant-numeric: tabular-nums; }
.bill-expand { padding: 10px 24px; }
.expand-section + .expand-section { margin-top: 16px; }
.expand-title { font-weight: 700; font-size: 14px; margin-bottom: 8px; color: var(--el-text-color-primary); }
.total-cell { font-weight: 700; }
:deep(.total-row) { background: var(--el-fill-color-light); }
.receipt-preview { display: flex; justify-content: center; max-height: 68vh; overflow: auto; }
.receipt-preview img { width: 100%; max-width: 780px; height: auto; border: 1px solid var(--el-border-color-lighter); background: #fff; }
</style>
