<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索项目名称/编码" clearable style="width:240px"
          @keyup.enter="fetchData" />
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增项目</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="itemName" label="项目名称" min-width="150" />
        <el-table-column prop="itemCode" label="项目编码" width="120" />
        <el-table-column prop="itemType" label="项目类型" width="100" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="analysisMethod" label="分析方法" min-width="180" show-overflow-tooltip />
        <el-table-column prop="detectionLimit" label="检出限" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="项目名称" prop="itemName">
          <el-input v-model="form.itemName" />
        </el-form-item>
        <el-form-item label="项目编码" prop="itemCode">
          <el-input v-model="form.itemCode" />
        </el-form-item>
        <el-form-item label="项目类型">
          <el-select v-model="form.itemType" style="width:100%">
            <el-option label="废水" value="废水" />
            <el-option label="废气" value="废气" />
            <el-option label="噪声" value="噪声" />
            <el-option label="土壤" value="土壤" />
          </el-select>
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.unit" placeholder="如 mg/L, dB(A)" />
        </el-form-item>
        <el-form-item label="分析方法">
          <el-input v-model="form.analysisMethod" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="检出限">
          <el-input-number v-model="form.detectionLimit" :precision="6" :step="0.001" style="width:100%" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getItemPage, createItem, updateItem, deleteItem } from '../../../api/item'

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
const form = reactive({
  id: null, itemName: '', itemCode: '', itemType: '', unit: '',
  analysisMethod: '', detectionLimit: null
})
const formRules = {
  itemName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  itemCode: [{ required: true, message: '请输入项目编码', trigger: 'blur' }]
}

function fetchData() {
  loading.value = true
  getItemPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增项目'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑项目'
  Object.assign(form, {
    id: row.id, itemName: row.itemName, itemCode: row.itemCode,
    itemType: row.itemType, unit: row.unit,
    analysisMethod: row.analysisMethod, detectionLimit: row.detectionLimit
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateItem : createItem
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除项目「${row.itemName}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteItem(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, itemName: '', itemCode: '', itemType: '', unit: '', analysisMethod: '', detectionLimit: null })
  formRef.value?.resetFields()
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; }
</style>
