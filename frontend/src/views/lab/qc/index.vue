<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-select v-model="filterType" placeholder="质控类型" clearable style="width:140px" @change="fetchData">
          <el-option label="平行样" value="平行样" />
          <el-option label="加标回收" value="加标回收" />
          <el-option label="标准样品" value="标准样品" />
          <el-option label="空白" value="空白" />
        </el-select>
        <el-button type="success" @click="handleAdd">新增质控记录</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="qcType" label="质控类型" width="100" />
        <el-table-column prop="batchNo" label="批号" width="140" />
        <el-table-column prop="sampleId" label="样品" width="80" />
        <el-table-column prop="itemId" label="项目" width="80" />
        <el-table-column prop="qcValue" label="测定值" width="100" />
        <el-table-column prop="standardValue" label="标准值" width="100" />
        <el-table-column prop="recoveryRate" label="回收率(%)" width="110" />
        <el-table-column prop="isQualified" label="合格" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.isQualified !== null" :type="row.isQualified === 1 ? 'success' : 'danger'" size="small">
              {{ row.isQualified === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="analyst" label="分析人" width="100" />
        <el-table-column prop="testDate" label="测试日期" width="110" />
        <el-table-column label="操作" width="160" fixed="right">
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

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="质控类型" prop="qcType">
          <el-select v-model="form.qcType" style="width:100%">
            <el-option label="平行样" value="平行样" />
            <el-option label="加标回收" value="加标回收" />
            <el-option label="标准样品" value="标准样品" />
            <el-option label="空白" value="空白" />
          </el-select>
        </el-form-item>
        <el-form-item label="批号">
          <el-input v-model="form.batchNo" />
        </el-form-item>
        <el-form-item label="样品">
          <el-select v-model="form.sampleId" style="width:100%" clearable filterable>
            <el-option v-for="s in sampleList" :key="s.id" :label="s.sampleCode" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="监测项目">
          <el-select v-model="form.itemId" style="width:100%" clearable filterable>
            <el-option v-for="it in itemList" :key="it.id" :label="it.itemName" :value="it.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="测定值">
          <el-input-number v-model="form.qcValue" :precision="6" :step="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="标准值">
          <el-input-number v-model="form.standardValue" :precision="6" :step="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="回收率(%)">
          <el-input-number v-model="form.recoveryRate" :precision="4" :step="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="是否合格">
          <el-switch v-model="form.isQualified" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="分析人">
          <el-input v-model="form.analyst" />
        </el-form-item>
        <el-form-item label="测试日期">
          <el-date-picker v-model="form.testDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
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
import { getQcPage, createQc, updateQc, deleteQc } from '../../../api/qc'
import { getRecordPage } from '../../../api/record'
import { getItemAll } from '../../../api/item'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filterType = ref('')

const sampleList = ref([])
const itemList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, qcType: '', batchNo: '', sampleId: null, itemId: null,
  qcValue: null, standardValue: null, recoveryRate: null,
  isQualified: 1, analyst: '', testDate: ''
})
const formRules = {
  qcType: [{ required: true, message: '请选择质控类型', trigger: 'change' }]
}

function fetchData() {
  loading.value = true
  getQcPage({ pageNum: pageNum.value, pageSize: pageSize.value, qcType: filterType.value })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function loadReferences() {
  getRecordPage({ pageNum: 1, pageSize: 999 }).then(res => { sampleList.value = res.data.records })
  getItemAll().then(res => { itemList.value = res.data })
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增质控记录'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑质控记录'
  Object.assign(form, {
    id: row.id, qcType: row.qcType, batchNo: row.batchNo,
    sampleId: row.sampleId, itemId: row.itemId,
    qcValue: row.qcValue, standardValue: row.standardValue,
    recoveryRate: row.recoveryRate, isQualified: row.isQualified != null ? row.isQualified : 1,
    analyst: row.analyst, testDate: row.testDate
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateQc : createQc
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该质控记录吗？', '提示', { type: 'warning' })
    .then(() => deleteQc(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, qcType: '', batchNo: '', sampleId: null, itemId: null, qcValue: null, standardValue: null, recoveryRate: null, isQualified: 1, analyst: '', testDate: '' })
  formRef.value?.resetFields()
}

onMounted(() => { fetchData(); loadReferences() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
