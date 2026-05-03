<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索点位名称/编号" clearable style="width:200px"
          @keyup.enter="fetchData" />
        <el-select v-model="customerId" placeholder="所属客户" clearable style="width:180px" @change="fetchData">
          <el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="c.id" />
        </el-select>
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增点位</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="pointName" label="点位名称" min-width="140" />
        <el-table-column prop="pointCode" label="点位编号" width="120" />
        <el-table-column prop="pointType" label="点位类型" width="100" />
        <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
        <el-table-column prop="longitude" label="经度" width="120" />
        <el-table-column prop="latitude" label="纬度" width="120" />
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

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" @closed="resetForm">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="点位名称" prop="pointName">
          <el-input v-model="form.pointName" />
        </el-form-item>
        <el-form-item label="点位编号" prop="pointCode">
          <el-input v-model="form.pointCode" />
        </el-form-item>
        <el-form-item label="点位类型">
          <el-select v-model="form.pointType" style="width:100%">
            <el-option label="废水" value="废水" />
            <el-option label="废气" value="废气" />
            <el-option label="噪声" value="噪声" />
            <el-option label="土壤" value="土壤" />
            <el-option label="地下水" value="地下水" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input-number v-model="form.longitude" :precision="7" :step="0.001" style="width:100%" />
        </el-form-item>
        <el-form-item label="纬度">
          <el-input-number v-model="form.latitude" :precision="7" :step="0.001" style="width:100%" />
        </el-form-item>
        <el-form-item label="所属客户">
          <el-select v-model="form.customerId" style="width:100%" clearable>
            <el-option v-for="c in customerList" :key="c.id" :label="c.customerName" :value="c.id" />
          </el-select>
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
import { getPointPage, createPoint, updatePoint, deletePoint } from '../../../api/point'
import { getCustomerAll } from '../../../api/customer'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const customerId = ref(null)
const customerList = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  id: null, pointName: '', pointCode: '', pointType: '', address: '',
  longitude: null, latitude: null, customerId: null
})
const formRules = {
  pointName: [{ required: true, message: '请输入点位名称', trigger: 'blur' }],
  pointCode: [{ required: true, message: '请输入点位编号', trigger: 'blur' }]
}

function fetchData() {
  loading.value = true
  getPointPage({
    pageNum: pageNum.value, pageSize: pageSize.value,
    keyword: keyword.value, customerId: customerId.value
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

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增点位'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑点位'
  Object.assign(form, {
    id: row.id, pointName: row.pointName, pointCode: row.pointCode,
    pointType: row.pointType, address: row.address,
    longitude: row.longitude, latitude: row.latitude, customerId: row.customerId
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updatePoint : createPoint
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除点位「${row.pointName}」吗？`, '提示', { type: 'warning' })
    .then(() => deletePoint(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, pointName: '', pointCode: '', pointType: '', address: '', longitude: null, latitude: null, customerId: null })
  formRef.value?.resetFields()
}

onMounted(() => { fetchData(); loadCustomers() })
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; flex-wrap: wrap; }
</style>
