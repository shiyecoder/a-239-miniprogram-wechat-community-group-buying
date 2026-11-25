<template>
  <div class="page-container">
    <div class="search-bar">
      <el-select v-model="query.status" placeholder="拼团状态" clearable style="width: 140px" @change="loadData">
        <el-option label="拼团中" :value="0" />
        <el-option label="已成团" :value="1" />
        <el-option label="已失败" :value="2" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <el-button type="warning" @click="handleCheckExpired">处理过期拼团</el-button>
    </div>

    <el-table :data="tableData" stripe v-loading="loading" class="data-table">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column prop="goodsName" label="商品名称" min-width="160" show-overflow-tooltip />
      <el-table-column label="拼团进度" min-width="120" align="center">
        <template #default="{ row }">
          <el-progress :percentage="Math.round(row.currentNum / row.requiredNum * 100)" :stroke-width="14" :color="row.status === 1 ? '#67c23a' : row.status === 2 ? '#909399' : '#e6a23c'" />
          <span style="font-size:12px;color:#666">{{ row.currentNum }}/{{ row.requiredNum }}人</span>
        </template>
      </el-table-column>
      <el-table-column prop="requiredNum" label="成团人数" min-width="80" align="center" />
      <el-table-column prop="currentNum" label="当前人数" min-width="80" align="center" />
      <el-table-column label="状态" min-width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="{ 0: 'warning', 1: 'success', 2: 'info' }[row.status]" size="small">{{ {0:'拼团中',1:'已成团',2:'已失败'}[row.status] || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="过期时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.expireTime) }}</template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100" align="center" fixed="right">
        <template #default="{ row }">
          <el-popconfirm v-if="row.status === 0" title="确定关闭该拼团？" @confirm="handleClose(row)">
            <template #reference>
              <el-button type="danger" link size="small">关闭</el-button>
            </template>
          </el-popconfirm>
          <span v-else class="text-muted">-</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10,20,50]" :total="total" layout="total, sizes, prev, pager, next, jumper" @size-change="loadData" @current-change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = ref({ status: '', pageNum: 1, pageSize: 10 })

const loadData = async () => {
  loading.value = true
  try {
    const params = { ...query.value }
    if (params.status === '') delete params.status
    const res = await request.get('/group/list', { params })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally { loading.value = false }
}

const handleClose = async (row) => {
  await request.put(`/group/close/${row.id}`)
  ElMessage.success('已关闭拼团')
  loadData()
}

const handleCheckExpired = async () => {
  const res = await request.post('/group/checkExpired')
  ElMessage.success(res.msg || '处理完成')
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
