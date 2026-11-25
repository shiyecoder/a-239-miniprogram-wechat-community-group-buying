<template>
  <div class="page-container">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #409eff;">
          <div class="stat-info">
            <div class="stat-label">商品总数</div>
            <div class="stat-value">{{ stats.goodsCount || 0 }}</div>
          </div>
          <el-icon class="stat-icon" style="color:#409eff"><Goods /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #67c23a;">
          <div class="stat-info">
            <div class="stat-label">订单总数</div>
            <div class="stat-value">{{ stats.orderCount || 0 }}</div>
          </div>
          <el-icon class="stat-icon" style="color:#67c23a"><ShoppingCart /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #e6a23c;">
          <div class="stat-info">
            <div class="stat-label">总销售额(元)</div>
            <div class="stat-value">{{ stats.totalSales || '0.00' }}</div>
          </div>
          <el-icon class="stat-icon" style="color:#e6a23c"><TrendCharts /></el-icon>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="border-left: 4px solid #f56c6c;">
          <div class="stat-info">
            <div class="stat-label">待发货</div>
            <div class="stat-value">{{ stats.pendingShip || 0 }}</div>
          </div>
          <el-icon class="stat-icon" style="color:#f56c6c"><Bell /></el-icon>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <div class="chart-card">
          <h4>近7天销售趋势</h4>
          <div ref="salesChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <h4>商品销量排行</h4>
          <div ref="goodsRankRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../../utils/request'

const stats = ref({})
const salesChartRef = ref()
const goodsRankRef = ref()
let charts = []

const user = computed(() => {
  const u = sessionStorage.getItem('user')
  return u ? JSON.parse(u) : {}
})

const initChart = (dom) => {
  const chart = echarts.init(dom)
  charts.push(chart)
  return chart
}

const loadStats = async () => {
  try {
    const res = await request.get(`/dashboard/supplierOverview/${user.value.id}`)
    stats.value = res.data || {}
  } catch (e) { console.error(e) }
}

const loadSalesChart = async () => {
  try {
    const res = await request.get(`/dashboard/supplierSales/${user.value.id}`)
    const data = res.data || []
    const chart = initChart(salesChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b}<br/>销售额: ¥{c}' },
      grid: { left: 60, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 11 } },
      yAxis: { type: 'value' },
      series: [{
        data: data.map(d => d.amount),
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(64,158,255,0.15)' },
        lineStyle: { color: '#409eff', width: 2 },
        itemStyle: { color: '#409eff' }
      }]
    })
  } catch (e) { console.error(e) }
}

const loadGoodsRank = async () => {
  try {
    const res = await request.get(`/dashboard/supplierGoodsRank/${user.value.id}`)
    const data = (res.data || []).slice(0, 8)
    const chart = initChart(goodsRankRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 80, right: 30, top: 10, bottom: 20 },
      xAxis: { type: 'value' },
      yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLabel: { fontSize: 11 } },
      series: [{
        type: 'bar',
        data: data.map(d => d.value).reverse(),
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#67c23a' },
            { offset: 1, color: '#b3e19d' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }]
    })
  } catch (e) { console.error(e) }
}

const handleResize = () => charts.forEach(c => c.resize())

onMounted(async () => {
  await loadStats()
  await nextTick()
  loadSalesChart()
  loadGoodsRank()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
  charts = []
})
</script>

<style scoped>
.stat-row { margin-bottom: 16px; }
.stat-card { background: #fff; border-radius: 8px; padding: 20px 24px; display: flex; align-items: center; justify-content: space-between; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.stat-label { font-size: 13px; color: #909399; margin-bottom: 8px; }
.stat-value { font-size: 26px; font-weight: 600; color: #303133; }
.stat-icon { font-size: 40px; opacity: 0.8; }
.chart-card { background: #fff; border-radius: 8px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.chart-card h4 { font-size: 14px; color: #303133; margin-bottom: 12px; font-weight: 500; }
.chart-container { height: 300px; width: 100%; }
</style>
