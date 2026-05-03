<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索分析人员" clearable style="width:200px"
          @keyup.enter="fetchData" />
        <el-select v-model="filterStatus" placeholder="结果状态" clearable style="width:140px" @change="fetchData">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="已提交" value="SUBMITTED" />
          <el-option label="已审核" value="REVIEWED" />
          <el-option label="已批准" value="APPROVED" />
        </el-select>
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增结果</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="sampleId" label="样品" width="80" />
        <el-table-column prop="itemId" label="项目" width="80" />
        <el-table-column prop="testValue" label="检测值" width="100" />
        <el-table-column prop="unit" label="单位" width="70" />
        <el-table-column prop="analyst" label="分析人" width="100" />
        <el-table-column prop="analysisDate" label="分析日期" width="110" />
        <el-table-column prop="limitValue" label="标准限值" width="100" />
        <el-table-column prop="isQualified" label="达标" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.isQualified !== null" :type="row.isQualified === 1 ? 'success' : 'danger'" size="small">
              {{ row.isQualified === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="resultStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.resultStatus)">{{ statusLabel(row.resultStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" v-if="row.resultStatus === 'DRAFT'" type="primary" @click="updateStatus(row, 'SUBMITTED')">提交</el-button>
            <el-button size="small" v-if="row.resultStatus === 'SUBMITTED'" type="warning" @click="handleReview(row)">审核</el-button>
            <el-button size="small" v-if="row.resultStatus === 'REVIEWED'" type="success" @click="updateStatus(row, 'APPROVED')">批准</el-button>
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
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="样品" prop="sampleId">
          <el-select v-model="form.sampleId" style="width:100%" filterable>
            <el-option v-for="s in sampleList" :key="s.id" :label="s.sampleCode + ' - ' + s.sampleName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="监测项目" prop="itemId">
          <el-select v-model="form.itemId" style="width:100%" filterable @change="onItemChange">
            <el-option v-for="it in itemList" :key="it.id" :label="it.itemName" :value="it.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="检测值" prop="testValue">
          <el-input-number v-model="form.testValue" :precision="6" :step="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="分析方法">
          <el-input v-model="form.analysisMethod" />
        </el-form-item>
        <el-form-item label="分析人">
          <el-input v-model="form.analyst" />
        </el-form-item>
        <el-form-item label="分析日期">
          <el-date-picker v-model="form.analysisDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="判定标准">
          <el-select v-model="form.standardId" style="width:100%" clearable @change="onStandardChange">
            <el-option v-for="s in standardList" :key="s.id" :label="s.standardName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标准限值">
          <el-input-number v-model="form.limitValue" :precision="6" :step="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="限值类型">
          <el-select v-model="form.limitType" style="width:100%" clearable>
            <el-option label="上限" value="上限" />
            <el-option label="下限" value="下限" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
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
import { getResultPage, createResult, updateResult, updateResultStatus, deleteResult } from '../../../api/result'
import { getRecordPage } from '../../../api/record'
import { getItemAll } from '../../../api/item'
import { getStandardAll } from '../../../api/standard'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const filterStatus = ref('')

const sampleList = ref([])
const itemList = ref([])
const standardList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, sampleId: null, itemId: null, testValue: null, unit: '',
  analysisMethod: '', analyst: '', analysisDate: '',
  standardId: null, limitValue: null, limitType: '', remark: ''
})
const formRules = {
  sampleId: [{ required: true, message: '请选择样品', trigger: 'change' }],
  itemId: [{ required: true, message: '请选择监测项目', trigger: 'change' }],
  testValue: [{ required: true, message: '请输入检测值', trigger: 'blur' }]
}

function fetchData() {
  loading.value = true
  getResultPage({
    pageNum: pageNum.value, pageSize: pageSize.value,
    keyword: keyword.value, resultStatus: filterStatus.value
  })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function loadReferences() {
  getRecordPage({ pageNum: 1, pageSize: 999 }).then(res => { sampleList.value = res.data.records })
  getItemAll().then(res => { itemList.value = res.data })
  getStandardAll().then(res => { standardList.value = res.data })
}

function onItemChange(itemId) {
  const item = itemList.value.find(i => i.id === itemId)
  if (item) {
    form.unit = item.unit
    form.analysisMethod = item.analysisMethod
  }
}

function onStandardChange(standardId) {
  if (!standardId) return
  // Could load standard items to fill limit info
}

function statusType(status) {
  return { DRAFT: 'info', SUBMITTED: 'primary', REVIEWED: 'warning', APPROVED: 'success' }[status] || 'info'
}

function statusLabel(status) {
  return { DRAFT: '草稿', SUBMITTED: '已提交', REVIEWED: '已审核', APPROVED: '已批准' }[status] || status
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增检测结果'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑检测结果'
  Object.assign(form, {
    id: row.id, sampleId: row.sampleId, itemId: row.itemId,
    testValue: row.testValue, unit: row.unit, analysisMethod: row.analysisMethod,
    analyst: row.analyst, analysisDate: row.analysisDate,
    standardId: row.standardId, limitValue: row.limitValue, remark: row.remark
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateResult : createResult
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function updateStatus(row, newStatus) {
  const labels = { SUBMITTED: '提交', APPROVED: '批准' }
  ElMessageBox.confirm(`确定${labels[newStatus]}该检测结果吗？`, '提示', { type: 'warning' })
    .then(() => updateResultStatus(row.id, { resultStatus: newStatus })
      .then(() => { ElMessage.success(`${labels[newStatus]}成功`); fetchData() }))
    .catch(() => {})
}

function handleReview(row) {
  ElMessageBox.prompt('请输入审核意见', '审核', { inputType: 'textarea' })
    .then(({ value }) => updateResultStatus(row.id, { resultStatus: 'REVIEWED', reviewer: row.analyst, reviewOpinion: value || '' })
      .then(() => { ElMessage.success('审核成功'); fetchData() }))
    .catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该检测结果吗？', '提示', { type: 'warning' })
    .then(() => deleteResult(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, sampleId: null, itemId: null, testValue: null, unit: '', analysisMethod: '', analyst: '', analysisDate: '', standardId: null, limitValue: null, limitType: '', remark: '' })
  formRef.value?.resetFields()
}

onMounted(() => { fetchData(); loadReferences() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
