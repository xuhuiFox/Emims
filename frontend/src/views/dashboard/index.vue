<template>
  <div>
    <h2>欢迎使用环境监测管理系统</h2>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>用户总数</template>
          <div style="font-size:28px;color:#409EFF">1</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>角色数量</template>
          <div style="font-size:28px;color:#67C23A">4</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>菜单数量</template>
          <div style="font-size:28px;color:#E6A23C">16</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>字典类型</template>
          <div style="font-size:28px;color:#F56C6C">6</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
