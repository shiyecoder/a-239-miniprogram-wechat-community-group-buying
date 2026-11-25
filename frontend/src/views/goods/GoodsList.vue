<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.goodsName" placeholder="搜索商品名称" clearable style="width: 180px" @clear="loadData" />
      <el-select v-model="query.categoryId" placeholder="选择分类" clearable style="width: 150px" @change="loadData">
        <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="选择状态" clearable style="width: 130px" @change="loadData">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
        <el-option label="待审核" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <el-button type="success" @click="openDialog()"><el-icon><Plus /></el-icon>新增</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading" class="data-table">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="goodsName" label="商品名称" min-width="140" />
      <el-table-column label="图片" width="80" align="center">
        <template #default="{ row }">
          <el-image :src="row.mainImage" style="width:50px;height:50px;border-radius:4px" fit="cover" v-if="row.mainImage" :preview-src-list="[row.mainImage]" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" min-width="80" />
      <el-table-column prop="price" label="价格(元)" min-width="90" />
      <el-table-column prop="groupPrice" label="团购价(元)" min-width="100" />
      <el-table-column prop="stock" label="库存" min-width="70" />
      <el-table-column prop="sales" label="销量" min-width="70" />
      <el-table-column prop="supplierName" label="供应商" min-width="100" />
      <el-table-column prop="status" label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ {1: '上架', 0: '下架', 2: '待审核'}[row.status] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="row.status === 1" type="warning" link size="small" @click="toggleStatus(row)">下架</el-button>
          <el-button v-if="row.status === 0" type="success" link size="small" @click="toggleStatus(row)">上架</el-button>
          <el-popconfirm title="确定删除该商品？" @confirm="handleDelete(row.id)">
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '新增商品'" width="600px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="form.supplierId" placeholder="请选择供应商" style="width: 100%">
            <el-option v-for="s in suppliers" :key="s.id" :label="s.nickname || s.username" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="原价" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="团购价" prop="groupPrice">
              <el-input-number v-model="form.groupPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="如：斤、件、盒" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="成团人数">
              <el-input-number v-model="form.groupNum" :min="0" style="width: 100%" placeholder="0表示非拼团" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="拼团时限">
              <el-input-number v-model="form.groupHours" :min="1" style="width: 100%" placeholder="小时" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUpload" accept="image/*">
            <el-image v-if="form.mainImage" :src="form.mainImage" style="width:120px;height:120px;border-radius:6px" fit="cover" />
            <div v-else class="upload-placeholder">
              <el-icon><Plus /></el-icon>
              <span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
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
const categories = ref([])
const suppliers = ref([])
const query = ref({ goodsName: '', categoryId: '', status: '', pageNum: 1, pageSize: 10 })
const form = ref({})

const rules = {
  goodsName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  groupPrice: [{ required: true, message: '请输入团购价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const statusType = (s) => ({ 1: 'success', 0: 'info', 2: 'warning' }[s] || '')

const loadCategories = async () => {
  const res = await request.get('/category/all')
  categories.value = res.data || []
}

const loadSuppliers = async () => {
  const res = await request.get('/user/list', { params: { userType: 3, pageNum: 1, pageSize: 999 } })
  suppliers.value = res.data.list || res.data || []
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/goods/list', { params: query.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const openDialog = (row) => {
  form.value = row ? { ...row } : { goodsName: '', categoryId: '', supplierId: '', price: 0, groupPrice: 0, stock: 0, unit: '', groupNum: 2, groupHours: 24, mainImage: '', description: '' }
  dialogVisible.value = true
}

const handleUpload = (res) => {
  if (res.code === 200) {
    form.value.mainImage = res.data
  }
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (form.value.id) {
      await request.put('/goods/update', form.value)
      ElMessage.success('更新成功')
    } else {
      await request.post('/goods/add', form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  })
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  await request.put(`/goods/toggleStatus/${row.id}?status=${newStatus}`)
  ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  loadData()
}

const handleDelete = async (id) => {
  await request.delete(`/goods/${id}`)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => { loadCategories(); loadSuppliers(); loadData() })
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
.upload-placeholder { width: 120px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 6px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #999; cursor: pointer; gap: 6px; }
.upload-placeholder:hover { border-color: #409eff; color: #409eff; }
</style>
