<template>
  <div class="page-container">
    <el-card>
      <div class="search-bar">
        <el-input v-model="keyword" placeholder="搜索客户名称/编号" clearable style="width:240px"
          @keyup.enter="fetchData" />
        <el-button type="primary" @click="fetchData">搜索</el-button>
        <el-button type="success" @click="handleAdd">新增客户</el-button>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading" style="margin-top:15px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="customerName" label="客户名称" min-width="160" />
        <el-table-column prop="customerCode" label="客户编号" width="140" />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="140" />
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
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
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="form.customerName" />
        </el-form-item>
        <el-form-item label="客户编号">
          <el-input v-model="form.customerCode" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactPerson" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" :rows="2" />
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
import { getCustomerPage, createCustomer, updateCustomer, deleteCustomer } from '../../../api/customer'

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
  id: null, customerName: '', customerCode: '', contactPerson: '', contactPhone: '', address: '', remark: ''
})
const formRules = {
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }]
}

function fetchData() {
  loading.value = true
  getCustomerPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    .then(res => {
      tableData.value = res.data.records
      total.value = res.data.total
    })
    .finally(() => loading.value = false)
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增客户'
  resetForm()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑客户'
  Object.assign(form, {
    id: row.id, customerName: row.customerName, customerCode: row.customerCode,
    contactPerson: row.contactPerson, contactPhone: row.contactPhone,
    address: row.address, remark: row.remark
  })
  dialogVisible.value = true
}

function handleSubmit() {
  formRef.value.validate(valid => {
    if (!valid) return
    submitting.value = true
    const api = isEdit.value ? updateCustomer : createCustomer
    api(form).then(() => {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchData()
    }).finally(() => submitting.value = false)
  })
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定删除客户「${row.customerName}」吗？`, '提示', { type: 'warning' })
    .then(() => deleteCustomer(row.id).then(() => { ElMessage.success('删除成功'); fetchData() }))
    .catch(() => {})
}

function resetForm() {
  Object.assign(form, { id: null, customerName: '', customerCode: '', contactPerson: '', contactPhone: '', address: '', remark: '' })
  formRef.value?.resetFields()
}

onMounted(fetchData)
</script>

<style scoped>
.page-container { padding: 0; }
.search-bar { display: flex; gap: 10px; }
</style>
