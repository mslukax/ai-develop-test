<template>
  <div>
    <div class="page-header"><h4>操作日志</h4></div>
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="模块"><el-input v-model="query.title" clearable /></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button></el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="title" label="模块" width="130" />
        <el-table-column prop="operUser" label="操作人" width="100" />
        <el-table-column prop="operUrl" label="请求地址" />
        <el-table-column prop="operIp" label="IP" width="140" />
        <el-table-column prop="status" label="状态" width="70">
          <template #default="{ row }"><el-tag :type="row.status === '成功' ? 'success' : 'danger'" size="small">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="costTime" label="耗时(ms)" width="90" />
        <el-table-column prop="operTime" label="操作时间" width="170" />
      </el-table>
      <div style="padding: 16px; display: flex; justify-content: flex-end">
        <el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { operLogPage } from '@/api/system'

const loading = ref(false), tableData = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const query = reactive({ title: '' })
const loadData = async () => {
  loading.value = true
  try { const r = await operLogPage({ pageNum: pageNum.value, pageSize: pageSize.value, ...query }); tableData.value = r.data.records || []; total.value = r.data.total || 0 } finally { loading.value = false }
}
onMounted(loadData)
</script>
