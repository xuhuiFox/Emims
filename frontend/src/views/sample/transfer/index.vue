<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-select v-model="filterSampleId" placeholder="选择样品" clearable style="width:200px" @change="fetchData">
          <el-option v-for="s in sampleList" :key="s.id" :label="s.sampleCode + ' - ' + s.sampleName" :value="s.id" />
        </el-select>
        <el-button type="success" @click="handleAdd">新增流转</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="sampleId" label="样品" width="180">
          <template #default="{ row }">{{ getSampleInfo(row.sampleId) }}</template>
        </el-table-column>
        <el-table-column label="移交" width="200">
          <template #default="{ row }">{{ row.fromUser }} → {{ row.toUser }}</template>
        </el-table-column>
        <el-table-column prop="transferTime" label="移交时间" width="160" />
        <el-table-column prop="transferStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.transferStatus === 'CONFIRMED' ? 'success' : 'warning'">
              {{ row.transferStatus === 'CONFIRMED' ? '已确认' : '待确认' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="confirmTime" label="确认时间" width="160" />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" v-if="row.transferStatus === 'PENDING'" @click="handleConfirm(row)">确认接收</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Create Dialog -->
    <el-dialog title="新增流转记录" v-model="dialogVisible" width="500px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="样品" prop="sampleId">
          <el-select v-model="form.sampleId" style="width:100%" filterable>
            <el-option v-for="s in sampleList" :key="s.id" :label="s.sampleCode + ' - ' + s.sampleName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="移交人" prop="fromUser">
          <el-input v-model="form.fromUser" />
        </el-form-item>
        <el-form-item label="接收人" prop="toUser">
          <el-input v-model="form.toUser" />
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
import { getTransferList, createTransfer, confirmTransfer } from '../../../api/transfer'
import { getRecordPage } from '../../../api/record'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const filterSampleId = ref(null)
const sampleList = ref([])

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({
  sampleId: null, fromUser: '', toUser: '', remark: ''
})
const formRules = {
  sampleId: [{ required: true, message: '请选择样品', trigger: 'change' }],
  fromUser: [{ required: true, message: '请输入移交人', trigger: 'blur' }],
  toUser: [{ required: true, message: '请输入接收人', trigger: 'blur' }]
}

function fetchData() {
  loading.value = true
  getTransferList({ sampleId: filterSampleId.value })
    .then(res => { tableData.value = res.data })
    .finally(() => loading.value = false)
}

function loadSamples() {
  getRecordPage({ pageNum: 1, pageSize: 999 })
    .then(res => { sampleList.value = res.data.records })
}

function getSampleInfo(id) {
  const s = sampleList.value.find(i => i.id === id)
  return s ? `${s.sampleCode} - ${s.sampleName}` : id
}

function handleAdd() {
  Object.assign(form, { sampleId: null, fromUser: '', toUser: '', remark: '' })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    createTransfer(form).then(() => {
      ElMessage.success('创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleConfirm(row) {
  ElMessageBox.confirm('确认接收该样品吗？', '提示', { type: 'warning' })
    .then(() => confirmTransfer(row.id)
      .then(() => { ElMessage.success('确认成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  formRef.value?.resetFields()
}

onMounted(() => { fetchData(); loadSamples() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
