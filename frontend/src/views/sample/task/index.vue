<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索任务名称/编号" clearable style="width:200px"
          @keyup.enter="fetchData" />
        <el-select v-model="taskStatus" placeholder="任务状态" clearable style="width:140px" @change="fetchData">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="已派发" value="ASSIGNED" />
          <el-option label="采样中" value="SAMPLING" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增任务</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="taskNo" label="任务编号" width="150" />
        <el-table-column prop="taskName" label="任务名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="customerId" label="委托单位" width="120">
          <template #default="{ row }">{{ getCustomerName(row.customerId) }}</template>
        </el-table-column>
        <el-table-column prop="taskType" label="任务类型" width="110" />
        <el-table-column prop="samplingDate" label="采样日期" width="110" />
        <el-table-column prop="samplers" label="采样人员" width="140" show-overflow-tooltip />
        <el-table-column prop="taskStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.taskStatus)">{{ statusLabel(row.taskStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" @click="handlePoints(row)">点位</el-button>
            <el-button size="small" v-if="row.taskStatus === 'DRAFT'" type="primary" @click="updateStatus(row, 'ASSIGNED')">派发</el-button>
            <el-button size="small" v-if="row.taskStatus === 'ASSIGNED'" type="warning" @click="updateStatus(row, 'SAMPLING')">开始采样</el-button>
            <el-button size="small" v-if="row.taskStatus === 'SAMPLING'" type="success" @click="updateStatus(row, 'COMPLETED')">完成</el-button>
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
        <el-form-item label="任务编号" prop="taskNo" v-if="!isEdit">
          <el-input v-model="form.taskNo" />
        </el-form-item>
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="form.taskName" />
        </el-form-item>
        <el-form-item label="委托单位">
          <el-select v-model="form.customerId" style="width:100%" clearable>
            <el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="form.taskType" style="width:100%">
            <el-option label="例行监测" value="例行监测" />
            <el-option label="委托监测" value="委托监测" />
            <el-option label="验收监测" value="验收监测" />
          </el-select>
        </el-form-item>
        <el-form-item label="采样日期">
          <el-date-picker v-model="form.samplingDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="采样人员">
          <el-input v-model="form.samplers" placeholder="多人用逗号分隔" />
        </el-form-item>
        <el-form-item label="关联点位">
          <el-select v-model="form.pointIds" multiple style="width:100%" placeholder="选择关联的监测点位">
            <el-option v-for="p in pointList" :key="p.id" :label="p.pointName" :value="p.id" />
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

    <!-- Points Dialog -->
    <el-dialog title="关联监测点位" v-model="pointsDialogVisible" width="600px">
      <template #header>
        <span>点位管理 - {{ currentTaskName }}</span>
      </template>
      <div style="margin-bottom:10px;display:flex;gap:10px">
        <el-select v-model="pointToAdd" placeholder="选择点位" style="width:200px">
          <el-option v-for="p in pointList" :key="p.id" :label="p.pointName" :value="p.id" />
        </el-select>
        <el-button type="primary" size="small" @click="handleAddPoint">添加</el-button>
      </div>
      <el-table :data="taskPoints" border stripe size="small" v-loading="pointsLoading">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="pointId" label="点位ID" width="80" />
        <el-table-column label="点位名称">
          <template #default="{ row }">{{ getPointName(row.pointId) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="handleRemovePoint(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTaskPage, createTask, updateTask, updateTaskStatus, deleteTask, getTaskPoints, addTaskPoints, removeTaskPoint } from '../../../api/task'
import { getCustomerAll } from '../../../api/customer'
import { getPointAll } from '../../../api/point'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const taskStatus = ref('')

const customerList = ref([])
const pointList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, taskNo: '', taskName: '', customerId: null, taskType: '',
  samplingDate: '', samplers: '', pointIds: [], remark: ''
})
const formRules = {
  taskNo: [{ required: true, message: '请输入任务编号', trigger: 'blur' }],
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }]
}

// Points dialog
const pointsDialogVisible = ref(false)
const pointsLoading = ref(false)
const taskPoints = ref([])
const currentTaskId = ref(null)
const currentTaskName = ref('')
const pointToAdd = ref(null)

function fetchData() {
  loading.value = true
  getTaskPage({
    pageNum: pageNum.value, pageSize: pageSize.value,
    keyword: keyword.value, taskStatus: taskStatus.value
  })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function loadCustomers() {
  getCustomerAll().then(res => { customerList.value = res.data })
}

function loadPoints() {
  getPointAll().then(res => { pointList.value = res.data })
}

function getCustomerName(id) {
  const c = customerList.value.find(i => i.id === id)
  return c ? c.customerName : id
}

function getPointName(id) {
  const p = pointList.value.find(i => i.id === id)
  return p ? p.pointName : id
}

function statusType(status) {
  return { DRAFT: 'info', ASSIGNED: 'primary', SAMPLING: 'warning', COMPLETED: 'success' }[status] || 'info'
}

function statusLabel(status) {
  return { DRAFT: '草稿', ASSIGNED: '已派发', SAMPLING: '采样中', COMPLETED: '已完成' }[status] || status
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增任务'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑任务'
  getTaskPoints(row.id).then(res => {
    const pointIds = res.data.map(p => p.pointId)
    Object.assign(form, {
      id: row.id, taskNo: row.taskNo, taskName: row.taskName,
      customerId: row.customerId, taskType: row.taskType,
      samplingDate: row.samplingDate, samplers: row.samplers,
      pointIds, remark: row.remark
    })
    dialogVisible.value = true
  })
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateTask : createTask
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function updateStatus(row, newStatus) {
  const labels = { ASSIGNED: '派发', SAMPLING: '开始采样', COMPLETED: '完成' }
  ElMessageBox.confirm(`确定${labels[newStatus]}任务「${row.taskName}」吗？`, '提示', { type: 'warning' })
    .then(() => updateTaskStatus(row.id, { taskStatus: newStatus })
      .then(() => { ElMessage.success(`${labels[newStatus]}成功`); fetchData() }))
    .catch(() => {})
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除任务「${row.taskName}」吗？关联的点位数据也将被删除。`, '提示', { type: 'warning' })
    .then(() => deleteTask(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, taskNo: '', taskName: '', customerId: null, taskType: '', samplingDate: '', samplers: '', pointIds: [], remark: '' })
  formRef.value?.resetFields()
}

// ---- Point Management ----
function handlePoints(row) {
  currentTaskId.value = row.id
  currentTaskName.value = row.taskName
  pointsDialogVisible.value = true
  loadTaskPoints()
}

function loadTaskPoints() {
  pointsLoading.value = true
  getTaskPoints(currentTaskId.value)
    .then(res => { taskPoints.value = res.data })
    .finally(() => pointsLoading.value = false)
}

function handleAddPoint() {
  if (!pointToAdd.value) { ElMessage.warning('请选择点位'); return }
  addTaskPoints(currentTaskId.value, [pointToAdd.value])
    .then(() => {
      ElMessage.success('添加成功')
      pointToAdd.value = null
      loadTaskPoints()
    })
}

function handleRemovePoint(row) {
  ElMessageBox.confirm('确定移除该点位吗？', '提示', { type: 'warning' })
    .then(() => removeTaskPoint(currentTaskId.value, row.pointId)
      .then(() => { ElMessage.success('移除成功'); loadTaskPoints() }))
    .catch(() => {})
}

onMounted(() => { fetchData(); loadCustomers(); loadPoints() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
