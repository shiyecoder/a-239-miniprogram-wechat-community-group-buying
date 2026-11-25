<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.title" placeholder="搜索广告标题" clearable style="width: 180px" @clear="loadData" />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <el-button type="success" @click="openDialog()"><el-icon><Plus /></el-icon>新增</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="title" label="广告标题" min-width="150" />
      <el-table-column label="广告图片" width="100" align="center">
        <template #default="{ row }">
          <el-image v-if="row.image" :src="row.image" style="width:60px;height:36px;border-radius:4px" fit="cover" :preview-src-list="[row.image]" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="linkUrl" label="链接" min-width="180" show-overflow-tooltip />
      <el-table-column prop="sortOrder" label="排序" min-width="60" />
      <el-table-column prop="status" label="状态" min-width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-popconfirm title="确定删除该广告？" @confirm="handleDelete(row.id)">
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑广告' : '新增广告'" width="520px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入广告标题" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUpload" accept="image/*">
            <el-image v-if="form.image" :src="form.image" style="width:200px;height:100px;border-radius:6px" fit="cover" />
            <div v-else class="upload-placeholder" style="width:200px;height:100px">
              <el-icon><Plus /></el-icon><span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="链接">
          <el-input v-model="form.linkUrl" placeholder="请输入跳转链接" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
const query = ref({ title: '', pageNum: 1, pageSize: 10 })
const form = ref({})
const rules = { title: [{ required: true, message: '请输入标题', trigger: 'blur' }] }

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/ad/list', { params: query.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
const openDialog = (row) => {
  form.value = row ? { ...row } : { title: '', image: '', linkUrl: '', sortOrder: 0, status: 1 }
  dialogVisible.value = true
}
const handleUpload = (res) => { if (res.code === 200) form.value.image = res.data }
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) { await request.put('/ad/update', form.value); ElMessage.success('更新成功') }
    else { await request.post('/ad/add', form.value); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  })
}
const handleDelete = async (id) => { await request.delete(`/ad/${id}`); ElMessage.success('删除成功'); loadData() }
onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
.upload-placeholder { border: 1px dashed #d9d9d9; border-radius: 6px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #999; cursor: pointer; gap: 4px; }
.upload-placeholder:hover { border-color: #409eff; color: #409eff; }
</style>
