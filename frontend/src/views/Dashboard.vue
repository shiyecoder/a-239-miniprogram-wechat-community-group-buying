<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stat-row">
      <div class="stat-card" style="border-left: 3px solid #409eff;">
        <div class="stat-info">
          <div class="stat-label">用户总数</div>
          <div class="stat-value">{{ overview.userCount || 0 }}</div>
        </div>
        <el-icon class="stat-icon" style="color:#409eff"><User /></el-icon>
      </div>
      <div class="stat-card" style="border-left: 3px solid #67c23a;">
        <div class="stat-info">
          <div class="stat-label">商品总数</div>
          <div class="stat-value">{{ overview.goodsCount || 0 }}</div>
        </div>
        <el-icon class="stat-icon" style="color:#67c23a"><Goods /></el-icon>
      </div>
      <div class="stat-card" style="border-left: 3px solid #e6a23c;">
        <div class="stat-info">
          <div class="stat-label">订单总数</div>
          <div class="stat-value">{{ overview.orderCount || 0 }}</div>
        </div>
        <el-icon class="stat-icon" style="color:#e6a23c"><ShoppingCart /></el-icon>
      </div>
      <div class="stat-card" style="border-left: 3px solid #f56c6c;">
        <div class="stat-info">
          <div class="stat-label">总销售额(元)</div>
          <div class="stat-value">{{ overview.totalSales?.total ?? '0.00' }}</div>
        </div>
        <el-icon class="stat-icon" style="color:#f56c6c"><TrendCharts /></el-icon>
      </div>
    </div>

    <!-- 图表区域：上4下3 -->
    <div class="chart-grid">
      <div class="chart-row-top">
        <div class="chart-card">
          <h4>近7天订单趋势</h4>
          <div ref="orderTrendRef" class="chart-box"></div>
        </div>
        <div class="chart-card">
          <h4>近7天销售额趋势</h4>
          <div ref="salesTrendRef" class="chart-box"></div>
        </div>
        <div class="chart-card">
          <h4>团长业绩排行</h4>
          <div ref="leaderRankRef" class="chart-box"></div>
        </div>
        <div class="chart-card">
          <h4>供应商供货排行</h4>
          <div ref="supplierRankRef" class="chart-box"></div>
        </div>
      </div>
      <div class="chart-row-bottom">
        <div class="chart-card">
          <h4>商品分类销售占比</h4>
          <div ref="categoryPieRef" class="chart-box"></div>
        </div>
        <div class="chart-card">
          <h4>订单状态分布</h4>
          <div ref="orderStatusRef" class="chart-box"></div>
        </div>
        <div class="chart-card">
          <h4>近7天用户增长</h4>
          <div ref="userGrowthRef" class="chart-box"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'

const overview = ref({})
const orderTrendRef = ref()
const salesTrendRef = ref()
const categoryPieRef = ref()
const orderStatusRef = ref()
const userGrowthRef = ref()
const leaderRankRef = ref()
const supplierRankRef = ref()

let charts = []

// 初始化图表通用配置
const initChart = (dom) => {
  const chart = echarts.init(dom)
  charts.push(chart)
  return chart
}

// 加载概览数据
const loadOverview = async () => {
  try {
    const res = await request.get('/dashboard/overview')
    overview.value = res.data || {}
  } catch (e) {
    console.error('加载概览失败', e)
  }
}

// 加载订单趋势
const loadOrderTrend = async () => {
  try {
    const res = await request.get('/dashboard/orderTrend')
    const data = res.data || []
    const chart = initChart(orderTrendRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 12, top: 10, bottom: 22 },
      xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 10 } },
      series: [{
        data: data.map(d => d.count),
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(64,158,255,0.15)' },
        lineStyle: { color: '#409eff', width: 2 },
        itemStyle: { color: '#409eff' }
      }]
    })
  } catch (e) { console.error(e) }
}

// 加载销售额趋势
const loadSalesTrend = async () => {
  try {
    const res = await request.get('/dashboard/salesTrend')
    const data = res.data || []
    const chart = initChart(salesTrendRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b}<br/>销售额: ¥{c}' },
      grid: { left: 46, right: 12, top: 10, bottom: 22 },
      xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{
        data: data.map(d => d.amount),
        type: 'bar',
        barWidth: '40%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67c23a' },
            { offset: 1, color: '#b3e19d' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }]
    })
  } catch (e) { console.error(e) }
}

