<template>
  <div>
    <div class="page-header">
      <h4>消息通知</h4>
      <el-button v-if="hasUnread" size="small" @click="markAll">全部标为已读</el-button>
    </div>
    <div class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column width="50">
          <template #default="{row}"><el-badge :hidden="row.isRead===1" is-dot /></template>
        </el-table-column>
        <el-table-column prop="title" label="标题" width="180" />
        <el-table-column prop="content" label="内容" />
        <el-table-column prop="notifyType" label="类型" width="100">
          <template #default="{row}"><el-tag :type="row.notifyType===1?'warning':row.notifyType===2?'danger':'info'" size="small">{{['','合同到期','租金逾期','抄表提醒','系统'][row.notifyType]}}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{row}"><el-button v-if="row.isRead===0" link type="primary" @click="markRead(row.id)">标为已读</el-button></template>
        </el-table-column>
      </el-table>
      <div style="padding:16px;display:flex;justify-content:flex-end"><el-pagination v-model:page="pageNum" v-model:size="pageSize" :total="total" layout="total,prev,pager,next" @change="loadData" /></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import request from "@/api/request"
const loading = ref(false), tableData = ref([])
const pageNum = ref(1), pageSize = ref(10), total = ref(0)
const hasUnread = ref(false)
const api = { page: p => request.get("/notify/page",{params:p}), read: id => request.put("/notify/read/"+id), readAll: () => request.put("/notify/read-all"), unread: () => request.get("/notify/unread-count") }
const loadData = async () => { loading.value = true; try { const r = await api.page({pageNum:pageNum.value,pageSize:pageSize.value}); tableData.value=r.data.records||[]; total.value=r.data.total||0; const u = await api.unread(); hasUnread.value = (u.data||0) > 0 } finally { loading.value=false } }
const markRead = async (id) => { await api.read(id); loadData() }
const markAll = async () => { await api.readAll(); loadData() }
onMounted(loadData)
</script>