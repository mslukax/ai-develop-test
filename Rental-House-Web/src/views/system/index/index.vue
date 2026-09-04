<template>
  <div>
    <div class="page-header"><h4>系统配置</h4></div>
    <el-row :gutter="20">
      <el-col v-for="item in configItems" :key="item.title" :span="8" style="margin-bottom:20px">
        <el-card shadow="hover" class="config-card" @click="$router.push(item.path)">
          <div class="config-card-content">
            <el-icon :size="36" :color="item.color"><component :is="item.icon" /></el-icon>
            <div class="config-card-info">
              <div class="config-card-title">{{item.title}}</div>
              <div class="config-card-desc">{{item.desc}}</div>
            </div>
          </div>
          <el-tag size="small" :type="item.tagType" style="margin-top:12px">{{item.tag}}</el-tag>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router"
const router = useRouter()
const configItems = [
  { title:"系统参数", desc:"租金生成规则、逾期利率、催缴频率等通用参数设置", icon:"Tools", color:"#409eff", tag:"通用参数", tagType:"primary", path:"/system/config" },
  { title:"数据字典", desc:"费用类型、户型、朝向、设施标签等字典数据维护", icon:"Collection", color:"#67c23a", tag:"字典管理", tagType:"success", path:"/system/dict" },
  { title:"用户管理", desc:"系统用户账号、密码重置、状态管理", icon:"UserFilled", color:"#e6a23c", tag:"账号管理", tagType:"warning", path:"/system/user" },
  { title:"角色权限", desc:"角色定义、菜单权限分配", icon:"Avatar", color:"#f56c6c", tag:"RBAC权限", tagType:"danger", path:"/system/role" },
  { title:"菜单管理", desc:"系统菜单结构、按钮权限标识配置", icon:"Menu", color:"#722ed1", tag:"权限控制", tagType:"", path:"/system/menu" },
  { title:"通知公告", desc:"发布系统通知、公告信息", icon:"ChatLineRound", color:"#13c2c2", tag:"消息发布", tagType:"", path:"/system/notice" },
  { title:"登录日志", desc:"查询用户登录历史记录", icon:"Monitor", color:"#eb2f96", tag:"审计日志", tagType:"", path:"/system/log/login" },
  { title:"操作日志", desc:"查询用户操作历史记录", icon:"EditPen", color:"#fa8c16", tag:"审计日志", tagType:"", path:"/system/log/oper" },
  { title:"数据备份", desc:"系统数据备份与恢复管理", icon:"FolderChecked", color:"#52c41a", tag:"数据安全", tagType:"success", path:"/system/backup" }
]
</script>

<style scoped>
.config-card { cursor:pointer; border-radius:8px; transition:transform .2s; }
.config-card:hover { transform:translateY(-4px); }
.config-card-content { display:flex; align-items:center; gap:16px; }
.config-card-info { flex:1; }
.config-card-title { font-size:16px; font-weight:600; color:var(--text-primary); margin-bottom:4px; }
.config-card-desc { font-size:12px; color:var(--text-muted); line-height:1.4; }
</style>