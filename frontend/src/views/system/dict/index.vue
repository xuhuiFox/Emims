<template>
  <div class="page-container">
    <el-card>
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane label="字典类型" name="type">
          <div class="search-bar">
            <el-input v-model="typeKeyword" placeholder="搜索字典名称/编码" clearable style="width:240px"
              @keyup.enter="fetchTypeData" />
            <el-button type="primary" @click="fetchTypeData">搜索</el-button>
            <el-button type="success" @click="handleTypeAdd">新增类型</el-button>
          </div>
          <el-table :data="typeData" border stripe v-loading="typeLoading" style="margin-top:15px">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="dictName" label="字典名称" width="150" />
            <el-table-column prop="dictCode" label="字典编码" width="150" />
            <el-table-column prop="createTime" label="创建时间" width="170" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" type="primary" @click="viewDictData(row)">数据项</el-button>
                <el-button size="small" @click="handleTypeEdit(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleTypeDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="typePageNum" v-model:page-size="typePageSize"
            :total="typeTotal" :page-sizes="[10,20,50]" layout="total,sizes,prev,pager,next"
            style="margin-top:15px;justify-content:flex-end" @change="fetchTypeData"
          />
        </el-tab-pane>
        <el-tab-pane label="字典数据" name="data" v-if="currentDictCode">
          <div class="search-bar">
            <span style="font-weight:bold">当前字典: {{ currentDictCode }}</span>
            <el-button type="success" @click="handleDataAdd">新增数据</el-button>
            <el-button @click="activeTab = 'type'">返回类型</el-button>
          </div>
          <el-table :data="dataList" border stripe style="margin-top:15px">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="dictLabel" label="标签" width="150" />
            <el-table-column prop="dictValue" label="值" width="150" />
            <el-table-column prop="sortOrder" label="排序" width="80" />
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button size="small" @click="handleDataEdit(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleDataDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- Dict Type Dialog -->
    <el-dialog :title="typeDialogTitle" v-model="typeDialogVisible" width="450px" @closed="resetTypeForm">
      <el-form :model="typeForm" :rules="typeRules" ref="typeFormRef" label-width="80px">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="typeForm.dictName" />
        </el-form-item>
        <el-form-item label="字典编码" prop="dictCode">
          <el-input v-model="typeForm.dictCode" :disabled="typeIsEdit" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTypeSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- Dict Data Dialog -->
    <el-dialog :title="dataDialogTitle" v-model="dataDialogVisible" width="450px" @closed="resetDataForm">
      <el-form :model="dataForm" :rules="dataRules" ref="dataFormRef" label-width="80px">
        <el-form-item label="标签" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" />
        </el-form-item>
        <el-form-item label="值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dataForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleDataSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDictTypePage, createDictType, updateDictType, deleteDictType,
         getDictData, createDictData, updateDictData, deleteDictData } from '../../../api/dict'

const activeTab = ref('type')
const currentDictCode = ref('')
const submitting = ref(false)

// Type
const typeLoading = ref(false)
const typeData = ref([])
const typeTotal = ref(0)
const typePageNum = ref(1)
const typePageSize = ref(10)
const typeKeyword = ref('')

const typeDialogVisible = ref(false)
const typeDialogTitle = ref('')
const typeIsEdit = ref(false)
const typeFormRef = ref()
const typeForm = reactive({ id: null, dictName: '', dictCode: '' })
const typeRules = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictCode: [{ required: true, message: '请输入字典编码', trigger: 'blur' }]
}

// Data
const dataList = ref([])
const dataDialogVisible = ref(false)
const dataDialogTitle = ref('')
const dataIsEdit = ref(false)
const dataFormRef = ref()
const dataForm = reactive({ id: null, dictLabel: '', dictValue: '', sortOrder: 0 })
const dataRules = {
  dictLabel: [{ required: true, message: '请输入标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入值', trigger: 'blur' }]
}

function fetchTypeData() {
  typeLoading.value = true
  getDictTypePage({ pageNum: typePageNum.value, pageSize: typePageSize.value, keyword: typeKeyword.value })
    .then(res => {
      typeData.value = res.data.records
      typeTotal.value = res.data.total
    })
    .finally(() => typeLoading.value = false)
}

function handleTypeAdd() {
  typeIsEdit.value = false
  typeDialogTitle.value = '新增字典类型'
  resetTypeForm()
  typeDialogVisible.value = true
}

function handleTypeEdit(row) {
  typeIsEdit.value = true
  typeDialogTitle.value = '编辑字典类型'
  Object.assign(typeForm, { id: row.id, dictName: row.dictName, dictCode: row.dictCode })
  typeDialogVisible.value = true
}

function handleTypeSubmit() {
  typeFormRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = typeIsEdit.value ? updateDictType : createDictType
    api(typeForm).then(() => {
      ElMessage.success(typeIsEdit.value ? '更新成功' : '创建成功')
      typeDialogVisible.value = false
      fetchTypeData()
    }).finally(() => submitting.value = false)
  })
}

function handleTypeDelete(row) {
  ElMessageBox.confirm(`确定删除字典类型「${row.dictName}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteDictType(row.id).then(() => { ElMessage.success('删除成功'); fetchTypeData() }))
    .catch(() => {})
}

function resetTypeForm() {
  Object.assign(typeForm, { id: null, dictName: '', dictCode: '' })
  typeFormRef.value?.resetFields()
}

function viewDictData(row) {
  currentDictCode.value = row.dictCode
  activeTab.value = 'data'
  getDictData(row.dictCode).then(res => { dataList.value = res.data })
}

function handleDataAdd() {
  dataIsEdit.value = false
  dataDialogTitle.value = '新增字典数据'
  resetDataForm()
  dataDialogVisible.value = true
}

function handleDataEdit(row) {
  dataIsEdit.value = true
  dataDialogTitle.value = '编辑字典数据'
  Object.assign(dataForm, { id: row.id, dictLabel: row.dictLabel, dictValue: row.dictValue, sortOrder: row.sortOrder })
  dataDialogVisible.value = true
}

function handleDataSubmit() {
  dataFormRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = dataIsEdit.value ? updateDictData : createDictData
    const payload = { ...dataForm, dictCode: currentDictCode.value }
    api(payload).then(() => {
      ElMessage.success(dataIsEdit.value ? '更新成功' : '创建成功')
      dataDialogVisible.value = false
      viewDictData({ dictCode: currentDictCode.value })
    }).finally(() => submitting.value = false)
  })
}

function handleDataDelete(row) {
  ElMessageBox.confirm(`确定删除数据项「${row.dictLabel}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteDictData(row.id).then(() => {
      ElMessage.success('删除成功')
      viewDictData({ dictCode: currentDictCode.value })
    }))
    .catch(() => {})
}

function resetDataForm() {
  Object.assign(dataForm, { id: null, dictLabel: '', dictValue: '', sortOrder: 0 })
  dataFormRef.value?.resetFields()
}

function onTabChange(tab) {
  if (tab === 'type') {
    currentDictCode.value = ''
  }
}

onMounted(fetchTypeData)
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; align-items: center; margin-bottom: 10px; }
</style>
