<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索报告编号" clearable style="width:200px"
          @keyup.enter="fetchData" />
        <el-select v-model="filterStatus" placeholder="报告状态" clearable style="width:140px" @change="fetchData">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="审核中" value="REVIEWING" />
          <el-option label="已批准" value="APPROVED" />
          <el-option label="已签发" value="ISSUED" />
        </el-select>
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">生成报告</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="reportNo" label="报告编号" width="170" />
        <el-table-column prop="reportType" label="报告类型" width="120" />
        <el-table-column prop="taskId" label="关联任务" width="80" />
        <el-table-column prop="compiler" label="编制人" width="90" />
        <el-table-column prop="compileDate" label="编制日期" width="110" />
        <el-table-column prop="reviewer" label="审核人" width="90" />
        <el-table-column prop="approver" label="签发人" width="90" />
        <el-table-column prop="reportStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.reportStatus)">{{ statusLabel(row.reportStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" v-if="row.reportStatus === 'DRAFT'" type="primary" @click="updateStatus(row, 'REVIEWING')">提交审核</el-button>
            <el-button size="small" v-if="row.reportStatus === 'REVIEWING'" type="warning" @click="handleApprove(row)">批准</el-button>
            <el-button size="small" v-if="row.reportStatus === 'APPROVED'" type="success" @click="updateStatus(row, 'ISSUED')">签发</el-button>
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
        <el-form-item label="关联任务" prop="taskId">
          <el-select v-model="form.taskId" style="width:100%" filterable>
            <el-option v-for="t in taskList" :key="t.id" :label="t.taskName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="委托单位">
          <el-select v-model="form.customerId" style="width:100%" clearable>
            <el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="报告类型" prop="reportType">
          <el-select v-model="form.reportType" style="width:100%">
            <el-option label="监测报告" value="监测报告" />
            <el-option label="验收报告" value="验收报告" />
            <el-option label="比对报告" value="比对报告" />
          </el-select>
        </el-form-item>
        <el-form-item label="编制人">
          <el-input v-model="form.compiler" />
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
import { getReportPage, createReport, updateReportStatus, deleteReport } from '../../../api/report'
import { getTaskAll } from '../../../api/task'
import { getCustomerAll } from '../../../api/customer'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const filterStatus = ref('')

const taskList = ref([])
const customerList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const form = reactive({
  taskId: null, customerId: null, reportType: '', compiler: ''
})
const formRules = {
  taskId: [{ required: true, message: '请选择关联任务', trigger: 'change' }],
  reportType: [{ required: true, message: '请选择报告类型', trigger: 'change' }]
}

function fetchData() {
  loading.value = true
  getReportPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value, reportStatus: filterStatus.value })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function loadReferences() {
  getTaskAll().then(res => { taskList.value = res.data })
  getCustomerAll().then(res => { customerList.value = res.data })
}

function statusType(status) {
  return { DRAFT: 'info', REVIEWING: 'warning', APPROVED: 'primary', ISSUED: 'success' }[status] || 'info'
}

function statusLabel(status) {
  return { DRAFT: '草稿', REVIEWING: '审核中', APPROVED: '已批准', ISSUED: '已签发' }[status] || status
}

function handleAdd() {
  dialogTitle.value = '生成报告'
  Object.assign(form, { taskId: null, customerId: null, reportType: '', compiler: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑报告'
  Object.assign(form, { id: row.id, taskId: row.taskId, customerId: row.customerId, reportType: row.reportType, compiler: row.compiler })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = form.id ? createReport : createReport
    api(form).then(() => {
      ElMessage.success('报告生成成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function updateStatus(row, newStatus) {
  const labels = { REVIEWING: '提交审核', ISSUED: '签发' }
  ElMessageBox.confirm(`确定${labels[newStatus]}该报告吗？`, '提示', { type: 'warning' })
    .then(() => updateReportStatus(row.id, { reportStatus: newStatus })
      .then(() => { ElMessage.success(`${labels[newStatus]}成功`); fetchData() }))
    .catch(() => {})
}

function handleApprove(row) {
  ElMessageBox.prompt('请输入批准意见', '批准报告', { inputType: 'textarea' })
    .then(({ value }) => updateReportStatus(row.id, { reportStatus: 'APPROVED', approver: row.compiler })
      .then(() => { ElMessage.success('批准成功'); fetchData() }))
    .catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除报告「${row.reportNo}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteReport(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, taskId: null, customerId: null, reportType: '', compiler: '' })
  formRef.value?.resetFields()
}

onMounted(() => { fetchData(); loadReferences() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
