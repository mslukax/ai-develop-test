<template>
  <div>
    <div class="page-header"><h4>工作台</h4></div>

    <el-row :gutter="16" style="margin-bottom: 16px">
      <el-col v-for="card in stats" :key="card.label" :span="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-inner">
            <div class="stat-info">
              <div class="stat-label">{{ card.label }}</div>
              <div class="stat-value">{{ card.value }}</div>
            </div>
            <el-icon :size="40" :color="card.color"><component :is="card.icon" /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="14">
        <el-card shadow="never" class="chart-card">
          <template #header><span>月收入趋势</span></template>
          <div ref="incomeChart" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span>近期提醒</span>
            <el-tag size="small" type="warning" style="margin-left: 8px">{{ notices.length }} 条</el-tag>
          </template>
          <div v-if="notices.length" class="notice-list">
            <div v-for="item in notices" :key="item.id" class="notice-item">
              <el-tag :type="item.noticeType === 2 ? 'danger' : 'info'" size="small" round>
                {{ item.noticeType === 2 ? '公告' : '通知' }}
              </el-tag>
              <span class="notice-title">{{ item.title }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无提醒" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/api/request'

const stats = ref([
  { label: '总房间数', value: '--', icon: 'HomeFilled', color: '#409eff' },
  { label: '已出租', value: '--', icon: 'Key', color: '#67c23a' },
  { label: '空置率', value: '--', icon: 'Remove', color: '#e6a23c' },
  { label: '本月收入', value: '--', icon: 'Money', color: '#f56c6c' }
])
const notices = ref([])
const incomeChart = ref(null)
let chart = null

const renderIncomeChart = (raw = []) => {
  if (!incomeChart.value) return
  if (!chart) chart = echarts.init(incomeChart.value)
  const map = new Map((raw || []).map(item => [item.month, Number(item.income || 0)]))
  const now = new Date()
  const labels = []
  const values = []
  for (let i = 11; i >= 0; i--) {
    const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
    const month = date.getFullYear() + '-' + String(date.getMonth() + 1).padStart(2, '0')
    labels.push(month)
    values.push(map.get(month) || 0)
  }
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      valueFormatter: value => Number(value || 0).toFixed(2) + ' 元'
    },
    grid: { left: 16, right: 16, top: 32, bottom: 8, containLabel: true },
    xAxis: { type: 'category', data: labels, axisTick: { alignWithLabel: true } },
    yAxis: { type: 'value', axisLabel: { formatter: '{value} 元' } },
    series: [{
      name: '月收入',
      type: 'bar',
      data: values,
      barMaxWidth: 28,
      itemStyle: { color: '#409eff', borderRadius: [4, 4, 0, 0] }
    }]
  })
}

const handleResize = () => chart?.resize()

onMounted(async () => {
  await nextTick()
  renderIncomeChart()
  try {
    const res = await request.get('/stats/dashboard')
    const d = res.data || {}
    const rs = d.roomStats || {}
    const is = d.incomeStats || {}
    stats.value = [
      { label: '总房间数', value: rs.total ?? '--', icon: 'HomeFilled', color: '#409eff' },
      { label: '已出租', value: rs.rented ?? '--', icon: 'Key', color: '#67c23a' },
      { label: '空置率', value: (rs.vacancyRate ?? '--') + '%', icon: 'Remove', color: '#e6a23c' },
      { label: '累计收入', value: is.totalIncome ?? '--', icon: 'Money', color: '#f56c6c' }
    ]
    renderIncomeChart(d.monthlyIncome || [])
  } catch { /* ignore */ }
  try {
    const nr = await request.get('/system/notice/page', { params: { pageNum: 1, pageSize: 5 } })
    notices.value = nr.data.records || []
  } catch { /* ignore */ }
})
window.addEventListener('resize', handleResize)
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chart?.dispose()
  chart = null
})
</script>

<style scoped>
.stat-card { border-radius: 8px; }
.stat-inner { display: flex; justify-content: space-between; align-items: center; }
.stat-label { font-size: 13px; color: var(--text-muted); margin-bottom: 4px; }
.stat-value { font-size: 28px; font-weight: 700; color: var(--text-primary); }
.chart-card { border-radius: 8px; }
.notice-list { margin-top: 8px; }
.notice-item { display: flex; align-items: center; gap: 8px; padding: 8px 0; border-bottom: 1px solid var(--border-color); }
.notice-item:last-child { border-bottom: none; }
.notice-title { font-size: 13px; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
