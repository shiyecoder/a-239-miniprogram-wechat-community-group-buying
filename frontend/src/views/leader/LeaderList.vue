<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.realName" placeholder="搜索团长姓名" clearable style="width: 180px" @clear="loadData" />
      <el-select v-model="query.auditStatus" placeholder="审核状态" clearable style="width: 130px" @change="loadData">
        <el-option label="已通过" :value="1" />
        <el-option label="待审核" :value="0" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="realName" label="团长姓名" min-width="100" />
      <el-table-column prop="phone" label="联系电话" min-width="120" />
      <el-table-column prop="communityName" label="所属社区" min-width="130" />
      <el-table-column prop="pickupAddress" label="自提点地址" min-width="180" show-overflow-tooltip />
      <el-table-column prop="commissionRate" label="佣金比例(%)" min-width="100" />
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
          <el-popconfirm title="确定删除该团长？" @confirm="handleDelete(row.id)">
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

    <el-dialog v-model="dialogVisible" title="编辑团长" width="520px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="团长姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="所属社区">
          <el-input v-model="form.communityName" placeholder="请输入社区名称" />
        </el-form-item>
        <el-form-item label="自提点地址">
          <el-input v-model="form.pickupAddress" placeholder="请输入自提点地址" />
        </el-form-item>
        <el-form-item label="佣金比例(%)">
          <el-input-number v-model="form.commissionRate" :min="0" :max="100" :precision="1" style="width: 100%" />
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
const query = ref({ realName: '', auditStatus: '', pageNum: 1, pageSize: 10 })
const form = ref({})
const rules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/leader/list', { params: query.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}
const openDialog = (row) => { form.value = { ...row }; dialogVisible.value = true }
const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    await request.put('/leader/update', form.value)
    ElMessage.success('更新成功')
    dialogVisible.value = false
    loadData()
  })
}
const handleDelete = async (id) => { await request.delete(`/leader/${id}`); ElMessage.success('删除成功'); loadData() }
onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
