<template>
  <el-container style="height:100vh">
    <el-aside width="220px" style="background:#304156">
      <div class="logo">
        <span>环境监测管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
        :collapse="false"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>工作台</span>
        </el-menu-item>

        <el-sub-menu index="base">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>基础数据</span>
          </template>
          <el-menu-item index="/base/customer">
            <el-icon><OfficeBuilding /></el-icon>
            <span>客户管理</span>
          </el-menu-item>
          <el-menu-item index="/base/point">
            <el-icon><Location /></el-icon>
            <span>监测点位</span>
          </el-menu-item>
          <el-menu-item index="/base/item">
            <el-icon><List /></el-icon>
            <span>监测项目</span>
          </el-menu-item>
          <el-menu-item index="/base/standard">
            <el-icon><Document /></el-icon>
            <span>标准限值</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="lab">
          <template #title>
            <el-icon><DataAnalysis /></el-icon>
            <span>实验室分析</span>
          </template>
          <el-menu-item index="/lab/result">
            <el-icon><Edit /></el-icon>
            <span>检测结果</span>
          </el-menu-item>
          <el-menu-item index="/lab/qc">
            <el-icon><Checked /></el-icon>
            <span>质控记录</span>
          </el-menu-item>
          <el-menu-item index="/lab/report">
            <el-icon><Files /></el-icon>
            <span>报告管理</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="sample">
          <template #title>
            <el-icon><Filter /></el-icon>
            <span>采样管理</span>
          </template>
          <el-menu-item index="/sample/task">
            <el-icon><List /></el-icon>
            <span>采样任务</span>
          </el-menu-item>
          <el-menu-item index="/sample/record">
            <el-icon><Stamp /></el-icon>
            <span>样品登记</span>
          </el-menu-item>
          <el-menu-item index="/sample/transfer">
            <el-icon><Refresh /></el-icon>
            <span>样品流转</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/system/role">
            <el-icon><Avatar /></el-icon>
            <span>角色管理</span>
          </el-menu-item>
          <el-menu-item index="/system/menu">
            <el-icon><Menu /></el-icon>
            <span>菜单管理</span>
          </el-menu-item>
          <el-menu-item index="/system/dict">
            <el-icon><Collection /></el-icon>
            <span>数据字典</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="background:#fff; border-bottom:1px solid #e6e6e6; display:flex; align-items:center; justify-content:flex-end; padding:0 20px">
        <el-dropdown @command="handleCommand">
          <span style="cursor:pointer">
            {{ userStore.realName || userStore.username }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main style="background:#f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

function handleCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  background: #263445;
}
.el-menu {
  border-right: none;
}
.el-menu-item.is-active {
  background-color: #263445 !important;
}
</style>
