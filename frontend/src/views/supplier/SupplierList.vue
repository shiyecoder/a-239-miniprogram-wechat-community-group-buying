<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.companyName" placeholder="搜索供应商名称" clearable style="width: 180px" @clear="loadData" />
      <el-select v-model="query.auditStatus" placeholder="审核状态" clearable style="width: 130px" @change="loadData">
        <el-option label="已通过" :value="1" />
        <el-option label="待审核" :value="0" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="companyName" label="供应商名称" min-width="130" />
      <el-table-column prop="contactName" label="联系人" min-width="90" />
      <el-table-column prop="contactPhone" label="联系电话" min-width="120" />
      <el-table-column prop="address" label="地址" min-width="180" show-overflow-tooltip />
      <el-table-column prop="businessLicense" label="营业执照" min-width="100">
        <template #default="{ row }">
          <el-image v-if="row.businessLicense" :src="row.businessLicense" style="width:40px;height:40px" fit="cover" :preview-src-list="[row.businessLicense]" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="{ 1: 'success', 0: 'warning', 2: 'danger' }[row.auditStatus]" size="small">{{ {1:'已通过',0:'待审核',2:'已拒绝'}[row.auditStatus] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除该供应商？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-model="dialogVisible" title="编辑供应商" width="520px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="供应商名称" prop="companyName">
          <el-input v-model="form.companyName" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="营业执照">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUpload" accept="image/*">
            <el-image v-if="form.businessLicense" :src="form.businessLicense" style="width:120px;height:90px;border-radius:4px" fit="cover" />
            <div v-else class="upload-placeholder">
              <el-icon><Plus /></el-icon>
              <span>上传</span>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()
const query = ref({ companyName: '', auditStatus: '', pageNum: 1, pageSize: 10 })
const form = ref({})
const rules = {
  companyName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入电话', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/supplier/list', { params: query.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
const openDialog = (row) => { form.value = { ...row }; dialogVisible.value = true }
const handleUpload = (res) => { if (res.code === 200) form.value.businessLicense = res.data }
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    await request.put('/supplier/update', form.value)
    ElMessage.success('更新成功')
    dialogVisible.value = false
    loadData()
  })
}
const handleDelete = async (id) => { await request.delete(`/supplier/${id}`); ElMessage.success('删除成功'); loadData() }
onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
.upload-placeholder { width: 120px; height: 90px; border: 1px dashed #d9d9d9; border-radius: 4px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #999; cursor: pointer; gap: 4px; }
.upload-placeholder:hover { border-color: #409eff; color: #409eff; }
</style>
