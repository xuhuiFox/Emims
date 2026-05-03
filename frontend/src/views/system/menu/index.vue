<template>
  <div class="page-container">
    <el-card>
      <div style="margin-bottom:15px">
        <el-button type="success" @click="handleAdd(null)">新增菜单</el-button>
        <el-button @click="expandAll">展开全部</el-button>
        <el-button @click="collapseAll">收起全部</el-button>
      </div>

      <el-table :data="menuTree" border stripe row-key="id" v-loading="loading"
        :tree-props="{ children: 'children' }" default-expand-all>
        <el-table-column prop="menuName" label="菜单名称" width="200" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="menuType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="typeTag(row.menuType)">{{ row.menuType === 'M' ? '目录' : row.menuType === 'C' ? '菜单' : '按钮' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" width="180" />
        <el-table-column prop="component" label="组件路径" width="220" />
        <el-table-column prop="perms" label="权限标识" width="180" />
        <el-table-column prop="sortOrder" label="排序" width="70" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="success" @click="handleAdd(row)"
              v-if="row.menuType !== 'F'">添加子菜单</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Add/Edit Dialog -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="上级菜单">
          <el-tree-select v-model="form.parentId" :data="parentOptions"
            :props="{ label: 'menuName', value: 'id' }" check-strictly clearable placeholder="不选则为顶级菜单"
            style="width:100%" />
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由路径" v-if="form.menuType !== 'F'">
          <el-input v-model="form.path" />
        </el-form-item>
        <el-form-item label="组件路径" v-if="form.menuType === 'C'">
          <el-input v-model="form.component" />
        </el-form-item>
        <el-form-item label="权限标识" v-if="form.menuType !== 'M'">
          <el-input v-model="form.perms" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '../../../api/menu'

const loading = ref(false)
const submitting = ref(false)
const menuTree = ref([])
const parentOptions = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, parentId: null, menuName: '', menuType: 'C', path: '', component: '', perms: '', icon: '', sortOrder: 0
})
const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

function fetchData() {
  loading.value = true
  getMenuTree().then(res => {
    menuTree.value = res.data
    parentOptions.value = [{ id: 0, menuName: '顶级菜单', children: res.data }]
  }).finally(() => loading.value = false)
}

function handleAdd(parent) {
  isEdit.value = false
  dialogTitle.value = parent ? `添加子菜单 - ${parent.menuName}` : '新增菜单'
  resetForm()
  form.parentId = parent ? parent.id : 0
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑菜单'
  Object.assign(form, {
    id: row.id, parentId: row.parentId === 0 ? null : row.parentId,
    menuName: row.menuName, menuType: row.menuType,
    path: row.path, component: row.component, perms: row.perms,
    icon: row.icon, sortOrder: row.sortOrder
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const parentId = form.parentId || 0
    const api = isEdit.value ? updateMenu : createMenu
    api({ ...form, parentId }).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除菜单「${row.menuName}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteMenu(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function expandAll() {
  // default-expand-all already handles this; toggle via re-render
  fetchData()
}

function collapseAll() {
  menuTree.value = [...menuTree.value] // trigger re-render without default expand
}

function typeTag(type) {
  return type === 'M' ? '' : type === 'C' ? 'success' : 'warning'
}

function resetForm() {
  Object.assign(form, {
    id: null, parentId: null, menuName: '', menuType: 'C',
    path: '', component: '', perms: '', icon: '', sortOrder: 0
  })
  formRef.value?.resetFields()
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
</style>
