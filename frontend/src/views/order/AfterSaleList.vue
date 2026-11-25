<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.orderNo" placeholder="搜索订单号" clearable style="width: 180px" @clear="loadData" />
      <el-select v-model="query.status" placeholder="售后状态" clearable style="width: 130px" @change="loadData">
        <el-option label="待处理" :value="0" />
        <el-option label="已同意" :value="1" />
        <el-option label="已拒绝" :value="2" />
        <el-option label="已完成" :value="3" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading" class="data-table">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="orderNo" label="订单号" min-width="170" />
      <el-table-column prop="username" label="申请人" min-width="80" />
      <el-table-column prop="type" label="类型" min-width="80">
        <template #default="{ row }">
          <el-tag :type="row.type === 1 ? 'danger' : 'warning'" size="small">{{ {1:'退款',2:'退货退款'}[row.type] || '退款' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" min-width="180" show-overflow-tooltip />
      <el-table-column prop="amount" label="金额(元)" min-width="90" />
      <el-table-column prop="status" label="状态" min-width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="afterSaleStatusType(row.status)" size="small">{{ {0:'待处理',1:'已同意',2:'已拒绝',3:'已完成'}[row.status] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 0">
            <el-button type="success" link size="small" @click="handleAudit(row, 1)">同意</el-button>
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
const query = ref({ orderNo: '', status: '', pageNum: 1, pageSize: 10 })
const rejectVisible = ref(false)
const rejectReason = ref('')
const currentRow = ref(null)

const afterSaleStatusType = (s) => ({ 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }[s] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/aftersale/list', { params: query.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const handleAudit = async (row, status) => {
  row.status = status
  await request.put('/aftersale/handle', row)
  ElMessage.success('处理成功')
  loadData()
}

const openReject = (row) => {
  currentRow.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}

const handleReject = async () => {
  if (!rejectReason.value.trim()) return ElMessage.warning('请输入拒绝原因')
  currentRow.value.status = 2
  currentRow.value.reply = rejectReason.value
  await request.put('/aftersale/handle', currentRow.value)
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
