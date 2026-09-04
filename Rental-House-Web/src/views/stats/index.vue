<template>
  <div>
    <div class="page-header"><h4>统计与报表</h4></div>
    <!-- 房源概况 -->
    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="4" v-for="c in roomCards" :key="c.label">
        <el-card shadow="never" class="stat-card">
          <div class="stat-inner"><div><div class="stat-label">{{c.label}}</div><div class="stat-value" :style="{color:c.color}">{{c.value}}</div></div><el-icon :size="32" :color="c.color"><component :is="c.icon" /></el-icon></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16">
      <el-col :span="14">
        <el-card shadow="never" class="chart-card">
          <template #header><span>月收入趋势（近12个月）</span></template>
          <div ref="incomeChart" style="height:300px"></div>
        </el-card>
        <el-card shadow="never" class="chart-card" style="margin-top:16px">
          <template #header><span>合同到期预警（未来30天）</span></template>
          <el-table :data="contractExpiry" size="small" v-if="contractExpiry.length" style="width:100%">
            <el-table-column prop="tenantName" label="租客" min-width="100" />
            <el-table-column prop="roomNo" label="房间" min-width="80" />
            <el-table-column prop="contractNo" label="合同编号" min-width="160" />
            <el-table-column prop="endDate" label="到期日" min-width="110" />
          </el-table>
          <el-empty v-else description="暂无到期合同" :image-size="60" />
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never" class="chart-card">
          <template #header><span>房源状态分布</span></template>
          <div ref="pieChart" style="height:250px"></div>
        </el-card>
        <el-card shadow="never" class="chart-card" style="margin-top:16px">
          <template #header><span>欠租排行 TOP10</span></template>
          <el-table :data="overdueRanking" size="small" v-if="overdueRanking.length">
            <el-table-column prop="tenantName" label="租客" width="80" />
            <el-table-column prop="roomNo" label="房间" width="60" />
            <el-table-column prop="billPeriod" label="账期" width="80" />
            <el-table-column prop="debt" label="欠款" width="80"><template #default="{row}">{{row.debt}}元</template></el-table-column>
          </el-table>
          <el-empty v-else description="暂无欠租" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from "vue"
import request from "@/api/request"
import * as echarts from "echarts"

const roomCards = ref([])
const incomeChart = ref(null), pieChart = ref(null)
const overdueRanking = ref([]), contractExpiry = ref([])

const loadData = async () => {
  const res = await request.get("/stats/dashboard")
  const d = res.data
  // Room cards
  const rs = d.roomStats || {}
  roomCards.value = [
    { label:"总房间", value:rs.total, icon:"HomeFilled", color:"#409eff" },
    { label:"已出租", value:rs.rented, icon:"Key", color:"#67c23a" },
    { label:"空置", value:rs.vacant, icon:"Remove", color:"#e6a23c" },
    { label:"待打扫", value:rs.cleaning, icon:"Brush", color:"#f56c6c" },
    { label:"维修中", value:rs.repair, icon:"Tools", color:"#909399" },
    { label:"空置率", value:rs.vacancyRate+"%", icon:"DataBoard", color:"#b37feb" }
  ]
  overdueRanking.value = d.overdueRanking || []
  contractExpiry.value = d.contractExpiry || []

  await nextTick()
  // Income chart
  const mi = d.monthlyIncome || []
  if (incomeChart.value) {
    const chart = echarts.init(incomeChart.value)
    chart.setOption({
      tooltip: { trigger:"axis" },
      xAxis: { type:"category", data: mi.map(m=>m.month) },
      yAxis: { type:"value", axisLabel: { formatter:"{value}元" } },
      series: [{ type:"bar", data: mi.map(m=>m.income), itemStyle:{ color:"#409eff" }, barWidth:"40%" }],
      grid: { left:"3%", right:"4%", bottom:"3%", containLabel:true }
    })
  }
  // Pie chart
  if (pieChart.value) {
    const chart = echarts.init(pieChart.value)
    chart.setOption({
      tooltip: { trigger:"item", formatter:"{b}: {c} ({d}%)" },
      series: [{
        type:"pie", radius:["40%","70%"],
        data: [
          { name:"已出租", value:rs.rented, itemStyle:{color:"#67c23a"} },
          { name:"空置", value:rs.vacant, itemStyle:{color:"#e6a23c"} },
          { name:"待打扫", value:rs.cleaning, itemStyle:{color:"#f56c6c"} },
          { name:"维修中", value:rs.repair, itemStyle:{color:"#909399"} }
        ],
        label: { show:true, formatter:"{b}: {d}%" }
      }]
    })
  }
}

onMounted(loadData)
</script>

<style scoped>
.stat-card { border-radius:8px; }
.stat-inner { display:flex; justify-content:space-between; align-items:center; }
.stat-label { font-size:12px; color:var(--text-muted); margin-bottom:2px; }
.stat-value { font-size:22px; font-weight:700; }
.chart-card { border-radius:8px; }
</style>
