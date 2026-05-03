<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索角色名称" clearable style="width:240px" @keyup.enter="fetchData" />
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增角色</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleCode" label="角色编码" width="150" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleAssignMenu(row)">分配菜单</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pageNum" v-model:page-size="pageSize"
        :total="total" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next"
        style="margin-top:15px;justify-content:flex-end" @change="fetchData"
      />
    </el-card>

    <!-- Add/Edit Dialog -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- Assign Menu Dialog -->
    <el-dialog title="分配菜单权限" v-model="menuDialogVisible" width="400px">
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :props="{ label: 'menuName' }"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleMenuSubmit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRolePage, createRole, updateRole, deleteRole, getRoleMenus, assignRoleMenus } from '../../../api/role'
import { getMenuTree } from '../../../api/menu'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({ id: null, roleName: '', roleCode: '', description: '' })
const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const menuDialogVisible = ref(false)
const menuTree = ref([])
const checkedMenuIds = ref([])
const menuTreeRef = ref()
const currentRoleId = ref()

function fetchData() {
  loading.value = true
  getRolePage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增角色'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑角色'
  Object.assign(form, { id: row.id, roleName: row.roleName, roleCode: row.roleCode, description: row.description })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateRole : createRole
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除角色「${row.roleName}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteRole(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function handleAssignMenu(row) {
  currentRoleId.value = row.id
  Promise.all([getMenuTree(), getRoleMenus(row.id)]).then(([treeRes, menuRes]) => {
    menuTree.value = treeRes.data
    checkedMenuIds.value = menuRes.data || []
    menuDialogVisible.value = true
  })
}

function handleMenuSubmit() {
  submitting.value = true
  const checkedKeys = menuTreeRef.value.getCheckedKeys()
  const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
  assignRoleMenus(currentRoleId.value, [...checkedKeys, ...halfCheckedKeys])
    .then(() => {
      ElMessage.success('菜单分配成功')
      menuDialogVisible.value = false
    })
    .finally(() => submitting.value = false)
}

function resetForm() {
  Object.assign(form, { id: null, roleName: '', roleCode: '', description: '' })
  formRef.value?.resetFields()
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; }
</style>
