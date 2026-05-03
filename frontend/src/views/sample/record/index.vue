<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索样品编号/名称" clearable style="width:200px"
          @keyup.enter="fetchData" />
        <el-select v-model="filterStatus" placeholder="样品状态" clearable style="width:140px" @change="fetchData">
          <el-option label="已采集" value="COLLECTED" />
          <el-option label="已接收" value="RECEIVED" />
          <el-option label="检测中" value="TESTING" />
          <el-option label="已完成" value="DONE" />
        </el-select>
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增样品</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="sampleCode" label="样品编号" width="170" />
        <el-table-column prop="sampleName" label="样品名称" min-width="150" />
        <el-table-column prop="sampleType" label="样品类型" width="100" />
        <el-table-column prop="taskId" label="所属任务" width="80" />
        <el-table-column prop="samplingDate" label="采样时间" width="160" />
        <el-table-column prop="collector" label="采样人" width="100" />
        <el-table-column prop="sampleStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.sampleStatus)">{{ statusLabel(row.sampleStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" v-if="row.sampleStatus === 'COLLECTED'" type="primary" @click="handleReceive(row)">接收</el-button>
            <el-button size="small" v-if="row.sampleStatus === 'RECEIVED'" type="warning" @click="updateSimpleStatus(row, 'TESTING')">检测中</el-button>
            <el-button size="small" v-if="row.sampleStatus === 'TESTING'" type="success" @click="updateSimpleStatus(row, 'DONE')">完成</el-button>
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
        <el-form-item label="样品名称" prop="sampleName">
          <el-input v-model="form.sampleName" />
        </el-form-item>
        <el-form-item label="样品类型">
          <el-select v-model="form.sampleType" style="width:100%">
            <el-option label="废水" value="废水" />
            <el-option label="废气" value="废气" />
            <el-option label="噪声" value="噪声" />
            <el-option label="土壤" value="土壤" />
            <el-option label="地下水" value="地下水" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属任务">
          <el-select v-model="form.taskId" style="width:100%" clearable @change="onTaskChange">
            <el-option v-for="t in taskList" :key="t.id" :label="t.taskName" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="采样点位">
          <el-select v-model="form.pointId" style="width:100%" clearable>
            <el-option v-for="p in filteredPoints" :key="p.id" :label="p.pointName" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="采样时间">
          <el-date-picker v-model="form.samplingDate" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="天气状况">
          <el-input v-model="form.weatherCondition" />
        </el-form-item>
        <el-form-item label="容器类型">
          <el-input v-model="form.containerType" />
        </el-form-item>
        <el-form-item label="保存剂">
          <el-input v-model="form.preservative" />
        </el-form-item>
        <el-form-item label="采样人">
          <el-input v-model="form.collector" />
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

    <!-- Receive Dialog -->
    <el-dialog title="接收样品" v-model="receiveDialogVisible" width="400px">
      <el-form :model="receiveForm" label-width="80px">
        <el-form-item label="接收人">
          <el-input v-model="receiveForm.receiver" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReceiveSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRecordPage, createRecord, updateRecord, updateRecordStatus, deleteRecord } from '../../../api/record'
import { getTaskAll } from '../../../api/task'
import { getPointAll } from '../../../api/point'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const filterStatus = ref('')

const taskList = ref([])
const pointList = ref([])
const taskPointMap = ref({})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, taskId: null, pointId: null, sampleName: '', sampleType: '',
  samplingDate: '', weatherCondition: '', containerType: '', preservative: '',
  collector: '', remark: ''
})
const formRules = {
  sampleName: [{ required: true, message: '请输入样品名称', trigger: 'blur' }]
}

const receiveDialogVisible = ref(false)
const receiveForm = reactive({ id: null, receiver: '' })
const currentRow = ref(null)

const filteredPoints = computed(() => {
  if (!form.taskId) return pointList.value
  // Filter by task's associated points
  const ids = taskPointMap.value[form.taskId] || []
  if (ids.length === 0) return pointList.value
  return pointList.value.filter(p => ids.includes(p.id))
})

function fetchData() {
  loading.value = true
  getRecordPage({
    pageNum: pageNum.value, pageSize: pageSize.value,
    keyword: keyword.value, sampleStatus: filterStatus.value
  })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function loadReferences() {
  Promise.all([
    getPointAll(),
    getTaskAll()
  ]).then(([points, tasks]) => {
    pointList.value = points.data
    taskList.value = tasks.data
    // Load task-point associations
    const promises = tasks.data.map(t =>
      import('../../../api/task').then(mod => mod.getTaskPoints(t.id))
        .then(res => { taskPointMap.value[t.id] = res.data.map(p => p.pointId) })
        .catch(() => {})
    )
    return Promise.all(promises)
  })
}

function onTaskChange(taskId) {
  form.pointId = null
}

function statusType(status) {
  return { COLLECTED: 'info', RECEIVED: 'primary', TESTING: 'warning', DONE: 'success' }[status] || 'info'
}

function statusLabel(status) {
  return { COLLECTED: '已采集', RECEIVED: '已接收', TESTING: '检测中', DONE: '已完成' }[status] || status
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增样品'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑样品'
  Object.assign(form, {
    id: row.id, taskId: row.taskId, pointId: row.pointId,
    sampleName: row.sampleName, sampleType: row.sampleType,
    samplingDate: row.samplingDate, weatherCondition: row.weatherCondition,
    containerType: row.containerType, preservative: row.preservative,
    collector: row.collector, remark: row.remark
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateRecord : createRecord
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleReceive(row) {
  currentRow.value = row
  receiveForm.id = row.id
  receiveForm.receiver = ''
  receiveDialogVisible.value = true
}

function handleReceiveSubmit() {
  if (!receiveForm.receiver) { ElMessage.warning('请输入接收人'); return }
  submitting.value = true
  updateRecordStatus(receiveForm.id, { sampleStatus: 'RECEIVED', receiver: receiveForm.receiver })
    .then(() => {
      ElMessage.success('接收成功')
      receiveDialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
}

function updateSimpleStatus(row, newStatus) {
  const labels = { TESTING: '检测中', DONE: '已完成' }
  ElMessageBox.confirm(`确定将样品「${row.sampleName}」状态变更为「${labels[newStatus]}」吗？`, '提示', { type: 'warning' })
    .then(() => updateRecordStatus(row.id, { sampleStatus: newStatus })
      .then(() => { ElMessage.success('状态更新成功'); fetchData() }))
    .catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除样品「${row.sampleName}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteRecord(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, taskId: null, pointId: null, sampleName: '', sampleType: '', samplingDate: '', weatherCondition: '', containerType: '', preservative: '', collector: '', remark: '' })
  formRef.value?.resetFields()
}

onMounted(() => { fetchData(); loadReferences() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
