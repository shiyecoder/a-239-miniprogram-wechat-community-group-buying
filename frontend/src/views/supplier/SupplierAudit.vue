<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.companyName" placeholder="搜索供应商名称" clearable style="width: 180px" @clear="loadData" />
      <el-select v-model="query.auditStatus" placeholder="审核状态" clearable style="width: 130px" @change="loadData">
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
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
      <el-table-column label="状态" min-width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="{0:'warning',1:'success',2:'danger'}[row.auditStatus]" size="small">{{ {0:'待审核',1:'已通过',2:'已拒绝'}[row.auditStatus] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <template v-if="row.auditStatus === 0">
            <el-button type="success" link size="small" @click="handlePass(row)">通过</el-button>
            <el-button type="danger" link size="small" @click="openReject(row)">拒绝</el-button>
          </template>
          <span v-else class="text-muted">已处理</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-model="rejectVisible" title="拒绝原因" width="440px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="handleReject">确认拒绝</el-button>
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
const query = ref({ companyName: '', auditStatus: '', pageNum: 1, pageSize: 10 })
const rejectVisible = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query.value }
    if (params.auditStatus === '') params.auditStatus = undefined
    const res = await request.get('/supplier/list', { params })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const handlePass = async (row) => {
  await request.put(`/user/audit/${row.userId}?auditStatus=1`)
  ElMessage.success('已通过')
  loadData()
}

const openReject = (row) => {
  currentRow.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

const handleReject = async () => {
  if (!rejectReason.value.trim()) return ElMessage.warning('请输入拒绝原因')
  await request.put(`/user/audit/${currentRow.value.userId}?auditStatus=2&reason=${encodeURIComponent(rejectReason.value)}`)
  ElMessage.success('已拒绝')
  rejectVisible.value = false
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
.text-muted { color: #999; font-size: 13px; }
</style>
