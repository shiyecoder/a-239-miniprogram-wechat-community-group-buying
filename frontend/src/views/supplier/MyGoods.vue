<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.goodsName" placeholder="搜索商品名称" clearable style="width: 180px" @clear="loadData" />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="loadData">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
        <el-option label="待审核" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <el-button type="success" @click="openDialog()"><el-icon><Plus /></el-icon>发布商品</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="goodsName" label="商品名称" min-width="140" />
      <el-table-column label="图片" width="80" align="center">
        <template #default="{ row }">
          <el-image v-if="row.mainImage" :src="row.mainImage" style="width:50px;height:50px;border-radius:4px" fit="cover" :preview-src-list="[row.mainImage]" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" min-width="80" />
      <el-table-column prop="price" label="价格(元)" min-width="90" />
      <el-table-column prop="groupPrice" label="团购价(元)" min-width="100" />
      <el-table-column prop="stock" label="库存" min-width="70" />
      <el-table-column prop="sales" label="销量" min-width="70" />
      <el-table-column prop="status" label="状态" min-width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="{ 1: 'success', 0: 'info', 2: 'warning' }[row.status]" size="small">{{ {1: '上架', 0: '下架', 2: '待审核'}[row.status] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '发布商品'" width="600px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="商品名称" prop="goodsName">
          <el-input v-model="form.goodsName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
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
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="如：斤、件" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片">
          <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleUpload" accept="image/*">
            <el-image v-if="form.mainImage" :src="form.mainImage" style="width:120px;height:120px;border-radius:6px" fit="cover" />
            <div v-else class="upload-placeholder">
              <el-icon><Plus /></el-icon><span>上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()
const categories = ref([])
const query = ref({ goodsName: '', status: '', pageNum: 1, pageSize: 10 })
const form = ref({})
const rules = {
  goodsName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  groupPrice: [{ required: true, message: '请输入团购价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const user = computed(() => {
  const u = sessionStorage.getItem('user')
  return u ? JSON.parse(u) : {}
})

const loadCategories = async () => {
  const res = await request.get('/category/all')
  categories.value = res.data || []
}

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query.value, supplierId: user.value.id }
    const res = await request.get('/goods/list', { params })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const openDialog = (row) => {
  form.value = row ? { ...row } : { goodsName: '', categoryId: '', price: 0, groupPrice: 0, stock: 0, unit: '', mainImage: '', description: '', supplierId: user.value.id }
  dialogVisible.value = true
}
const handleUpload = (res) => { if (res.code === 200) form.value.mainImage = res.data }
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    if (!form.value.supplierId) form.value.supplierId = user.value.id
    if (form.value.id) { await request.put('/goods/update', form.value); ElMessage.success('更新成功') }
    else { form.value.status = 2; await request.post('/goods/add', form.value); ElMessage.success('发布成功，等待管理员审核') }
    dialogVisible.value = false; loadData()
  })
}
const handleDelete = async (id) => { await request.delete(`/goods/${id}`); ElMessage.success('删除成功'); loadData() }
onMounted(() => { loadCategories(); loadData() })
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
.upload-placeholder { width: 120px; height: 120px; border: 1px dashed #d9d9d9; border-radius: 6px; display: flex; flex-direction: column; align-items: center; justify-content: center; color: #999; cursor: pointer; gap: 6px; }
.upload-placeholder:hover { border-color: #409eff; color: #409eff; }
</style>
