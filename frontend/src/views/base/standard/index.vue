<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索标准名称/编号" clearable style="width:240px"
          @keyup.enter="fetchData" />
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增标准</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="standardName" label="标准名称" min-width="200" />
        <el-table-column prop="standardCode" label="标准编号" width="150" />
        <el-table-column prop="standardType" label="标准类型" width="100" />
        <el-table-column prop="publishDate" label="发布日期" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" @click="handleItems(row)">限值</el-button>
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

    <!-- Standard Add/Edit Dialog -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="550px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="标准名称" prop="standardName">
          <el-input v-model="form.standardName" />
        </el-form-item>
        <el-form-item label="标准编号" prop="standardCode">
          <el-input v-model="form.standardCode" />
        </el-form-item>
        <el-form-item label="标准类型">
          <el-input v-model="form.standardType" />
        </el-form-item>
        <el-form-item label="发布日期">
          <el-date-picker v-model="form.publishDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- Standard Items Dialog -->
    <el-dialog title="标准限值明细" v-model="itemsDialogVisible" width="800px" @closed="resetItemForm">
      <template #header>
        <span>标准限值明细 - {{ currentStandardName }}</span>
      </template>
      <div style="margin-bottom:10px">
        <el-button type="primary" size="small" @click="handleAddItem">新增限值</el-button>
      </div>
      <el-table :data="itemsData" border stripe v-loading="itemsLoading" size="small">
        <el-table-column prop="itemId" label="项目ID" width="80" />
        <el-table-column label="项目名称" width="160">
          <template #default="{ row }">
            {{ getItemName(row.itemId) }}
          </template>
        </el-table-column>
        <el-table-column prop="limitValue" label="限值" width="120" />
        <el-table-column prop="limitType" label="限值类型" width="100" />
        <el-table-column prop="remark" label="备注" min-width="150" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEditItem(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDeleteItem(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Item Add/Edit Dialog -->
      <el-dialog title="限值" v-model="itemFormVisible" width="500px" append-to-body @closed="resetItemForm">
        <el-form :model="itemForm" :rules="itemFormRules" ref="itemFormRef" label-width="80px">
          <el-form-item label="监测项目" prop="itemId">
            <el-select v-model="itemForm.itemId" style="width:100%" filterable>
              <el-option v-for="it in allItems" :key="it.id" :label="it.itemName" :value="it.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="限值" prop="limitValue">
            <el-input-number v-model="itemForm.limitValue" :precision="4" :step="0.01" style="width:100%" />
          </el-form-item>
          <el-form-item label="限值类型">
            <el-select v-model="itemForm.limitType" style="width:100%">
              <el-option label="上限" value="上限" />
              <el-option label="下限" value="下限" />
              <el-option label="范围" value="范围" />
            </el-select>
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="itemForm.remark" type="textarea" :rows="2" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="itemFormVisible = false">取消</el-button>
          <el-button type="primary" @click="handleItemSubmit" :loading="submitting">确定</el-button>
        </template>
      </el-dialog>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getStandardPage, createStandard, updateStandard, deleteStandard,
  getStandardItems, addStandardItem, updateStandardItem, deleteStandardItem
} from '../../../api/standard'
import { getItemAll } from '../../../api/item'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')

// Standard dialog
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, standardName: '', standardCode: '', standardType: '', publishDate: ''
})
const formRules = {
  standardName: [{ required: true, message: '请输入标准名称', trigger: 'blur' }],
  standardCode: [{ required: true, message: '请输入标准编号', trigger: 'blur' }]
}

// Items dialog
const itemsDialogVisible = ref(false)
const itemsLoading = ref(false)
const itemsData = ref([])
const currentStandardId = ref(null)
const currentStandardName = ref('')
const allItems = ref([])
const itemFormVisible = ref(false)
const itemFormRef = ref()
const isEditItem = ref(false)
const itemForm = reactive({
  id: null, itemId: null, limitValue: null, limitType: '', remark: ''
})
const itemFormRules = {
  itemId: [{ required: true, message: '请选择监测项目', trigger: 'change' }],
  limitValue: [{ required: true, message: '请输入限值', trigger: 'blur' }]
}

function fetchData() {
  loading.value = true
  getStandardPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function loadAllItems() {
  getItemAll().then(res => { allItems.value = res.data })
}

function getItemName(itemId) {
  const item = allItems.value.find(i => i.id === itemId)
  return item ? item.itemName : itemId
}

// ---- Standard CRUD ----
function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增标准'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑标准'
  Object.assign(form, {
    id: row.id, standardName: row.standardName, standardCode: row.standardCode,
    standardType: row.standardType, publishDate: row.publishDate
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateStandard : createStandard
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除标准「${row.standardName}」吗？\n关联的限值数据也将被删除。`, '提示', { type: 'warning' })
    .then(() => deleteStandard(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, standardName: '', standardCode: '', standardType: '', publishDate: '' })
  formRef.value?.resetFields()
}

// ---- Standard Items ----
function handleItems(row) {
  currentStandardId.value = row.id
  currentStandardName.value = row.standardName
  itemsDialogVisible.value = true
  loadItems()
}

function loadItems() {
  itemsLoading.value = true
  getStandardItems(currentStandardId.value)
    .then(res => { itemsData.value = res.data })
    .finally(() => itemsLoading.value = false)
}

function handleAddItem() {
  isEditItem.value = false
  Object.assign(itemForm, { id: null, itemId: null, limitValue: null, limitType: '', remark: '' })
  itemFormVisible.value = true
}

function handleEditItem(row) {
  isEditItem.value = true
  Object.assign(itemForm, {
    id: row.id, itemId: row.itemId, limitValue: row.limitValue,
    limitType: row.limitType, remark: row.remark
  })
  itemFormVisible.value = true
}

function handleItemSubmit() {
  itemFormRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEditItem.value ? updateStandardItem : addStandardItem
    const data = { ...itemForm }
    if (!isEditItem.value) data.standardId = currentStandardId.value
    api(data).then(() => {
      ElMessage.success(isEditItem.value ? '更新成功' : '添加成功')
      itemFormVisible.value = false
      loadItems()
    }).finally(() => submitting.value = false)
  })
}

function handleDeleteItem(row) {
  ElMessageBox.confirm('确定删除该限值记录吗？', '提示', { type: 'warning' })
    .then(() => deleteStandardItem(row.id).then(() => { ElMessage.success('删除成功'); loadItems() }))
    .catch(() => {})
}

function resetItemForm() {
  Object.assign(itemForm, { id: null, itemId: null, limitValue: null, limitType: '', remark: '' })
  itemFormRef.value?.resetFields()
}

onMounted(() => { fetchData(); loadAllItems() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; }
</style>
