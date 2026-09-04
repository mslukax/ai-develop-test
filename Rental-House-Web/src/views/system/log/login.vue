<template>
  <div>
    <div class="page-header"><h4>登录日志</h4></div>
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="用户名"><el-input v-model="query.username" clearable /></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button></el-form-item>
      </el-form>
    </div>
    <div class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="loginIp" label="IP" width="150" />
        <el-table-column prop="browser" label="浏览器" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '成功' : '失败' }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="msg" label="消息" />
        <el-table-column prop="loginTime" label="登录时间" width="170" />
      </el-table>
      <div style="padding: 16px; display: flex; justify-content: flex-end">
        <el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total, prev, pager, next" @change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { loginLogPage } from '@/api/system'

const loading = ref(false), tableData = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const query = reactive({ username: '' })
const loadData = async () => {
  loading.value = true
  try { const r = await loginLogPage({ pageNum: pageNum.value, pageSize: pageSize.value, ...query }); tableData.value = r.data.records || []; total.value = r.data.total || 0 } finally { loading.value = false }
}
onMounted(loadData)
</script>