// 加载分类销售占比
const loadCategorySales = async () => {
  try {
    const res = await request.get('/dashboard/categorySales')
    const data = res.data || []
    const chart = initChart(categoryPieRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
      series: [{
        type: 'pie',
        radius: ['30%', '60%'],
        center: ['50%', '52%'],
        data: data.map(d => ({ name: d.name, value: d.value })),
        label: { fontSize: 10 },
        itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.1)' } }
      }],
      color: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399', '#0d47a1', '#2e7d32']
    })
  } catch (e) { console.error(e) }
}

// 加载订单状态分布
const loadOrderStatus = async () => {
  try {
    const res = await request.get('/dashboard/orderStatus')
    const data = res.data || []
    const statusMap = { '待付款': '#e6a23c', '待发货': '#409eff', '待收货': '#0d47a1', '待自提': '#67c23a', '已完成': '#2e7d32', '已取消': '#909399', '待成团': '#f56c6c' }
    const chart = initChart(orderStatusRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}单 ({d}%)' },
      series: [{
        type: 'pie',
        radius: ['0%', '60%'],
        center: ['50%', '52%'],
        roseType: 'area',
        data: data.map(d => ({ name: d.name, value: d.value, itemStyle: { color: statusMap[d.name] || '#409eff' } })),
        label: { fontSize: 10 }
      }]
    })
  } catch (e) { console.error(e) }
}

// 加载用户增长
const loadUserGrowth = async () => {
  try {
    const res = await request.get('/dashboard/userGrowth')
    const data = res.data || []
    const chart = initChart(userGrowthRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 12, top: 10, bottom: 22 },
      xAxis: { type: 'category', data: data.map(d => d.date), axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 10 } },
      series: [{
        data: data.map(d => d.count),
        type: 'line',
        smooth: true,
        areaStyle: { color: 'rgba(103,194,58,0.15)' },
        lineStyle: { color: '#67c23a', width: 2 },
        itemStyle: { color: '#67c23a' }
      }]
    })
  } catch (e) { console.error(e) }
}

// 加载团长排行
const loadLeaderRank = async () => {
  try {
    const res = await request.get('/dashboard/leaderRanking')
    const data = (res.data || []).slice(0, 5)
    const chart = initChart(leaderRankRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 66, right: 16, top: 6, bottom: 14 },
      xAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLabel: { fontSize: 10 } },
      series: [{
        type: 'bar',
        data: data.map(d => d.value).reverse(),
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: '#79bbff' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }]
    })
  } catch (e) { console.error(e) }
}

// 加载供应商排行
const loadSupplierRank = async () => {
  try {
    const res = await request.get('/dashboard/supplierSales')
    const data = (res.data || []).slice(0, 5)
    const chart = initChart(supplierRankRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b}<br/>供货额: ¥{c}' },
      grid: { left: 66, right: 16, top: 6, bottom: 14 },
      xAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      yAxis: { type: 'category', data: data.map(d => d.name).reverse(), axisLabel: { fontSize: 10 } },
      series: [{
        type: 'bar',
        data: data.map(d => d.value).reverse(),
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#e6a23c' },
            { offset: 1, color: '#f3d19e' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }]
    })
  } catch (e) { console.error(e) }
}

// 窗口缩放自适应
const handleResize = () => {
  charts.forEach(c => c.resize())
}

onMounted(async () => {
  await loadOverview()
  await nextTick()
  loadOrderTrend()
  loadSalesTrend()
  loadCategorySales()
  loadOrderStatus()
  loadUserGrowth()
  loadLeaderRank()
  loadSupplierRank()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c.dispose())
  charts = []
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px - 32px);
  gap: 10px;
  overflow: hidden;
}

.stat-row {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}
.stat-card {
  flex: 1;
  background: #fff;
  border-radius: 6px;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}
.stat-value {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}
.stat-icon {
  font-size: 30px;
  opacity: 0.75;
}

.chart-grid {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 0;
}
.chart-row-top {
  flex: 1;
  display: flex;
  gap: 10px;
  min-height: 0;
}
.chart-row-bottom {
  flex: 1;
  display: flex;
  gap: 10px;
  min-height: 0;
}
.chart-row-top .chart-card {
  flex: 1;
  min-width: 0;
}
.chart-row-bottom .chart-card {
  flex: 1;
  min-width: 0;
}
.chart-card {
  background: #fff;
  border-radius: 6px;
  padding: 10px 12px 6px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  display: flex;
  flex-direction: column;
}
.chart-card h4 {
  font-size: 13px;
  color: #303133;
  margin: 0 0 4px;
  font-weight: 500;
  flex-shrink: 0;
}
.chart-box {
  flex: 1;
  width: 100%;
  min-height: 0;
}
</style>
