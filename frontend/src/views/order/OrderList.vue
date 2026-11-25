<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.orderNo" placeholder="搜索订单号" clearable style="width: 180px" @clear="loadData" />
      <el-select v-model="query.status" placeholder="订单状态" clearable style="width: 130px" @change="loadData">
        <el-option label="待付款" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="待自提" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
        <el-option label="退款中" :value="5" />
        <el-option label="待成团" :value="6" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading" class="data-table">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="orderNo" label="订单号" min-width="170" />
      <el-table-column prop="goodsName" label="商品名称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="username" label="买家" min-width="80" />
      <el-table-column prop="quantity" label="数量" min-width="60" />
      <el-table-column prop="totalAmount" label="总价(元)" min-width="90" />
      <el-table-column prop="leaderName" label="团长" min-width="80" />
      <el-table-column prop="status" label="状态" min-width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="orderStatusType(row.status)" size="small">{{ {0:'待付款',1:'待发货',2:'待自提',3:'已完成',4:'已取消',5:'退款中',6:'待成团'}[row.status] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="pickupCode" label="自提码" min-width="80" />
      <el-table-column prop="createTime" label="下单时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="viewDetail(row)">详情</el-button>
          <el-button v-if="row.status === 1" type="success" link size="small" @click="handleShip(row)">发货</el-button>
          <el-button v-if="row.status === 5" type="warning" link size="small" @click="handleRefund(row)">同意退款</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="550px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="orderStatusType(detail.status)" size="small">{{ {0:'待付款',1:'待发货',2:'待自提',3:'已完成',4:'已取消',5:'退款中',6:'待成团'}[detail.status] || '未知' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商品名称">{{ detail.goodsName }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ detail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="总价">¥{{ detail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="买家">{{ detail.username }}</el-descriptions-item>
        <el-descriptions-item label="团长">{{ detail.leaderName }}</el-descriptions-item>
        <el-descriptions-item label="自提码">{{ detail.pickupCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="自提地址" :span="2">{{ detail.pickupAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ $formatTime(detail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ $formatTime(detail.payTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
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
const detailVisible = ref(false)
const detail = ref({})
const query = ref({ orderNo: '', status: '', pageNum: 1, pageSize: 10 })

const orderStatusType = (s) => {
  const m = { 0: 'warning', 1: 'primary', 2: '', 3: 'success', 4: 'info', 5: 'danger', 6: 'warning' }
  return m[s] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/order/list', { params: query.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const viewDetail = async (row) => {
  const res = await request.get(`/order/${row.id}`)
  detail.value = res.data || row
  detailVisible.value = true
}

const handleShip = async (row) => {
  await request.put(`/order/ship/${row.id}`)
  ElMessage.success('发货成功')
  loadData()
}

const handleRefund = async (row) => {
  await request.put(`/order/updateStatus/${row.id}?status=4`)
  ElMessage.success('已同意退款')
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.page-container { background: #fff; border-radius: 8px; padding: 20px; }
.search-bar { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 16px; }
.pagination-bar { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
